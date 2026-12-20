package com.shopsmart.order.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "commandes")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "produit_id", nullable = false)
    private Long produitId;                 // simple identifiant : pas d'objet Produit, pas de clé étrangère

    private int quantite;

    @Column(name = "prix_unitaire")
    private BigDecimal prixUnitaire;

    @Enumerated(EnumType.STRING)            // texte, jamais l'ordinal
    @Column(length = 20)
    private StatutCommande statut;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    protected Commande() { }

    public Commande(Long produitId, int quantite, BigDecimal prixUnitaire) {
        this.produitId = produitId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.statut = StatutCommande.CONFIRMEE;
        this.dateCreation = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getProduitId() { return produitId; }
    public int getQuantite() { return quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public StatutCommande getStatut() { return statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
}
