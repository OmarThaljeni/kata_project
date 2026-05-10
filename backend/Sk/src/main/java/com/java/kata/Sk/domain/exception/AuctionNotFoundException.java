package com.java.kata.Sk.domain.exception;

public class AuctionNotFoundException extends BusinessRuleException {
    public AuctionNotFoundException(Long id) {
        super("Enchère introuvable avec l'id : " + id);
    }
}
