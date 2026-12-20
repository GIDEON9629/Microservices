"""Tests de bout en bout sur un conteneur MySQL jetable, sans toucher aux bases locales."""
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from urllib.request import urlopen, Request
from urllib.error import HTTPError
import json
import os
import secrets
import subprocess as sp
import time

ROOT = Path(__file__).resolve().parent
os.chdir(ROOT)
Path("build").mkdir(exist_ok=True)
container = "shopsmart-test-" + secrets.token_hex(5)
env = dict(os.environ, DB_PORT="33489", SERVER_ADDRESS="127.0.0.1",
           PRODUIT_URL="http://127.0.0.1:18881", COMMANDE_URL="http://127.0.0.1:18882")
passwords = ["MYSQL_ROOT_PASSWORD", "CATALOGUE_PASSWORD", "COMMANDES_PASSWORD"]
for key in passwords:
    env[key] = secrets.token_hex(16)
ports = {"product": 18881, "order": 18882, "gateway": 18880}
processes = {}


def sql(query):
    return sp.check_output(["docker", "exec", "-e", "MYSQL_PWD", container,
                            "mysql", "--protocol=TCP", "-uroot", "-N", "-e", query],
                           env=dict(os.environ, MYSQL_PWD=env["MYSQL_ROOT_PASSWORD"]),
                           stderr=sp.PIPE, text=True).strip()


def wait(check):
    for _ in range(90):
        try:
            if check():
                return
        except (OSError, sp.CalledProcessError):
            pass
        time.sleep(1)
    raise TimeoutError("Démarrage impossible, consulter les journaux dans build/")


def start(name):
    jar = f"{name}-service/target/{name}-service-1.0.0.jar"
    config = {k: v for k, v in env.items() if k not in passwords}
    if name != "gateway":
        key = "CATALOGUE_PASSWORD" if name == "product" else "COMMANDES_PASSWORD"
        config[key] = env[key]
    with open(f"build/{name}-test.log", "w") as log:
        processes[name] = sp.Popen(["java", "-jar", jar, f"--server.port={ports[name]}"],
                                   env=config, stdout=log, stderr=sp.STDOUT)


def stop(name):
    proc = processes.pop(name)
    proc.terminate()
    proc.wait(timeout=15)


def api(path, expected=200, **payload):
    req = Request("http://127.0.0.1:18880/api/" + path,
                  data=json.dumps(payload).encode() if payload else None,
                  headers={"Content-Type": "application/json"})
    try:
        response = urlopen(req, timeout=8)
    except HTTPError as ex:
        response = ex
    with response:
        data = json.load(response)
        assert response.status == expected, (path, response.status, data)
        if expected in (400, 404, 409, 503):
            assert data["status"] == expected and data["message"]
        return data


def ready(port, path):
    with urlopen(f"http://127.0.0.1:{port}/api/{path}", timeout=3) as res:
        return res.status == 200


def order(pid, qty, code=201):
    return api("commandes", code, produitId=pid, quantite=qty)


def check():
    for account, table in [("catalogue", "shopsmart_commandes.commandes"),
                           ("commandes", "shopsmart_catalogue.produit")]:
        result = sp.run(["docker", "exec", "-e", "MYSQL_PWD", container, "mysql",
                         "-u" + account + "_user", "-e", "SELECT COUNT(*) FROM " + table],
                        env=dict(os.environ, MYSQL_PWD=env[account.upper() + "_PASSWORD"]),
                        capture_output=True)
        assert result.returncode and b"1142" in result.stderr, result.stderr
    print("Accès croisés refusés aux deux comptes MySQL.")
    assert len(api("produits")) == 5
    assert api("produits/1")["stock"] == 100
    api("produits/999", 404)
    assert api("produits/1/reserver", quantite=2)["stockRestant"] == 98
    api("produits/1/reserver", 400, quantite=0)
    api("produits/5/reserver", 409, quantite=100)
    c = order(1, 3)
    assert c["statut"] == "CONFIRMEE" and c["prixUnitaire"] == 1.20
    order(999, 1, 404)
    order(5, 100, 409)
    order(2, -1, 400)
    assert len(api("commandes")) == 1
    assert api("commandes/1")["quantite"] == 3
    api("commandes/999", 404)
    assert api("produits/1")["stock"] == 95
    assert order(2, 3)["prixUnitaire"] == 3.50
    assert api("produits/2")["stock"] == 47
    print("Catalogue, commandes et erreurs 400/404/409 vérifiés. Cahiers : 50 -> 47.")

    def reserve(_):
        try:
            return urlopen(Request("http://127.0.0.1:18880/api/produits/5/reserver",
                           data=b'{"quantite":6}', headers={"Content-Type":"application/json"}),
                           timeout=8).status
        except HTTPError as ex:
            return ex.code
    with ThreadPoolExecutor(2) as pool:
        assert sorted(pool.map(reserve, range(2))) == [200, 409]
    assert api("produits/5")["stock"] == 2
    print("Deux réservations concurrentes de 6 sur 8 : 200 et 409, stock final 2.")

    stop("product")
    before = time.monotonic()
    order(2, 1, 503)
    delay = time.monotonic() - before
    assert delay < 3 and len(api("commandes")) == 2
    print(f"Catalogue arrêté : HTTP 503 en {delay:.3f} s. Lecture des commandes disponible.")
    start("product")
    wait(lambda: ready(18881, "produits"))
    order(2, 1)
    print("Catalogue redémarré : HTTP 201.")

    table = "shopsmart_commandes.commandes"
    count = sql("SELECT COUNT(*) FROM " + table)
    stock = "SELECT stock FROM shopsmart_catalogue.produit WHERE id=1"
    old = int(sql(stock))
    sql(f"RENAME TABLE {table} TO {table}_tmp")
    try:
        order(1, 3, 500)
        assert int(sql(stock)) == old - 3
        assert sql(f"SELECT COUNT(*) FROM {table}_tmp") == count
        print(f"Écriture impossible : HTTP 500, stock {old} -> {old-3}, commandes inchangées ({count}).")
    finally:
        sql(f"RENAME TABLE {table}_tmp TO {table}")
        sql(f"UPDATE shopsmart_catalogue.produit SET stock={old} WHERE id=1 AND stock={old-3}")
    assert int(sql(stock)) == old and len(api("commandes")) == int(count)
    print("Table et stock restaurés. Tous les contrôles ont réussi.")


if __name__ == "__main__":
    args = ["docker", "run", "--rm", "-d", "--name", container, "-p", "127.0.0.1:33489:3306"]
    for key in passwords:
        args.extend(["-e", key])
    for file, target in [("shopsmart-mysql.sql", "01-schema.sql"), ("users.sh", "02-users.sh")]:
        args.extend(["--mount", f"type=bind,source={ROOT/file},target=/docker-entrypoint-initdb.d/{target},readonly"])
    sp.run([*args, "mysql:8.4"], env=env, check=True)
    try:
        wait(lambda: sql("SELECT COUNT(*) FROM shopsmart_catalogue.produit") == "5")
        for service in ports:
            start(service)
        for port, path in [(18881, "produits"), (18882, "commandes"), (18880, "produits")]:
            wait(lambda: ready(port, path))
        check()
    finally:
        for service in list(processes):
            stop(service)
        sp.run(["docker", "stop", container], check=True)

