package com.java.kata.Sk.domain.exception;


public class AuctionNotActiveException extends BusinessRuleException {
    public AuctionNotActiveException(Long auctionId) {
        super("L'enchère " + auctionId + " n'est pas active (fermée ou pas encore commencée).");
    }
}
