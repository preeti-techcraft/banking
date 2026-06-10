package com.bank.model;

import com.bank.model.exception.InvalidTransactionException;

import java.math.BigDecimal;

/**
 * Represents a loan account. Balance is negative representing the debt.
 */
public class LoanAccount extends Account {
    private static final long serialVersionUID = 1L;
    private final BigDecimal interestRate;

    public LoanAccount(String customerId, BigDecimal initialLoanAmount, BigDecimal interestRate) {
        super(customerId);
        this.balance = initialLoanAmount.negate(); // Debt is negative
        this.interestRate = interestRate != null ? interestRate : new BigDecimal("0.05"); // Default 5%
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    @Override
    public void deposit(BigDecimal amount) throws InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Payment amount must be positive");
        }
        // Paying off the loan increases the balance towards 0
        this.balance = this.balance.add(amount);
        if (this.balance.compareTo(BigDecimal.ZERO) > 0) {
            this.balance = BigDecimal.ZERO; // Cap at 0 if overpaid
        }
    }

    @Override
    public void withdraw(BigDecimal amount) throws InvalidTransactionException {
        throw new InvalidTransactionException("Cannot withdraw from a loan account directly.");
    }

    @Override
    public String getAccountType() {
        return "LOAN";
    }
}
