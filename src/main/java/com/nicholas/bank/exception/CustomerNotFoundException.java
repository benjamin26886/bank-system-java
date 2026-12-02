package com.nicholas.bank.exception;

/**
 * Thrown when an operation refers to a customer ID that does not exist in the bank.
 */
public class CustomerNotFoundException extends BankException {

    private final String customerId;

    /**
     * @param customerId the customer ID that could not be found
     */
    public CustomerNotFoundException(String customerId) {
        super("No customer found with ID '" + customerId + "'");
        this.customerId = customerId;
    }

    public String getCustomerId() {
        return customerId;
    }
}
