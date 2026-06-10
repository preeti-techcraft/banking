package com.bank.util;

import com.bank.model.Account;
import com.bank.model.CurrentAccount;
import com.bank.model.LoanAccount;
import com.bank.model.SavingsAccount;
import com.bank.model.FixedDepositAccount;

import java.math.BigDecimal;

/**
 * Factory class for creating different types of accounts.
 * Implements the Factory Method design pattern.
 */
public class AccountFactory {

    public static Account createAccount(String type, String customerId, BigDecimal... params) {
        if (type == null) {
            throw new IllegalArgumentException("Account type cannot be null");
        }

        switch (type.toUpperCase()) {
            case "SAVINGS":
                return new SavingsAccount(customerId);
            case "CURRENT":
                BigDecimal overdraftLimit = params.length > 0 ? params[0] : new BigDecimal("1000.00");
                return new CurrentAccount(customerId, overdraftLimit);
            case "LOAN":
                if (params.length < 1) {
                    throw new IllegalArgumentException("Loan account requires initial amount");
                }
                BigDecimal initialAmount = params[0];
                BigDecimal interestRate = params.length > 1 ? params[1] : new BigDecimal("0.05");
                return new LoanAccount(customerId, initialAmount, interestRate);
            case "FIXED_DEPOSIT":
                if (params.length < 1) {
                    throw new IllegalArgumentException("Fixed deposit requires initial amount");
                }
                BigDecimal fdAmount = params[0];
                int maturityMonths = params.length > 1 ? params[1].intValue() : 12;
                BigDecimal fdInterestRate = params.length > 2 ? params[2] : new BigDecimal("0.065");
                return new FixedDepositAccount(customerId, fdAmount, maturityMonths, fdInterestRate);
            default:
                throw new IllegalArgumentException("Unknown account type: " + type);
        }
    }
}
