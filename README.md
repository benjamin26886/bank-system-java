# Bank Account Management System (Java 17)

A clean, well-documented **Java 17** console application that models a community bank. I built this project to practice and showcase core **Object-Oriented Programming (OOP)** principles, financial precision with `BigDecimal`, modern Java features (`record`, pattern matching for `instanceof`, `Stream` API), custom checked exception hierarchies, and unit testing with **JUnit 5**.

---

## Features

- **Customer Management:** Register customers with auto-generated sequential IDs (`CUST-101`, `CUST-102`, …) and track all accounts owned by each customer.
- **Multiple Account Types:**
  - **Savings Account:** Cannot be overdrawn and earns monthly interest based on an annual percentage rate (APR).
  - **Checking Account:** Supports configurable overdraft protection so everyday payments can dip below `$0.00` up to an agreed limit.
- **Core Banking Transactions:** Deposit, withdraw, and transfer money between accounts with validation and atomic two-sided audit trails.
- **Immutable Transaction History:** Every credit and debit is recorded as an immutable Java `record` with timestamp, type, signed amount, running balance, and description.
- **Bank-Wide Analytics (Java Streams):** Calculate total positive deposits held by the bank and rank the top accounts by balance.
- **Interactive CLI + One-Click Demo Data:** Explore every feature immediately from the terminal using Option `10` to pre-populate customers, accounts, and transactions.

---

## Object-Oriented Programming (OOP) Concepts Demonstrated

| OOP Concept | Where It Is Used | Why It Matters |
| :--- | :--- | :--- |
| **Abstraction** | `Account` (abstract class) | Defines what every bank account has (`accountNumber`, `balance`, `transactions`) and does (`deposit`, `withdraw`, `transferTo`), while leaving account-specific rules (`getAccountType()`, `getMaxWithdrawable()`) to subclasses. |
| **Inheritance** | `SavingsAccount extends Account`, `CheckingAccount extends Account` | Both subclasses reuse all deposit, withdrawal, transfer, and transaction-logging code from `Account` instead of duplicating it. |
| **Polymorphism** | `Account#getMaxWithdrawable()` called inside `withdraw()` and `transferTo()` | `Account.withdraw()` asks `getMaxWithdrawable()` how much money is available without knowing whether `this` is a `SavingsAccount` (`balance`) or a `CheckingAccount` (`balance + overdraftLimit`). |
| **Interfaces** | `InterestBearing` implemented by `SavingsAccount` | Separates *what can earn interest* from the `Account` class hierarchy. `Bank.applyMonthlyInterestToAll()` loops over all accounts and credits interest to anything implementing `InterestBearing`. |
| **Encapsulation** | Private fields + `Collections.unmodifiableList(...)` in `Account` & `Customer` | Outside code cannot directly mutate an account's balance or tamper with its transaction history; all state changes go through validated methods. |
| **Immutability (`record`)** | `Transaction` | Historical transactions are facts that should never be altered after creation. Declaring `Transaction` as a Java `record` enforces immutability and validates fields in its compact constructor. |
| **Custom Exceptions** | `BankException` → `InsufficientFundsException`, `AccountNotFoundException`, `CustomerNotFoundException` | Checked exceptions force callers to handle predictable domain problems (like an overdrawn account or mistyped ID) cleanly in the UI or tests. |

---

## Architecture & Class Diagram

```mermaid
classDiagram
    direction TB

    class InterestBearing {
        <<interface>>
        +getAnnualInterestRate() BigDecimal
        +applyMonthlyInterest() BigDecimal
    }

    class Account {
        <<abstract>>
        -String accountNumber
        -String customerId
        #BigDecimal balance
        -List~Transaction~ transactions
        +deposit(BigDecimal, String) void
        +withdraw(BigDecimal, String) void
        +transferTo(Account, BigDecimal) void
        +getAccountType()* String
        +getMaxWithdrawable()* BigDecimal
    }

    class SavingsAccount {
        -BigDecimal annualInterestRate
        +getAccountType() String
        +getMaxWithdrawable() BigDecimal
        +applyMonthlyInterest() BigDecimal
    }

    class CheckingAccount {
        -BigDecimal overdraftLimit
        +getAccountType() String
        +getMaxWithdrawable() BigDecimal
        +getOverdraftLimit() BigDecimal
    }

    class Customer {
        -String customerId
        -String name
        -String email
        -List~String~ accountNumbers
        +addAccountNumber(String) void
    }

    class Transaction {
        <<record>>
        +TransactionType type
        +BigDecimal amount
        +BigDecimal balanceAfter
        +LocalDateTime timestamp
        +String description
    }

    class Bank {
        -String bankName
        -Map~String, Customer~ customers
        -Map~String, Account~ accounts
        +registerCustomer(String, String) Customer
        +openSavingsAccount(...) SavingsAccount
        +openCheckingAccount(...) CheckingAccount
        +deposit(...) void
        +withdraw(...) void
        +transfer(...) void
        +applyMonthlyInterestToAll() BigDecimal
        +getTotalDeposits() BigDecimal
        +getTopAccounts(int) List~Account~
    }

    Account <|-- SavingsAccount
    Account <|-- CheckingAccount
    InterestBearing <|.. SavingsAccount
    Account *-- Transaction : records
    Bank o-- Customer : manages
    Bank o-- Account : manages
```

