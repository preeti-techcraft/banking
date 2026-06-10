package com.bank.strategy;

import com.bank.model.Account;
import java.math.BigDecimal;

/**
 * Calculates interest for Current accounts (0.5% annually).
 */
public class CurrentInterestStrategy implements InterestStrategy {
    private static final BigDecimal INTEREST_RATE = new BigDecimal("0.005");

    @Override
    public BigDecimal calculateInterest(Account account) {
        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            return account.getBalance().multiply(INTEREST_RATE);
        }
        return BigDecimal.ZERO;
    }
}
