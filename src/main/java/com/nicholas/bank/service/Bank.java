package com.nicholas.bank.service;

import com.nicholas.bank.exception.AccountNotFoundException;
import com.nicholas.bank.exception.CustomerNotFoundException;
import com.nicholas.bank.exception.InsufficientFundsException;
import com.nicholas.bank.model.Account;
import com.nicholas.bank.model.CheckingAccount;
import com.nicholas.bank.model.Customer;
import com.nicholas.bank.model.InterestBearing;
import com.nicholas.bank.model.SavingsAccount;
import com.nicholas.bank.util.Money;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class that coordinates customers, accounts, transactions, and bank-wide reports.
 *
 * <p><b>Why a separate service class?</b> While an {@link Account} knows how to manage its
 * own balance, someone needs to keep track of <i>all</i> customers and accounts, generate
 * unique IDs, look up accounts by number, and compute summary reports across the whole bank.
 * Putting that responsibility in {@code Bank} keeps the model classes focused on one thing
 * (the <i>Single Responsibility Principle</i>).</p>
 *
 * <p><b>Data structures:</b> customers and accounts are stored in {@link LinkedHashMap}s
 * keyed by their ID / account number. That gives <b>O(1)</b> average-time lookups while
 * preserving the order in which customers and accounts were created.</p>
 */
public class Bank {

    private final String bankName;
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private int nextCustomerSequence = 101;
    private int nextAccountSequence = 1001;

    public Bank(String bankName) {
        if (bankName == null || bankName.isBlank()) {
            throw new IllegalArgumentException("Bank name must not be blank");
        }
        this.bankName = bankName.trim();
    }

    public String getBankName() {
        return bankName;
    }

    // -------------------------------------------------------------------------
    // Customer operations
    // -------------------------------------------------------------------------

    /**
     * Registers a new customer and assigns a sequential ID such as {@code CUST-101}.
     *
     * @param name  customer's full name
     * @param email customer's email address
     * @return the newly created {@link Customer}
     */
    public Customer registerCustomer(String name, String email) {
        String customerId = String.format("CUST-%d", nextCustomerSequence++);
        Customer customer = new Customer(customerId, name, email);
        customers.put(customerId, customer);
        return customer;
    }

    /**
     * Looks up a customer by ID or throws {@link CustomerNotFoundException}.
     */
    public Customer getCustomer(String customerId) throws CustomerNotFoundException {
        Customer customer = (customerId == null) ? null : customers.get(customerId.trim());
        if (customer == null) {
            throw new CustomerNotFoundException(String.valueOf(customerId));
        }
        return customer;
    }

    public Collection<Customer> getAllCustomers() {
        return Collections.unmodifiableCollection(customers.values());
    }

    // -------------------------------------------------------------------------
    // Account creation & lookup
    // -------------------------------------------------------------------------

    /**
     * Opens a new {@link SavingsAccount} for an existing customer.
     *
     * @param customerId         owner's customer ID
     * @param initialDeposit     opening balance (&gt;= 0)
     * @param annualInterestRate annual interest rate as a decimal (e.g. {@code 0.04} for 4%)
     * @return the newly opened {@link SavingsAccount}
     * @throws CustomerNotFoundException if the customer ID does not exist
     */
    public SavingsAccount openSavingsAccount(String customerId,
                                             BigDecimal initialDeposit,
                                             BigDecimal annualInterestRate)
            throws CustomerNotFoundException {
        Customer customer = getCustomer(customerId);
        String accountNumber = nextAccountNumber();
        SavingsAccount account = new SavingsAccount(
                accountNumber, customer.getCustomerId(), initialDeposit, annualInterestRate);
        registerAccount(customer, account);
        return account;
    }

