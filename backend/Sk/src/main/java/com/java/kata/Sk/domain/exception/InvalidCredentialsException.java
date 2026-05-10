package com.java.kata.Sk.domain.exception;

public class InvalidCredentialsException extends BusinessRuleException{
    public InvalidCredentialsException(){
        super("Identifiants invalides");
    }
}
