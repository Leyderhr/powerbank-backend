package com.dudu.powerbank.business.exception;

public class BusinessRuleViolationException extends RuntimeException{
    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
