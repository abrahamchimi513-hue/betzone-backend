package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class DoublonException extends BusinessException {

    public DoublonException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
