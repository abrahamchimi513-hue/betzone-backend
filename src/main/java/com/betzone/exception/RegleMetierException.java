package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class RegleMetierException extends BusinessException {

    public RegleMetierException(String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
