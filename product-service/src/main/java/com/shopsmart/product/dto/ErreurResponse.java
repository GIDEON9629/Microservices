package com.shopsmart.product.dto;

/** Corps JSON renvoyé en cas d'erreur : { "status": 404, "message": "..." } */
public record ErreurResponse(int status, String message) { }
