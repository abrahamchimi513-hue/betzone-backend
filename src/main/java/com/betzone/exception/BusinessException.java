package com.betzone.exception;

import org.springframework.http.HttpStatus;

/** Base de toutes les erreurs métier : porte le code HTTP à renvoyer. */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
