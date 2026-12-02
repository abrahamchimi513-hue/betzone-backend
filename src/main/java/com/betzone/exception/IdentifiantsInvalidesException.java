package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class IdentifiantsInvalidesException extends BusinessException {

    public IdentifiantsInvalidesException() {
        super(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect.");
    }
}
