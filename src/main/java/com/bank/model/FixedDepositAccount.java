package com.bank.model;

import com.bank.exception.InvalidTransactionException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a Fixed Deposit account.
 */
public class FixedDepositAccount extends Account {
    private static final long serialVersionUID = 1L;
    private final int maturityPeriodMonths;
    private final BigDecimal interestRate;

    public FixedDepositAccount(String customerId, BigDecimal initialDeposit, int maturityPeriodMonths, BigDecimal interestRate) {
        super(customerId);
        this.balance = initialDeposit;
        this.maturityPeriodMonths = maturityPeriodMonths;
        this.interestRate = interestRate != null ? interestRate : new BigDecimal("0.065");
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    @Override
    public void deposit(BigDecimal amount) throws InvalidTransactionException {
        throw new InvalidTransactionException("Cannot deposit into an existing Fixed Deposit account");
    }

    @Override
    public void withdraw(BigDecimal amount) throws InvalidTransactionException {
        // In a real system we'd check if maturity period has passed or apply a penalty.
        // For simplicity, we just allow withdrawal and reduce balance.
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Withdrawal amount must be positive");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new InvalidTransactionException("Insufficient funds in Fixed Deposit");
        }
        this.balance = this.balance.subtract(amount);
    }

    @Override
    public String getAccountType() {
        return "FIXED_DEPOSIT";
    }
}
