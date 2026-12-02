package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class PariDejaPlaceException extends BusinessException {

    public PariDejaPlaceException() {
        super(HttpStatus.CONFLICT, "Vous avez déjà placé un pari sur ce match.");
    }
}
