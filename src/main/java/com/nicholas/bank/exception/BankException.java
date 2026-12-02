package com.nicholas.bank.exception;

/**
 * Base class for all business-rule errors in the banking application.
 *
 * <p><b>Why a custom exception hierarchy?</b> Specific exception types make error handling
 * clearer: callers can catch exactly the problem they know how to handle (for example
 * {@link InsufficientFundsException}), or catch {@code BankException} to handle any
 * banking error in one place – which is what the console UI does.</p>
 *
 * <p>It extends {@link Exception} (a <i>checked</i> exception), so the compiler forces
 * callers to either handle it or declare it. That is a good fit for expected situations
 * such as "this account does not exist" that a program should always plan for.</p>
 */
public class BankException extends Exception {

    /**
     * @param message a human-readable explanation of what went wrong
     */
    public BankException(String message) {
        super(message);
    }
}
