package com.nicholas.bank.exception;

/**
 * Thrown when an operation refers to an account number that does not exist in the bank.
 */
public class AccountNotFoundException extends BankException {

    private final String accountNumber;

    /**
     * @param accountNumber the account number that could not be found
     */
    public AccountNotFoundException(String accountNumber) {
        super("No account found with number '" + accountNumber + "'");
        this.accountNumber = accountNumber;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
