package com.shopsmart.order.exception;

public class CommandeIntrouvableException extends RuntimeException {
    public CommandeIntrouvableException(Long id) {
        super("Commande introuvable : " + id);
    }
}
