package com.bank.model;

import com.bank.model.exception.InsufficientFundsException;
import com.bank.model.exception.InvalidTransactionException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Abstract base class for all bank accounts.
 */
public abstract class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    protected final String id;
    protected final String customerId;
    protected BigDecimal balance;
    protected final LocalDateTime createdAt;

    public Account(String customerId) {
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.balance = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public BigDecimal getBalance() { return balance; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void deposit(BigDecimal amount) throws InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Deposit amount must be positive");
        }
        this.balance = this.balance.add(amount);
    }

    public void withdraw(BigDecimal amount) throws InsufficientFundsException, InvalidTransactionException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Withdrawal amount must be positive");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Current balance: " + this.balance);
        }
        this.balance = this.balance.subtract(amount);
    }

    public void applyInterest(BigDecimal interest) {
        if (interest != null && interest.compareTo(BigDecimal.ZERO) > 0) {
            this.balance = this.balance.add(interest);
        }
    }

    public abstract String getAccountType();

    @Override
    public String toString() {
        return "Account{" +
                "id='" + id + '\'' +
                ", type='" + getAccountType() + '\'' +
                ", balance=" + balance +
                '}';
    }
}
