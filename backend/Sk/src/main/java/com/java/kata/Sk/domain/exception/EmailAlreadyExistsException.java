package com.java.kata.Sk.domain.exception;

public class EmailAlreadyExistsException extends BusinessRuleException{
    public EmailAlreadyExistsException(String email){
        super("l'email "+ email + " est déjà utilisé par un autre compte.");
    }
}
