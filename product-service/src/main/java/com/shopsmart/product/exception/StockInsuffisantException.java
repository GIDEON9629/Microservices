package com.shopsmart.product.exception;

public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(Long id, int stock) {
        super("Stock insuffisant pour le produit " + id + " (stock disponible : " + stock + ")");
    }
}
