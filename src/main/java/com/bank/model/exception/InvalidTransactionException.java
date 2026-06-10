package com.bank.model.exception;

/**
 * Thrown when a transaction is invalid (e.g. negative deposit amount).
 */
public class InvalidTransactionException extends BankException {
    public InvalidTransactionException(String message) {
        super(message);
    }
}
