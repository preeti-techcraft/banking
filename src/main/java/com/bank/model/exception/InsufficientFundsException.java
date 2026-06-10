package com.bank.model.exception;

/**
 * Thrown when an account does not have sufficient funds for a withdrawal or transfer.
 */
public class InsufficientFundsException extends BankException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
