package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class ConnexionGoogleException extends BusinessException {

    public ConnexionGoogleException(HttpStatus status, String message) {
        super(status, message);
    }
}
