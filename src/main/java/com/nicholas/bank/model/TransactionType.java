package com.nicholas.bank.model;

/**
 * The different kinds of transactions an account can record.
 *
 * <p><b>OOP concept – Enums:</b> an enum is a type with a fixed set of named constants.
 * Using an enum instead of plain Strings (like {@code "deposit"}) means the compiler catches
 * typos, and each constant can carry its own data and behaviour – here a display label and
 * whether the transaction adds money to or removes money from the account.</p>
 */
public enum TransactionType {

    DEPOSIT("Deposit", true),
    WITHDRAWAL("Withdrawal", false),
    TRANSFER_IN("Transfer in", true),
    TRANSFER_OUT("Transfer out", false),
    INTEREST("Interest", true);

    private final String label;
    private final boolean credit;

    // Enum constructors are always private: constants can only be created above.
    TransactionType(String label, boolean credit) {
        this.label = label;
        this.credit = credit;
    }

    /**
     * @return a user-friendly name for this type, e.g. "Transfer in"
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return {@code true} if this type increases the balance (a credit),
     *         {@code false} if it decreases the balance (a debit)
     */
    public boolean isCredit() {
        return credit;
    }
}
