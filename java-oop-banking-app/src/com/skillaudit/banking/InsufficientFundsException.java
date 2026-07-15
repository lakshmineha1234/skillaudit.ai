package com.skillaudit.banking;

/** Thrown when a withdrawal or transfer would violate an account's rules. */
public class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
