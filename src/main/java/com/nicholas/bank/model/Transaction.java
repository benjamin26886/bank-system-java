package com.nicholas.bank.model;

import com.nicholas.bank.util.Money;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * A single entry in an account's transaction history.
 *
 * <p><b>Java feature – Records (Java 16+):</b> a {@code record} is a compact way to declare
 * an immutable data class. The compiler automatically generates the private final fields,
 * the constructor, getter-style accessors ({@code type()}, {@code amount()}, ...),
 * {@code equals()}, {@code hashCode()} and {@code toString()}.</p>
 *
 * <p><b>Why immutable?</b> A transaction is a historical fact – once it happened it should
 * never change. Making it immutable guarantees nobody can accidentally rewrite history.</p>
 *
 * @param type         what kind of transaction this was
 * @param amount       the (always positive) amount moved
 * @param balanceAfter the account balance right after this transaction
 * @param timestamp    when the transaction happened
 * @param description  a short human-readable description
 */
public record Transaction(TransactionType type,
                          BigDecimal amount,
                          BigDecimal balanceAfter,
                          LocalDateTime timestamp,
                          String description) {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Compact constructor: runs before the fields are assigned, which makes it the
     * perfect place for validation so an invalid Transaction can never exist.
     */
    public Transaction {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        amount = Money.requirePositive(amount);
        balanceAfter = Money.normalize(balanceAfter);
        description = (description == null) ? "" : description;
    }

    /**
     * Returns a one-line, nicely aligned summary, e.g.
     * {@code 2026-11-16 14:05:12  Deposit       +$250.00  balance $1,250.00  Cash deposit}.
     */
    @Override
    public String toString() {
        String signedAmount = (type.isCredit() ? "+" : "-") + Money.format(amount);
        return String.format("%s  %-13s %12s  balance %12s  %s",
                timestamp.format(DISPLAY_FORMAT),
                type.getLabel(),
                signedAmount,
                Money.format(balanceAfter),
                description);
    }
}
