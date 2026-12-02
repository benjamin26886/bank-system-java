package com.nicholas.bank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a bank customer who can own one or more accounts.
 *
 * <p><b>OOP concept – Encapsulation &amp; Composition:</b> a {@code Customer} keeps track of
 * their profile information and the account numbers they own. The internal list of account
 * numbers is exposed only through an unmodifiable view ({@link #getAccountNumbers()}) so
 * callers must use {@link #addAccountNumber(String)} to link an account.</p>
 */
public class Customer {

    private final String customerId;
    private final String name;
    private final String email;
    private final List<String> accountNumbers;

    /**
     * @param customerId unique customer ID (e.g. "CUST-101")
     * @param name       customer's full name
     * @param email      customer's contact email
     */
    public Customer(String customerId, String name, String email) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("A valid email address is required");
        }
        this.customerId = customerId.trim();
        this.name = name.trim();
        this.email = email.trim();
        this.accountNumbers = new ArrayList<>();
    }

    /**
     * Associates a newly opened account with this customer.
     *
     * @param accountNumber the account number to add
     */
    public void addAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number must not be blank");
        }
        if (!accountNumbers.contains(accountNumber)) {
            accountNumbers.add(accountNumber);
        }
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<String> getAccountNumbers() {
        return Collections.unmodifiableList(accountNumbers);
    }

    @Override
    public String toString() {
        return String.format("%-10s | %-22s | %-26s | Accounts: %d",
                customerId, name, email, accountNumbers.size());
    }
}
