package com.bank.model;

/**
 * Represents a savings account.
 */
public class SavingsAccount extends Account {
    private static final long serialVersionUID = 1L;

    public SavingsAccount(String customerId) {
        super(customerId);
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }
}
