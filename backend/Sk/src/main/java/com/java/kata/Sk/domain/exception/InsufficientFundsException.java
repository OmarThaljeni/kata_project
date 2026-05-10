package com.java.kata.Sk.domain.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends BusinessRuleException {
    public InsufficientFundsException(BigDecimal currentBalance, BigDecimal attemptedAmount) {
        super(String.format("Fonds insuffisants. Solde: %.2f, Requis: %.2f",
                currentBalance, attemptedAmount));
    }
}
