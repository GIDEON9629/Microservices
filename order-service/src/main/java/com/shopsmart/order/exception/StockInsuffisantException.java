package com.shopsmart.order.exception;

public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(Long produitId) {
        super("Stock insuffisant pour le produit " + produitId);
    }
}
