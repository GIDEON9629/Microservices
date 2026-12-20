package com.shopsmart.order.exception;

public class CatalogueIndisponibleException extends RuntimeException {
    public CatalogueIndisponibleException() {
        super("Le service catalogue est indisponible");
    }
}
