package com.bank.model.exception;

/**
 * Thrown when an account could not be found in the system.
 */
public class AccountNotFoundException extends BankException {
    public AccountNotFoundException(String message) {
        super(message);
    }
}
