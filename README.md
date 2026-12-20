# ShopSmart · Microservices — Mefteh Mokhtar

Le client passe par Spring Cloud Gateway. Le service des commandes réserve le stock via HTTP puis enregistre la commande avec le prix renvoyé par le catalogue.

| Projet | Port | Données |
|---|---:|---|
| gateway-service | 8080 | Aucune base |
| product-service | 8081 | shopsmart_catalogue.produit |
| order-service | 8082 | shopsmart_commandes.commandes |

## Lancement local

Installer un JDK 17 ou supérieur, Maven 3.9 et Docker Compose. Les commandes suivantes s’exécutent depuis la racine du dépôt avec PowerShell 7.

~~~powershell
foreach ($service in 'product','order','gateway') {
    mvn -f "$service-service/pom.xml" clean package
    if ($LASTEXITCODE) { throw "Échec de compilation" }
}
if (!(Test-Path .env)) {
    "CATALOGUE_PASSWORD=$([guid]::NewGuid().ToString('N'))" | Set-Content .env
    "COMMANDES_PASSWORD=$([guid]::NewGuid().ToString('N'))" | Add-Content .env
}
docker compose up -d
~~~

Au premier démarrage, MySQL 8.4 exécute shopsmart-mysql.sql puis users.sh. Le script attend deux valeurs hexadécimales de 32 à 64 caractères. Conserver le fichier .env local avec le volume. Si le port 3306 est occupé, ajouter DB_PORT=3307 dans .env avant le lancement de Docker.

Attendre la fin de l’initialisation MySQL. Dans trois terminaux à la racine, lancer les commandes suivantes dans l’ordre. Chaque service lit le fichier local via la configuration Spring.

~~~powershell
java -jar product-service/target/product-service-1.0.0.jar "--spring.config.import=file:./.env[.properties]"
java -jar order-service/target/order-service-1.0.0.jar "--spring.config.import=file:./.env[.properties]"
java -jar gateway-service/target/gateway-service-1.0.0.jar
~~~

Ouvrir [le catalogue](http://localhost:8080/api/produits) puis utiliser tests.http. Pour arrêter les services, utiliser Ctrl+C dans leurs terminaux puis docker compose down. Le volume conserve les données.

## Tests reproductibles

Après compilation, avec Docker actif et Python 3.10+ installé, lancer **python integration.py** sans activer le mode optimisé. Le script démarre ses propres processus Java et un conteneur MySQL jetable. Il utilise les ports locaux 18880 à 18882 et 33489. Il vérifie les droits SQL, les routes, les erreurs métier, la concurrence et les deux pannes imposées. Les changements de table et de stock sont limités à cette instance temporaire. Voir [les résultats](verification.txt).

## Réponses au TP

**0.1** Chaque service possède son schéma et ses droits. Le catalogue peut modifier sa table sans obliger les commandes à suivre ses choix de stockage.

**1.1 et 1.2** La colonne produit_id conserve un identifiant externe. On perd la contrainte référentielle entre les deux bases. Le catalogue vérifie l’existence du produit lors de la réservation. Une jointure avec un compte administrateur contournerait le contrat HTTP et rendrait le déplacement des bases sur deux serveurs plus difficile.

**2.1 et 2.2** ProduitService.reserver verrouille la ligne avant de vérifier le stock et renvoie 409 en cas de manque. La contrainte CHECK protège aussi contre une modification SQL invalide. Avec ddl-auto=none, le script garde la maîtrise du schéma. create-drop risquerait de détruire les données à l’arrêt.

**3.1 et 3.2** Commande conserve produitId et le prix au moment de la vente. Pour afficher le nom actuel, on peut appeler GET /api/produits/{id}. Les deux services définissent leurs propres records de réservation pour évoluer et se déployer séparément. Le JSON échangé reste un contrat commun à tester.

**4.1** RoutesConfig masque les adresses internes derrière une URL unique. Une cible fixe ne répartit pas le trafic sur trois instances. Un répartiteur ou une découverte de services permettrait cette répartition.

**5.1** Quand le catalogue est arrêté, les anciennes commandes restent lisibles car leur lecture utilise uniquement la base des commandes. Lorsque l’écriture d’une nouvelle commande échoue après la réservation, la transaction du catalogue a déjà validé le stock. Le test a mesuré une baisse de 95 à 92 et trois commandes avant comme après. Une transaction locale commune aurait permis un retour arrière complet.

**5.2** Deux solutions possibles sont une réservation temporaire qui expire sans confirmation et une compensation idempotente liée à un identifiant de réservation. La correction manuelle du TP pourrait écraser une vente concurrente. Le test restaure la valeur uniquement sur sa base isolée.

**5.3** Sans délais, une connexion ou une lecture bloquée peut immobiliser les threads et ralentir les autres requêtes. ClientConfig limite la connexion à une seconde et la lecture à deux secondes.

## Bilan du chapitre 4

| Critère | Monolithe avec une base | Deux services avec deux bases |
|---|---|---|
| Nom du produit | Jointure locale | Appel du catalogue ou copie du nom |
| Stock et commande | Une transaction | Deux validations à coordonner |
| Panne du catalogue | Une panne du processus coupe les deux fonctions | Les commandes enregistrées restent lisibles |
| Schéma produit | Adapter les requêtes qui en dépendent | Changement interne si le contrat reste stable |
| Pic sur le catalogue | Répliquer tout le serveur | Répliquer seulement le catalogue avec répartition du trafic |

Les comptes SQL illustrent la propriété des données, les DTO de réservation le contrat explicite et produitId le faible couplage entre modèles. RoutesConfig matérialise la passerelle. Le test d’arrêt du catalogue montre les limites de la dépendance HTTP.

**6.1** Pour trois développeurs sans pic de charge, je choisirais un monolithe modulaire avec catalogue et commandes séparés dans le code. Une transaction locale et un seul déploiement réduisent les coûts d’exploitation.