    /**
     * Opens a new {@link CheckingAccount} for an existing customer.
     *
     * @param customerId     owner's customer ID
     * @param initialDeposit opening balance (&gt;= 0)
     * @param overdraftLimit maximum allowed overdraft (&gt;= 0)
     * @return the newly opened {@link CheckingAccount}
     * @throws CustomerNotFoundException if the customer ID does not exist
     */
    public CheckingAccount openCheckingAccount(String customerId,
                                               BigDecimal initialDeposit,
                                               BigDecimal overdraftLimit)
            throws CustomerNotFoundException {
        Customer customer = getCustomer(customerId);
        String accountNumber = nextAccountNumber();
        CheckingAccount account = new CheckingAccount(
                accountNumber, customer.getCustomerId(), initialDeposit, overdraftLimit);
        registerAccount(customer, account);
        return account;
    }

    private String nextAccountNumber() {
        return String.format("ACC-%d", nextAccountSequence++);
    }

    private void registerAccount(Customer customer, Account account) {
        accounts.put(account.getAccountNumber(), account);
        customer.addAccountNumber(account.getAccountNumber());
    }

    /**
     * Looks up an account by number or throws {@link AccountNotFoundException}.
     */
    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        Account account = (accountNumber == null) ? null : accounts.get(accountNumber.trim());
        if (account == null) {
            throw new AccountNotFoundException(String.valueOf(accountNumber));
        }
        return account;
    }

    public Collection<Account> getAllAccounts() {
        return Collections.unmodifiableCollection(accounts.values());
    }

    /**
     * Returns all accounts owned by a given customer using the Java Streams API.
     */
    public List<Account> getAccountsForCustomer(String customerId) throws CustomerNotFoundException {
        Customer customer = getCustomer(customerId);
        return customer.getAccountNumbers().stream()
                .map(accounts::get)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Transactions (deposit, withdraw, transfer, monthly interest)
    // -------------------------------------------------------------------------

    public void deposit(String accountNumber, BigDecimal amount, String description)
            throws AccountNotFoundException {
        Account account = getAccount(accountNumber);
        account.deposit(amount, description);
    }

    public void withdraw(String accountNumber, BigDecimal amount, String description)
            throws AccountNotFoundException, InsufficientFundsException {
        Account account = getAccount(accountNumber);
        account.withdraw(amount, description);
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount)
            throws AccountNotFoundException, InsufficientFundsException {
        Account source = getAccount(fromAccountNumber);
        Account target = getAccount(toAccountNumber);
        source.transferTo(target, amount);
    }

    /**
     * Applies one month of interest to every account in the bank that implements
     * {@link InterestBearing}.
     *
     * <p><b>OOP concept – Programming to an interface:</b> this loop checks whether an
     * account implements {@link InterestBearing} using Java 16+ pattern matching for
     * {@code instanceof}. It does not care which concrete class the account is.</p>
     *
     * @return the total interest credited across all interest-bearing accounts
     */
    public BigDecimal applyMonthlyInterestToAll() {
        BigDecimal totalInterest = Money.ZERO;
        for (Account account : accounts.values()) {
            if (account instanceof InterestBearing interestBearing) {
                totalInterest = totalInterest.add(interestBearing.applyMonthlyInterest());
            }
        }
        return totalInterest;
    }

    // -------------------------------------------------------------------------
    // Java Streams analytics & reporting
    // -------------------------------------------------------------------------

    /**
     * Sums all positive account balances in the bank using a Java Stream pipeline.
     *
     * @return total positive deposits held by the bank
     */
    public BigDecimal getTotalDeposits() {
        return accounts.values().stream()
                .map(Account::getBalance)
                .filter(balance -> balance.signum() > 0)
                .reduce(Money.ZERO, BigDecimal::add);
    }

    /**
     * Returns the top {@code limit} accounts ranked by highest balance using Java Streams.
     *
     * @param limit maximum number of accounts to return (&gt; 0)
     * @return list of accounts sorted by balance descending
     */
    public List<Account> getTopAccounts(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }
        return accounts.values().stream()
                .sorted(Comparator.comparing(Account::getBalance).reversed())
                .limit(limit)
                .toList();
    }
}
