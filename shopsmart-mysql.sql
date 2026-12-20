-- Initialisation des deux bases ShopSmart sur un serveur vierge.
CREATE DATABASE shopsmart_catalogue CHARACTER SET utf8mb4;
CREATE DATABASE shopsmart_commandes CHARACTER SET utf8mb4;

-- Base du service Catalogue
USE shopsmart_catalogue;
CREATE TABLE produit (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(20)   NOT NULL UNIQUE,
    nom       VARCHAR(100)  NOT NULL,
    prix      DECIMAL(10,2) NOT NULL,
    stock     INT           NOT NULL,
    CONSTRAINT ck_produit_stock CHECK (stock >= 0)
);
INSERT INTO produit (reference, nom, prix, stock) VALUES
    ('PRD-001', 'Stylo',           1.20, 100),
    ('PRD-002', 'Cahier A4',       3.50,  50),
    ('PRD-003', 'Gomme',           0.80, 200),
    ('PRD-004', 'Clavier USB',    24.90,  15),
    ('PRD-005', 'Souris sans fil', 19.90,   8);

-- Base du service Commandes
-- Remarque : aucune clé étrangère vers produit. La table produit est dans une AUTRE base,
-- qui appartient à un AUTRE service : produit_id n'est qu'un identifiant, pas une référence SQL.
USE shopsmart_commandes;
CREATE TABLE commandes (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    produit_id     BIGINT        NOT NULL,
    quantite       INT           NOT NULL,
    prix_unitaire  DECIMAL(10,2) NOT NULL,
    statut         VARCHAR(20)   NOT NULL,
    date_creation  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_commandes_quantite CHECK (quantite > 0)
);

