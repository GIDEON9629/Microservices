package com.shopsmart.order.exception;

public class QuantiteInvalideException extends RuntimeException {
    public QuantiteInvalideException() {
        super("La quantité doit être strictement positive");
    }
}
