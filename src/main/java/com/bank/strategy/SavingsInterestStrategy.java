package com.bank.strategy;

import com.bank.model.Account;
import java.math.BigDecimal;

/**
 * Calculates interest for Savings accounts (e.g., 3% annually).
 */
public class SavingsInterestStrategy implements InterestStrategy {
    private static final BigDecimal INTEREST_RATE = new BigDecimal("0.04");

    @Override
    public BigDecimal calculateInterest(Account account) {
        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            return account.getBalance().multiply(INTEREST_RATE);
        }
        return BigDecimal.ZERO;
    }
}