---

## Project Structure

```text
bank-system-java/
├── pom.xml
├── README.md
├── LICENSE
├── .gitignore
└── src/
    ├── main/java/com/nicholas/bank/
    │   ├── Main.java
    │   ├── exception/
    │   │   ├── AccountNotFoundException.java
    │   │   ├── BankException.java
    │   │   ├── CustomerNotFoundException.java
    │   │   └── InsufficientFundsException.java
    │   ├── model/
    │   │   ├── Account.java
    │   │   ├── CheckingAccount.java
    │   │   ├── Customer.java
    │   │   ├── InterestBearing.java
    │   │   ├── SavingsAccount.java
    │   │   ├── Transaction.java
    │   │   └── TransactionType.java
    │   ├── service/
    │   │   └── Bank.java
    │   └── util/
    │       └── Money.java
    └── test/java/com/nicholas/bank/
        ├── AccountTest.java
        └── BankTest.java
```

---

## How to Build, Test, and Run

### Prerequisites
- **Java 17** or newer (`java -version`)
- **Apache Maven 3.8+** (optional — you can also compile directly with `javac`)

### Option A: Using Maven (Recommended)

```bash
# Run the JUnit 5 test suite
mvn test

# Launch the interactive console application
mvn compile exec:java
```

### Option B: Using Plain `javac` and `java` (No Maven Required)

```bash
# Compile all main source files into out/
mkdir -p out
javac -d out $(find src/main/java -name "*.java")

# Run the interactive console application
java -cp out com.nicholas.bank.Main
```

---

## Sample Console Session

```text
============================================================
       Welcome to Horizon Community Bank
       Java OOP Bank Account Management System
============================================================
Tip: Choose option 10 first to load realistic sample data!

Select an option (0-10): 10

Sample data loaded!
  Created customers: CUST-101, CUST-102, CUST-103
  Created accounts : ACC-1001, ACC-1002, ACC-1003, ACC-1004
  Sample interest credited: $30.21

Select an option (0-10): 7
Account number (e.g. ACC-1001): ACC-1002

=== Account Statement ===
Account  : ACC-1002   | Checking   | Owner: CUST-101 | Balance:    $1,800.00 | Overdraft limit: $300.00
Owner    : Alice Johnson (alice@example.com)
Available: $2,100.00
--- Transactions (3) ---
  2026-11-16 14:30:01  Deposit           +$800.00  balance      $800.00  Opening deposit
  2026-11-16 14:30:01  Deposit         +$1,200.00  balance    $2,000.00  Paycheck deposit
  2026-11-16 14:30:01  Transfer out      -$200.00  balance    $1,800.00  Transfer to ACC-1003
```

---

## What I Learned

1. **Why `double` is dangerous for money:** Floating-point numbers represent values in base 2, causing rounding surprises like `0.1 + 0.2 == 0.30000000000000004`. Centralizing `BigDecimal` scale (`2`) and banker's rounding (`RoundingMode.HALF_EVEN`) inside `Money` made every calculation deterministic.
2. **Designing for extension without `instanceof` chains:** Having `Account.withdraw()` call the abstract `getMaxWithdrawable()` method allowed `CheckingAccount` to support overdrafts without changing a single line of `Account`.
3. **Separating capabilities with interfaces:** Using `InterestBearing` meant `CheckingAccount` never had to implement a dummy `applyMonthlyInterest()` method that returns zero.

---

## Future Improvements

- **Persistence Layer:** Save and reload customers, accounts, and transactions to JSON or an embedded SQLite/H2 database using JDBC.
- **Certificate of Deposit (CD) Account:** Add a second `InterestBearing` implementation with higher APR and an early-withdrawal penalty.
- **Thread Safety:** Synchronize account transfers using ordered locks on account numbers to support concurrent threads safely.
- **CSV Statement Export:** Allow exporting an account's transaction history to a `.csv` file.
