package com.bank.service;

import com.bank.model.exception.AccountNotFoundException;
import com.bank.model.exception.BankException;
import com.bank.model.exception.InsufficientFundsException;
import com.bank.model.exception.InvalidTransactionException;
import com.bank.util.AccountFactory;
import com.bank.model.*;
import com.bank.util.EventListener;
import com.bank.strategy.InterestStrategy;
import com.bank.strategy.LoanInterestStrategy;
import com.bank.strategy.SavingsInterestStrategy;
import com.bank.strategy.CurrentInterestStrategy;
import com.bank.strategy.FixedDepositInterestStrategy;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Singleton Facade for the entire Banking System.
 */
public class BankingSystem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private static transient volatile BankingSystem instance;

    private final Map<String, Customer> customers;
    private final Map<String, Account> accounts;
    private final List<Transaction> transactions;
    
    private transient List<EventListener> listeners;
    private transient Logger logger;

    private BankingSystem() {
        this.customers = new HashMap<>();
        this.accounts = new HashMap<>();
        this.transactions = new ArrayList<>();
        initTransients();
    }

    public static BankingSystem getInstance() {
        if (instance == null) {
            synchronized (BankingSystem.class) {
                if (instance == null) {
                    instance = new BankingSystem();
                }
            }
        }
        return instance;
    }
    
    // Called when loading from file or creating new
    protected Object readResolve() {
        initTransients();
        return this;
    }
    
    private void initTransients() {
        this.listeners = new ArrayList<>();
        this.logger = Logger.getInstance();
    }
    
    // For injecting loaded state
    public static void setInstance(BankingSystem loadedSystem) {
        synchronized (BankingSystem.class) {
            instance = loadedSystem;
            if (instance != null) {
                instance.initTransients();
            }
        }
    }

    public void addListener(EventListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    private void notifyListeners(Transaction transaction) {
        for (EventListener listener : listeners) {
            listener.onTransactionCompleted(transaction);
        }
    }

    // 1. Register Customer
    public Customer registerCustomer(String firstName, String lastName, String email, String phone) {
        long start = System.nanoTime();
        Customer customer = new Customer.Builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phoneNumber(phone)
                .build();
        customers.put(customer.getId(), customer);
        logger.info("Customer registered: " + customer.getId());
        logger.performance("registerCustomer", (System.nanoTime() - start) / 1_000_000);
        return customer;
    }

    // 2. Create Account
    public Account createAccount(String customerId, String type, BigDecimal... params) throws BankException {
        long start = System.nanoTime();
        if (!customers.containsKey(customerId)) {
            throw new BankException("Customer not found with ID: " + customerId);
        }
        
        Account account = AccountFactory.createAccount(type, customerId, params);
        accounts.put(account.getId(), account);
        logger.info("Account created: " + account.getId() + " Type: " + type);
        logger.performance("createAccount", (System.nanoTime() - start) / 1_000_000);
        return account;
    }

    // 3. Close Account
    public void closeAccount(String accountId) throws BankException {
        Account account = getAccount(accountId);
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new InvalidTransactionException("Cannot close account with non-zero balance: " + account.getBalance());
        }
        accounts.remove(accountId);
        logger.info("Account closed: " + accountId);
    }

    // 4. Deposit
    public void deposit(String accountId, BigDecimal amount) throws BankException {
        long start = System.nanoTime();
        Account account = getAccount(accountId);
        account.deposit(amount);
        
        Transaction tx = new Transaction.Builder()
                .accountId(accountId)
                .amount(amount)
                .type(TransactionType.DEPOSIT)
                .description("Deposit")
                .build();
        transactions.add(tx);
        notifyListeners(tx);
        logger.info("Deposit: " + amount + " to " + accountId);
        logger.performance("deposit", (System.nanoTime() - start) / 1_000_000);
    }

    // 5. Withdraw
    public void withdraw(String accountId, BigDecimal amount) throws BankException {
        long start = System.nanoTime();
        Account account = getAccount(accountId);
        account.withdraw(amount);
        
        Transaction tx = new Transaction.Builder()
                .accountId(accountId)
                .amount(amount)
                .type(TransactionType.WITHDRAWAL)
                .description("Withdrawal")
                .build();
        transactions.add(tx);
        notifyListeners(tx);
        logger.info("Withdrawal: " + amount + " from " + accountId);
        logger.performance("withdraw", (System.nanoTime() - start) / 1_000_000);
    }

    // 6. Transfer Funds
    public void transferFunds(String fromAccountId, String toAccountId, BigDecimal amount) throws BankException {
        long start = System.nanoTime();
        if (fromAccountId.equals(toAccountId)) {
            throw new InvalidTransactionException("Cannot transfer to the same account");
        }
        
        Account fromAcc = getAccount(fromAccountId);
        Account toAcc = getAccount(toAccountId);
        
        fromAcc.withdraw(amount);
        toAcc.deposit(amount);
        
        Transaction tx = new Transaction.Builder()
                .accountId(fromAccountId)
                .targetAccountId(toAccountId)
                .amount(amount)
                .type(TransactionType.TRANSFER)
                .description("Transfer to " + toAccountId)
                .build();
        transactions.add(tx);
        notifyListeners(tx);
        logger.info("Transfer: " + amount + " from " + fromAccountId + " to " + toAccountId);
        logger.performance("transferFunds", (System.nanoTime() - start) / 1_000_000);
    }

    // 7. Check Balance
    public BigDecimal checkBalance(String accountId) throws BankException {
        return getAccount(accountId).getBalance();
    }

    // 8. Get Transaction History
    public List<Transaction> getTransactionHistory(String accountId) {
        return transactions.stream()
                .filter(t -> t.getAccountId().equals(accountId) || 
                            (t.getTargetAccountId() != null && t.getTargetAccountId().equals(accountId)))
                .sorted(Comparator.comparing(Transaction::getTimestamp).reversed())
                .collect(Collectors.toList());
    }

    // 9. Apply for Loan
    public Account applyForLoan(String customerId, BigDecimal amount, BigDecimal interestRate) throws BankException {
        Account loanAccount = createAccount(customerId, "LOAN", amount, interestRate);
        
        Transaction tx = new Transaction.Builder()
                .accountId(loanAccount.getId())
                .amount(amount)
                .type(TransactionType.LOAN_DISBURSED)
                .description("Loan Disbursed")
                .build();
        transactions.add(tx);
        notifyListeners(tx);
        return loanAccount;
    }

    // 10. Pay Loan Installment
    public void payLoanInstallment(String loanAccountId, String fromAccountId, BigDecimal amount) throws BankException {
        Account loanAcc = getAccount(loanAccountId);
        if (!(loanAcc instanceof LoanAccount)) {
            throw new InvalidTransactionException("Target account is not a loan account");
        }
        
        Account fromAcc = getAccount(fromAccountId);
        fromAcc.withdraw(amount);
        loanAcc.deposit(amount); // Deposit on loan account reduces debt
        
        Transaction tx = new Transaction.Builder()
                .accountId(fromAccountId)
                .targetAccountId(loanAccountId)
                .amount(amount)
                .type(TransactionType.LOAN_PAYMENT)
                .description("Loan Installment Payment")
                .build();
        transactions.add(tx);
        notifyListeners(tx);
        logger.info("Loan payment: " + amount + " to " + loanAccountId);
    }

    // 11. Calculate and Apply Interest
    public void calculateAndApplyInterest() {
        long start = System.nanoTime();
        InterestStrategy savingsStrategy = new SavingsInterestStrategy();
        InterestStrategy currentStrategy = new CurrentInterestStrategy();
        InterestStrategy fdStrategy = new FixedDepositInterestStrategy();
        InterestStrategy loanStrategy = new LoanInterestStrategy();
        
        for (Account account : accounts.values()) {
            try {
                if (account instanceof SavingsAccount) {
                    BigDecimal interest = savingsStrategy.calculateInterest(account);
                    if (interest.compareTo(BigDecimal.ZERO) > 0) {
                        account.applyInterest(interest);
                        recordInterestTransaction(account.getId(), interest, "Savings Interest Applied");
                    }
                } else if (account instanceof CurrentAccount) {
                    BigDecimal interest = currentStrategy.calculateInterest(account);
                    if (interest.compareTo(BigDecimal.ZERO) > 0) {
                        account.applyInterest(interest);
                        recordInterestTransaction(account.getId(), interest, "Current Account Interest Applied");
                    }
                } else if (account instanceof FixedDepositAccount) {
                    BigDecimal interest = fdStrategy.calculateInterest(account);
                    if (interest.compareTo(BigDecimal.ZERO) > 0) {
                        account.applyInterest(interest);
                        recordInterestTransaction(account.getId(), interest, "Fixed Deposit Interest Applied");
                    }
                } else if (account instanceof LoanAccount) {
                    BigDecimal interest = loanStrategy.calculateInterest(account);
                    if (interest.compareTo(BigDecimal.ZERO) > 0) {
                        // For a loan, interest increases the debt (makes balance more negative)
                        // We use a workaround since withdraw is not supported directly for Loans
                        ((LoanAccount) account).balance = ((LoanAccount) account).balance.subtract(interest);
                        recordInterestTransaction(account.getId(), interest, "Loan Interest Charged");
                    }
                }
            } catch (Exception e) {
                logger.error("Failed to apply interest for account: " + account.getId(), e);
            }
        }
        logger.performance("calculateAndApplyInterest", (System.nanoTime() - start) / 1_000_000);
    }
    
    private void recordInterestTransaction(String accountId, BigDecimal amount, String description) {
        Transaction tx = new Transaction.Builder()
                .accountId(accountId)
                .amount(amount)
                .type(TransactionType.INTEREST_APPLIED)
                .description(description)
                .build();
        transactions.add(tx);
    }

    public Account getAccount(String accountId) throws AccountNotFoundException {
        return Optional.ofNullable(accounts.get(accountId))
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
    }
    
    public Optional<Customer> getCustomer(String customerId) {
        return Optional.ofNullable(customers.get(customerId));
    }
    
    // For testing and visibility
    public Collection<Customer> getAllCustomers() {
        return customers.values();
    }
    
    public Collection<Account> getAllAccounts() {
        return accounts.values();
    }
}
