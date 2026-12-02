package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class MatchDejaTermineException extends BusinessException {

    public MatchDejaTermineException() {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "Ce match est déjà terminé ou annulé : il ne peut plus être modifié.");
    }
}
