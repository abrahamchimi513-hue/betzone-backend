package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class MatchDejaCommenceException extends BusinessException {

    public MatchDejaCommenceException() {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "Ce match a déjà commencé ou n'est plus programmé.");
    }
}
