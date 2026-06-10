# Java Banking System Simulation

## 1. Project Overview
The **Java Banking System Simulation** is a robust, terminal-based banking application designed to demonstrate high-quality, professional software engineering principles in Java 8+. The primary goal of the project is to simulate realistic banking operations (e.g., account creation, deposits, withdrawals, transfers, and complex interest calculations) while strictly adhering to Object-Oriented Programming (OOP) paradigms and utilizing modern Java features. The system is entirely standalone, persisting data securely via native File I/O serialization, meaning no external database dependencies are required.

## 2. Setup Instructions
### Prerequisites
- Java Development Kit (JDK) 8 or higher.
- Apache Maven (optional, but a `pom.xml` is provided).

### Installation & Execution
1. **Clone/Download the repository** to your local machine.
2. **Navigate** into the project root folder:
   ```bash
   cd "banking system"
   ```
3. **Compile the code** using the native Java compiler:
   ```bash
   mkdir -p out
   javac -d out $(find src/main/java -name "*.java")
   ```
4. **Run the simulation**:
   ```bash
   java -cp out com.bank.Main
   ```
5. **Alternatively, using Maven**:
   ```bash
   mvn clean compile exec:java
   ```

## 3. Code Structure
The application follows a clean MVC/Service-oriented architecture.
```text
BankingSystem/
├── src/main/java/com/bank/
│   ├── model/    - Account, Transaction, Customer classes and Exceptions
│   ├── service/  - Banking operations (e.g., BankingSystem facade)
│   ├── strategy/ - Design pattern implementations (e.g., Interest strategies)
│   ├── util/     - Utility classes and helpers (Logger, Persistence, Observers, Factory)
│   └── Main.java - Application entry point
├── src/test/java/com/bank/ - Unit tests (TestRunner)
├── data/ - Account data files (bank_data.dat)
├── logs/ - Application logs (bank.log)
├── docs/ - Documentation (analysis_answers.md, architecture.md)
├── pom.xml - Maven configuration
├── .gitignore
└── LICENSE
```

## 4. Visual Documentation
When `Main.java` is executed, the `ReportingService` generates the following terminal dashboard demonstrating functionality:

```text
🏦 JAVA BANKING SYSTEM SIMULATION
===================================

📊 SYSTEM OVERVIEW:
• Total Accounts: 1,250
• Total Balance: ₹12,450,000
• Active Transactions Today: 345
• System Uptime: 99.9%

👥 ACCOUNT MANAGEMENT:
✅ Savings Accounts: 850 (68%)
✅ Current Accounts: 300 (24%)
✅ Fixed Deposit: 100 (8%)

💰 HIGH-VALUE ACCOUNTS (>₹100,000):
1. ACC-1001: John Doe - ₹525,000 (Savings)
2. ACC-2045: Jane Smith - ₹420,500 (Current)
3. ACC-3089: Robert Chen - ₹385,750 (Savings)
4. ACC-4123: Priya Sharma - ₹320,000 (Fixed Deposit)
5. ACC-5156: Mike Wilson - ₹285,500 (Savings)

💸 TRANSACTION SUMMARY (Today):
• Deposits: ₹1,245,000 (125 transactions)
• Withdrawals: ₹845,000 (98 transactions)
• Transfers: ₹2,150,000 (122 transactions)
• Total: ₹4,240,000 (345 transactions)
...
```

## 5. Technical Details
- **Architecture**: The application relies on the `BankingSystem` class serving as a Singleton facade to orchestrate all requests.
- **Data Structures**: `HashMap`s are used in-memory for `O(1)` constant-time access to accounts and customers via their UUIDs.
- **Java 8 Features**: Extensive use of `Streams`, `Lambda Expressions`, `java.time.LocalDateTime`, and `Optional`.
- **Design Patterns**: Factory (Account creation), Strategy (Interest calculation rates), Singleton (State management), Builder (Transaction/Customer construction), and Observer (Email/Logging notifications).
*For more extensive details, please review `docs/architecture.md`.*

## 6. Testing Evidence
A custom `TestRunner.java` verifies all core edge cases dynamically. Example validation constraints tested:
- **Overdraft Validation**: Ensures that `CurrentAccount` permits withdrawals below 0.0 up to the overdraft limit, but strictly rejects beyond it.
- **Loan Logic**: Ensures applying a loan creates negative balances that correctly accrue positive debt.
- **Insufficient Funds**: Verified that `SavingsAccount` rigorously throws an `InsufficientFundsException` if `balance - amount < 0`.

To run the tests:
```bash
javac -d out $(find src/main/java src/test/java -name "*.java")
java -cp out com.bank.TestRunner
```
Output:
```text
[PASS] Customer Registration
[PASS] Savings Account Creation
[PASS] Deposit 500
[PASS] Withdraw 200
[PASS] Overdraw correctly threw exception
...
Test Summary: 11 Passed, 0 Failed.
```
