package com.bank;

import com.bank.service.BankingSystem;
import com.bank.model.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.LoanAccount;

import java.math.BigDecimal;

/**
 * A simple custom test runner to verify core banking functionalities.
 */
public class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("Starting Bank Tests...\n");
        
        testCustomerRegistration();
        testAccountCreation();
        testDepositAndWithdrawal();
        testTransfer();
        testLoanProcessing();
        testInterestCalculation();
        
        System.out.println("\nTest Summary: " + passed + " Passed, " + failed + " Failed.");
    }

    private static void assertEqual(BigDecimal expected, BigDecimal actual, String testName) {
        if (expected.compareTo(actual) == 0) {
            System.out.println("[PASS] " + testName);
            passed++;
        } else {
            System.err.println("[FAIL] " + testName + " - Expected: " + expected + ", Actual: " + actual);
            failed++;
        }
    }

    private static void assertTrue(boolean condition, String testName) {
        if (condition) {
            System.out.println("[PASS] " + testName);
            passed++;
        } else {
            System.err.println("[FAIL] " + testName);
            failed++;
        }
    }

    private static void testCustomerRegistration() {
        BankingSystem system = BankingSystem.getInstance();
        Customer c = system.registerCustomer("John", "Doe", "john@example.com", "1234567890");
        assertTrue(c != null && c.getId() != null, "Customer Registration");
    }

    private static void testAccountCreation() {
        BankingSystem system = BankingSystem.getInstance();
        Customer c = system.getAllCustomers().iterator().next();
        try {
            Account acc = system.createAccount(c.getId(), "SAVINGS");
            assertTrue(acc != null && acc.getAccountType().equals("SAVINGS"), "Savings Account Creation");
        } catch (BankException e) {
            assertTrue(false, "Savings Account Creation threw exception");
        }
    }

    private static void testDepositAndWithdrawal() {
        BankingSystem system = BankingSystem.getInstance();
        Customer c = system.getAllCustomers().iterator().next();
        try {
            Account acc = system.createAccount(c.getId(), "SAVINGS");
            system.deposit(acc.getId(), new BigDecimal("500.00"));
            assertEqual(new BigDecimal("500.00"), acc.getBalance(), "Deposit 500");
            
            system.withdraw(acc.getId(), new BigDecimal("200.00"));
            assertEqual(new BigDecimal("300.00"), acc.getBalance(), "Withdraw 200");
            
            try {
                system.withdraw(acc.getId(), new BigDecimal("1000.00"));
                assertTrue(false, "Overdraw should fail");
            } catch (BankException e) {
                assertTrue(true, "Overdraw correctly threw exception");
            }
        } catch (BankException e) {
            assertTrue(false, "Deposit/Withdraw test threw unexpected exception");
        }
    }

    private static void testTransfer() {
        BankingSystem system = BankingSystem.getInstance();
        Customer c = system.getAllCustomers().iterator().next();
        try {
            Account acc1 = system.createAccount(c.getId(), "SAVINGS");
            Account acc2 = system.createAccount(c.getId(), "CURRENT", new BigDecimal("500")); // 500 overdraft
            
            system.deposit(acc1.getId(), new BigDecimal("1000.00"));
            system.transferFunds(acc1.getId(), acc2.getId(), new BigDecimal("300.00"));
            
            assertEqual(new BigDecimal("700.00"), acc1.getBalance(), "Transfer Source Balance");
            assertEqual(new BigDecimal("300.00"), acc2.getBalance(), "Transfer Destination Balance");
        } catch (BankException e) {
            assertTrue(false, "Transfer test threw exception");
        }
    }

    private static void testLoanProcessing() {
        BankingSystem system = BankingSystem.getInstance();
        Customer c = system.getAllCustomers().iterator().next();
        try {
            Account current = system.createAccount(c.getId(), "CURRENT");
            system.deposit(current.getId(), new BigDecimal("1000.00"));
            
            Account loan = system.applyForLoan(c.getId(), new BigDecimal("5000.00"), new BigDecimal("0.05"));
            assertEqual(new BigDecimal("-5000.00"), loan.getBalance(), "Loan Initial Balance");
            
            system.payLoanInstallment(loan.getId(), current.getId(), new BigDecimal("1000.00"));
            assertEqual(new BigDecimal("-4000.00"), loan.getBalance(), "Loan Balance After Payment");
            assertEqual(new BigDecimal("0.00"), current.getBalance(), "Checking Balance After Payment");
        } catch (BankException e) {
            assertTrue(false, "Loan test threw exception");
        }
    }

    private static void testInterestCalculation() {
        BankingSystem system = BankingSystem.getInstance();
        Customer c = system.getAllCustomers().iterator().next();
        try {
            Account savings = system.createAccount(c.getId(), "SAVINGS");
            system.deposit(savings.getId(), new BigDecimal("1000.00"));
            
            Account loan = system.applyForLoan(c.getId(), new BigDecimal("10000.00"), new BigDecimal("0.05"));
            
            system.calculateAndApplyInterest(); // 3% for savings, 5% for loan
            
            assertEqual(new BigDecimal("1030.00"), savings.getBalance(), "Savings Interest Calculation");
            assertEqual(new BigDecimal("-10500.00"), loan.getBalance(), "Loan Interest Calculation");
        } catch (BankException e) {
            assertTrue(false, "Interest calculation test threw exception");
        }
    }
}
