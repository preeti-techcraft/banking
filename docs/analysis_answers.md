# Analysis Questions

### 1. How do Java 8 features improve code readability and performance?
Java 8 introduced several functional programming constructs that greatly simplify code. 
- **Streams API**: Replaces verbose nested loops with functional pipelines (e.g., `filter()`, `map()`, `sorted()`). It allows declarative data processing which is more readable and, with `.parallelStream()`, can easily leverage multi-core processors to improve performance.
- **Lambda Expressions**: Reduces the boilerplate of anonymous inner classes. This makes passing behavior (like in the Observer pattern) incredibly concise.
- **Optional**: Eliminates the "Billion Dollar Mistake" of `NullPointerException`s by explicitly declaring when a value might be missing, forcing developers to handle the empty state, leading to robust code.
- **DateTime API (`java.time`)**: Thread-safe and immutable, replacing the heavily flawed `java.util.Date`, thus improving both reliability in multi-threaded environments and the readability of date/time math.

### 2. Which design patterns are most useful for banking systems?
- **Singleton**: Useful for central managers like the `BankingSystem` facade, `Logger`, or `PersistenceManager`, where exactly one instance must govern state to avoid race conditions.
- **Factory Method**: Useful for instantiating different types of accounts (Savings, Current, Fixed Deposit) without tightly coupling the core system to concrete classes.
- **Strategy**: Excellent for dynamically applying different interest rate algorithms or fee calculations based on the account type.
- **Observer**: Essential for sending decoupled asynchronous notifications (e.g., Emails, SMS, Auditing) whenever a transaction occurs.
- **Builder**: Streamlines the creation of complex objects like `Transaction` or `Customer` that require many parameters, ensuring immutability and readability.

### 3. How does garbage collection affect application performance?
Garbage Collection (GC) automates memory management by reclaiming memory used by unreferenced objects. While this prevents memory leaks, it introduces CPU overhead. "Stop-the-world" GC pauses can interrupt transaction processing latency. In a high-frequency banking system, creating too many short-lived objects (high allocation rate) triggers frequent minor collections. Tuning the JVM (e.g., using G1GC or ZGC) and reusing objects (like object pooling for transactions, though not implemented here) minimizes these pauses and maintains consistent application throughput.

### 4. What exception handling strategies are most effective?
- **Custom Exception Hierarchies**: Using a base `BankException` extended by specific business exceptions like `InsufficientFundsException` or `AccountNotFoundException` allows granular catching and precise user feedback.
- **Fail-Fast Principle**: Validating input parameters immediately (e.g., rejecting negative deposit amounts) prevents processing bad data deep in the business logic.
- **Centralized Logging**: Catching exceptions at the service boundaries (e.g., in the `ReportingService` or `Main`) and logging the full stack trace securely, while returning a sanitized message to the client, protects sensitive implementation details.

### 5. How can collections be optimized for banking operations?
- **Choosing the Right Data Structure**: Using `HashMap` or `ConcurrentHashMap` for storing accounts allows `O(1)` constant time retrieval by Account ID, which is critical for high-speed transaction routing.
- **Thread Safety**: For real-world systems, wrapping collections in `Collections.synchronizedMap()` or using `ConcurrentHashMap` prevents data corruption during parallel transactions.
- **Pre-sizing Collections**: Initializing collections like `ArrayList` or `HashMap` with an expected capacity prevents expensive array reallocation and memory copying as the dataset grows.
