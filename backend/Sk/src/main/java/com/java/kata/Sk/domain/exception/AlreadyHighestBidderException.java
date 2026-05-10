package com.java.kata.Sk.domain.exception;

public class AlreadyHighestBidderException extends BusinessRuleException {
    public AlreadyHighestBidderException() {
        super("Vous êtes déjà le meilleur enchérisseur sur cette enchère.");
    }
}