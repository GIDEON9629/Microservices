package com.shopsmart.order.exception;

import com.shopsmart.order.dto.ErreurResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(QuantiteInvalideException.class)
    public ResponseEntity<ErreurResponse> quantiteInvalide(QuantiteInvalideException e) {
        return reponse(HttpStatus.BAD_REQUEST, e);
    }

    @ExceptionHandler({ProduitIntrouvableException.class, CommandeIntrouvableException.class})
    public ResponseEntity<ErreurResponse> introuvable(RuntimeException e) {
        return reponse(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(StockInsuffisantException.class)
    public ResponseEntity<ErreurResponse> conflit(StockInsuffisantException e) {
        return reponse(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler(CatalogueIndisponibleException.class)
    public ResponseEntity<ErreurResponse> indisponible(CatalogueIndisponibleException e) {
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, e);
    }

    private ResponseEntity<ErreurResponse> reponse(HttpStatus statut, RuntimeException e) {
        return ResponseEntity.status(statut).body(new ErreurResponse(statut.value(), e.getMessage()));
    }
}
