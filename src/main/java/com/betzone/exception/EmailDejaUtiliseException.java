package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class EmailDejaUtiliseException extends BusinessException {

    public EmailDejaUtiliseException(String email) {
        super(HttpStatus.CONFLICT, "L'email " + email + " est déjà utilisé.");
    }
}
