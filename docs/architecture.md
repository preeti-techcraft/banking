# Banking System Architecture & Documentation

## 1. Architecture Design
The Banking System uses a robust, layered monolithic architecture separated into clear domains:
- **Model (`com.bank.model`)**: Contains POJOs and core entities like `Account`, `Customer`, and `Transaction`.
- **Service (`com.bank.service`)**: Contains business logic orchestration. The `BankingSystem` acts as the main facade handling all operations. `ReportingService` generates the UI dashboard.
- **Strategy (`com.bank.strategy`)**: Encapsulates interchangeable business rules, notably the calculation of interest rates.
- **Util (`com.bank.util`)**: Contains cross-cutting concerns such as logging (`Logger`), data persistence (`FilePersistenceManager`), object creation (`AccountFactory`), and event observation.

This decoupled structure ensures the Single Responsibility Principle is followed.

## 2. Code Explanations
The entry point of the application is `Main.java`, which initializes the `BankingSystem` singleton. If no existing `bank_data.dat` is found in the `data/` folder, the `Main` class invokes a `seedData()` method to procedurally generate 1,250 accounts and simulate realistic transactions.

When a user calls an operation like `transferFunds()`, the `BankingSystem` verifies accounts, applies atomic deductions and additions, records the `Transaction` in the ledger, and triggers the `Observer` pattern to notify any listening services (like `EmailNotificationListener`).

## 3. Java Feature Implementations
- **Java Streams**: Heavily used in `ReportingService` and `BankingSystem` to aggregate balances, filter accounts by type, and extract High-Value accounts in a functional style.
- **Lambda Expressions**: Passed into streams and `Optional` mapping methods for concise, inline functional processing.
- **Optional**: The `getCustomer(String id)` method returns `Optional<Customer>` rather than `null`, protecting downstream logic from accidental `NullPointerException`s.
- **DateTime API**: `LocalDateTime` and `LocalDate` are used for all transaction timestamps, enabling accurate tracking of daily transaction quotas.
- **Collections Framework**: `HashMap` is utilized for `O(1)` fast retrieval of Accounts and Customers. `ArrayList` stores the ledger of transactions sequentially.

## 4. Design Pattern Usage
- **Singleton**: Controls access to the central `BankingSystem` ledger, `FilePersistenceManager`, and `Logger`.
- **Factory**: The `AccountFactory` evaluates the account string (e.g., `"SAVINGS"`) and encapsulates the logic of instantiating the correct subclass.
- **Strategy**: Prevents massive `if/else` blocks in interest calculation by routing `SavingsAccount` objects to `SavingsInterestStrategy` and `CurrentAccount` objects to `CurrentInterestStrategy`.
- **Observer**: `BankingSystem` maintains a list of `EventListener`s. When a transaction commits, it iterates through observers, decoupling core banking from external alert systems.
- **Builder**: Used heavily in `Customer.Builder` and `Transaction.Builder` to prevent the use of giant, unreadable constructors.

## 5. Testing Strategy
Unit tests are implemented inside `src/test/java/com/bank/TestRunner.java`. A custom lightweight testing framework was built to avoid external dependencies. It focuses on:
- **Positive Testing**: Verifying that a `deposit` increases balance and a `transfer` correctly adjusts both source and target balances.
- **Negative Testing**: Using `try/catch` blocks to assert that `InsufficientFundsException` is thrown when attempting to overdraw a Savings account.

## 6. Performance Considerations
- **Memory Management**: The ledger uses basic `ArrayList`s. In a high-throughput production environment, this list would be bounded or flushed to an SQL database to avoid `OutOfMemoryError`.
- **Serialization Overhead**: `ObjectOutputStream` is used for simplicity. To optimize performance, this could be migrated to a high-speed binary format or JSON mapping using Jackson.
- **I/O Blocking**: The file-based `Logger` uses an auto-flushing `PrintWriter`. Under high load, an asynchronous logger queue would be required to prevent file I/O from blocking the main transaction thread.
