package com.shopsmart.product.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produit")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    private String nom;
    private BigDecimal prix;
    private int stock;

    protected Produit() { }          // exigé par JPA

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public String getNom() { return nom; }
    public BigDecimal getPrix() { return prix; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}
