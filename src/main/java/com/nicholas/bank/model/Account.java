package com.nicholas.bank.model;

import com.nicholas.bank.exception.InsufficientFundsException;
import com.nicholas.bank.util.Money;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Base class representing a bank account.
 *
 * <p><b>OOP concept – Abstraction &amp; Inheritance:</b> {@code Account} is {@code abstract}
 * because "a generic account" does not exist in a real bank – every real account is a specific
 * kind such as a {@link SavingsAccount} or a {@link CheckingAccount}. By putting the shared
 * state (account number, owner ID, balance, transaction history) and shared behaviour
 * (deposit, withdraw, transfer) here, subclasses only need to specify how they differ.</p>
 *
 * <p><b>OOP concept – Encapsulation:</b> the {@code balance} and {@code transactions} list are
 * {@code private} / {@code protected} so outside code cannot arbitrarily modify the balance or
 * erase history. Every change must go through validated methods like {@link #deposit} or
 * {@link #withdraw}.</p>
 */
public abstract class Account {

    private final String accountNumber;
    private final String customerId;
    protected BigDecimal balance;
    private final List<Transaction> transactions;

    /**
     * Creates a new account with an optional opening balance.
     *
     * @param accountNumber unique account identifier (e.g. "ACC-1001")
     * @param customerId    ID of the customer who owns this account
     * @param initialDeposit opening deposit (must be &gt;= 0)
     */
    protected Account(String accountNumber, String customerId, BigDecimal initialDeposit) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number must not be blank");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be blank");
        }
        BigDecimal opening = Money.normalize(initialDeposit);
        if (opening.signum() < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative");
        }

        this.accountNumber = accountNumber.trim();
        this.customerId = customerId.trim();
        this.balance = Money.ZERO;
        this.transactions = new ArrayList<>();

        if (opening.signum() > 0) {
            this.balance = opening;
            recordTransaction(TransactionType.DEPOSIT, opening, "Opening deposit");
        }
    }

    /**
     * @return the short display name of this account type (e.g. "Savings", "Checking")
     */
    public abstract String getAccountType();

    /**
     * Returns the maximum amount that can currently be withdrawn from this account.
     *
     * <p><b>OOP concept – Polymorphism:</b> {@link #withdraw} calls this abstract method
     * without knowing whether {@code this} is a {@link SavingsAccount} (only the current
     * balance) or a {@link CheckingAccount} (current balance + overdraft limit). Each
     * subclass provides its own rule.</p>
     *
     * @return maximum withdrawable amount (&gt;= 0)
     */
    public abstract BigDecimal getMaxWithdrawable();

    /**
     * Deposits a positive amount into this account and logs a transaction.
     *
     * @param amount      amount to add (must be &gt; 0)
     * @param description human-readable note for the transaction log
     */
    public void deposit(BigDecimal amount, String description) {
        BigDecimal validAmount = Money.requirePositive(amount);
        balance = balance.add(validAmount);
        recordTransaction(
                TransactionType.DEPOSIT,
                validAmount,
                (description == null || description.isBlank()) ? "Cash deposit" : description
        );
    }

    /**
     * Convenience overload with a default description.
     *
     * @param amount amount to add (must be &gt; 0)
     */
    public void deposit(BigDecimal amount) {
        deposit(amount, "Cash deposit");
    }

    /**
     * Withdraws a positive amount from this account if allowed by {@link #getMaxWithdrawable()}.
     *
     * @param amount      amount to withdraw (must be &gt; 0)
     * @param description human-readable note for the transaction log
     * @throws InsufficientFundsException if {@code amount} exceeds {@link #getMaxWithdrawable()}
     */
    public void withdraw(BigDecimal amount, String description) throws InsufficientFundsException {
        BigDecimal validAmount = Money.requirePositive(amount);
        BigDecimal available = getMaxWithdrawable();

        if (validAmount.compareTo(available) > 0) {
            throw new InsufficientFundsException(accountNumber, validAmount, available);
        }

        balance = balance.subtract(validAmount);
        recordTransaction(
                TransactionType.WITHDRAWAL,
                validAmount,
                (description == null || description.isBlank()) ? "Cash withdrawal" : description
        );
    }

    /**
     * Convenience overload with a default description.
     *
     * @param amount amount to withdraw (must be &gt; 0)
     * @throws InsufficientFundsException if {@code amount} exceeds {@link #getMaxWithdrawable()}
     */
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        withdraw(amount, "Cash withdrawal");
    }

    /**
     * Transfers money from this account to {@code target}. Both accounts record a matching
     * transfer transaction so the audit trail stays complete on both sides.
     *
     * @param target the destination account (must not be {@code null} or the same account)
     * @param amount the positive amount to transfer
     * @throws InsufficientFundsException if this account cannot cover the transfer
     */
    public void transferTo(Account target, BigDecimal amount) throws InsufficientFundsException {
        Objects.requireNonNull(target, "Target account must not be null");
        if (this.accountNumber.equals(target.accountNumber)) {
            throw new IllegalArgumentException("Cannot transfer money to the same account");
        }

        BigDecimal validAmount = Money.requirePositive(amount);
        BigDecimal available = getMaxWithdrawable();
        if (validAmount.compareTo(available) > 0) {
            throw new InsufficientFundsException(accountNumber, validAmount, available);
        }

        this.balance = this.balance.subtract(validAmount);
        this.recordTransaction(
                TransactionType.TRANSFER_OUT,
                validAmount,
                "Transfer to " + target.getAccountNumber()
        );

        target.balance = target.balance.add(validAmount);
        target.recordTransaction(
                TransactionType.TRANSFER_IN,
                validAmount,
                "Transfer from " + this.accountNumber
        );
    }

    /**
     * Appends a new entry to the account's transaction history.
     *
     * @param type        the kind of transaction
     * @param amount      the positive amount involved
     * @param description a short note explaining the entry
     */
    protected void recordTransaction(TransactionType type, BigDecimal amount, String description) {
        transactions.add(new Transaction(type, amount, balance, LocalDateTime.now(), description));
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    /**
     * Returns an unmodifiable view of the transactions so callers can read the history
     * without being able to tamper with it (defensive encapsulation).
     *
     * @return read-only list of transactions in chronological order
     */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    @Override
    public String toString() {
        return String.format("%-10s | %-10s | Owner: %-8s | Balance: %12s",
                accountNumber, getAccountType(), customerId, Money.format(balance));
    }
}
