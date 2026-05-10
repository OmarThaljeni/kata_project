package com.java.kata.Sk.domain.exception;

import java.math.BigDecimal;

public class BidTooLowException extends BusinessRuleException{

    public BidTooLowException(BigDecimal currentPrice, BigDecimal attemptedAmount) {
        super(String.format("L'enchère (%.2f) doit être supérieure au prix actuel (%.2f).",
                attemptedAmount, currentPrice));
    }
}
