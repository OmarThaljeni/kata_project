package com.java.kata.Sk.domain.exception;


public class EmailNotFoundException extends BusinessRuleException{

    public EmailNotFoundException(String email) {
        super(String.format("cet email " + email+ " non trouvé"));
    }
}