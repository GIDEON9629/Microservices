#!/bin/bash
# Les mots de passe générés localement sont hexadécimaux.
for password in "$CATALOGUE_PASSWORD" "$COMMANDES_PASSWORD"; do
    [[ "$password" =~ ^[a-fA-F0-9]{32,64}$ ]] || exit 1
done
MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot <<SQL
CREATE USER 'catalogue_user'@'%' IDENTIFIED BY '$CATALOGUE_PASSWORD';
CREATE USER 'commandes_user'@'%' IDENTIFIED BY '$COMMANDES_PASSWORD';
GRANT SELECT, UPDATE ON shopsmart_catalogue.* TO 'catalogue_user'@'%';
GRANT SELECT, INSERT ON shopsmart_commandes.* TO 'commandes_user'@'%';
SQL