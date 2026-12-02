package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class CompteBloqueException extends BusinessException {

    public CompteBloqueException() {
        super(HttpStatus.FORBIDDEN, "Votre compte est bloqué. Contactez l'administrateur.");
    }
}
