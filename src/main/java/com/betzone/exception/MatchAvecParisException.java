package com.betzone.exception;

import org.springframework.http.HttpStatus;

public class MatchAvecParisException extends BusinessException {

    public MatchAvecParisException() {
        super(HttpStatus.CONFLICT, "Ce match possède déjà des paris : annulez-le au lieu de le supprimer.");
    }
}
