package com.shopsmart.product.dto;

import com.shopsmart.product.domain.Produit;
import java.math.BigDecimal;

public record ProduitResponse(Long id, String reference, String nom, BigDecimal prix, int stock) {
    public static ProduitResponse from(Produit p) {
        return new ProduitResponse(p.getId(), p.getReference(), p.getNom(), p.getPrix(), p.getStock());
    }
}
