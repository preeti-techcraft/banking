package com.bank.strategy;

import com.bank.model.Account;
import java.math.BigDecimal;

/**
 * Strategy interface for calculating interest.
 */
public interface InterestStrategy {
    /**
     * Calculates the interest for a given account.
     * @param account The account to calculate interest for
     * @return The calculated interest amount
     */
    BigDecimal calculateInterest(Account account);
}
