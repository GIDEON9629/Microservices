package com.shopsmart.product.dto;

import java.math.BigDecimal;

public record ReservationResponse(Long produitId, int quantite, BigDecimal prixUnitaire, int stockRestant) { }
