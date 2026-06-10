package com.bank.strategy;

import com.bank.model.Account;
import com.bank.model.FixedDepositAccount;
import java.math.BigDecimal;

/**
 * Calculates interest for Fixed Deposit accounts (based on their rate, e.g. 6.5%).
 */
public class FixedDepositInterestStrategy implements InterestStrategy {
    @Override
    public BigDecimal calculateInterest(Account account) {
        if (account instanceof FixedDepositAccount) {
            FixedDepositAccount fd = (FixedDepositAccount) account;
            if (fd.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                return fd.getBalance().multiply(fd.getInterestRate());
            }
        }
        return BigDecimal.ZERO;
    }
}
