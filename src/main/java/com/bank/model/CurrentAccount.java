package com.bank.model;

import com.bank.model.exception.InsufficientFundsException;
import com.bank.model.exception.InvalidTransactionException;

import java.math.BigDecimal;

/**
 * Represents a current account with an overdraft limit.
 */
public class CurrentAccount extends Account {
    private static final long serialVersionUID = 1L;
    private final BigDecimal overdraftLimit;

    public CurrentAccount(String customerId, BigDecimal overdraftLimit) {
        super(customerId);
        this.overdraftLimit = overdraftLimit != null ? overdraftLimit : new BigDecimal("1000.00");
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException, InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Withdrawal amount must be positive");
        }
        BigDecimal availableBalance = this.balance.add(overdraftLimit);
        if (availableBalance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds including overdraft. Max available: " + availableBalance);
        }
        this.balance = this.balance.subtract(amount);
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }
}
