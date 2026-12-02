package com.betzone.exception;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

public class SoldeInsuffisantException extends BusinessException {

    private final BigDecimal solde;
    private final BigDecimal mise;

    public SoldeInsuffisantException(BigDecimal solde, BigDecimal mise) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, "Solde insuffisant pour cette mise.");
        this.solde = solde;
        this.mise = mise;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public BigDecimal getMise() {
        return mise;
    }
}
