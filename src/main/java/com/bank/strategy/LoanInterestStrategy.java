package com.bank.strategy;

import com.bank.model.Account;
import com.bank.model.LoanAccount;
import java.math.BigDecimal;

/**
 * Calculates interest for Loan accounts based on their specific interest rate.
 */
public class LoanInterestStrategy implements InterestStrategy {
    @Override
    public BigDecimal calculateInterest(Account account) {
        if (account instanceof LoanAccount) {
            LoanAccount loanAccount = (LoanAccount) account;
            // Balance is negative for loans. Interest increases debt (makes it more negative).
            // Return a positive amount representing the interest to be charged.
            if (loanAccount.getBalance().compareTo(BigDecimal.ZERO) < 0) {
                return loanAccount.getBalance().abs().multiply(loanAccount.getInterestRate());
            }
        }
        return BigDecimal.ZERO;
    }
}
