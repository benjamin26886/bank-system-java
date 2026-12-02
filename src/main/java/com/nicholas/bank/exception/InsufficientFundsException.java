package com.nicholas.bank.exception;

import com.nicholas.bank.util.Money;

import java.math.BigDecimal;

/**
 * Thrown when a withdrawal or transfer asks for more money than the account can provide
 * (its balance, plus the overdraft limit for checking accounts).
 *
 * <p>Besides the message, it stores the details of the failed request so that calling
 * code (or a test) can inspect them programmatically.</p>
 */
public class InsufficientFundsException extends BankException {

    private final String accountNumber;
    private final BigDecimal requested;
    private final BigDecimal available;

    /**
     * @param accountNumber the account that could not cover the request
     * @param requested     the amount that was requested
     * @param available     the amount that was actually available
     */
    public InsufficientFundsException(String accountNumber, BigDecimal requested, BigDecimal available) {
        super(String.format("Insufficient funds in account %s: requested %s, available %s",
                accountNumber, Money.format(requested), Money.format(available)));
        this.accountNumber = accountNumber;
        this.requested = requested;
        this.available = available;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getRequested() {
        return requested;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
