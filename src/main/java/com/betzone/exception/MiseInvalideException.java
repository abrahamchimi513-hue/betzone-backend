package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class MiseInvalideException extends BusinessException {

    public MiseInvalideException(String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
