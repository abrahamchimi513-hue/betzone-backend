package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String ressource, Long id) {
        super(HttpStatus.NOT_FOUND, ressource + " introuvable (id " + id + ").");
    }
}
