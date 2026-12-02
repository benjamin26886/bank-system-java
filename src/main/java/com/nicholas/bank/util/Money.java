package com.nicholas.bank.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Small helper class for working with money values.
 *
 * <p><b>Why BigDecimal and not double?</b> A {@code double} stores numbers in binary, so
 * values like 0.1 cannot be represented exactly ({@code 0.1 + 0.2 == 0.30000000000000004}).
 * That is unacceptable for money. {@link BigDecimal} stores exact decimal values, and lets
 * us choose how rounding happens.</p>
 *
 * <p>All amounts in this application are kept with a scale of 2 (two digits after the
 * decimal point, i.e. cents) and rounded with "banker's rounding" ({@link RoundingMode#HALF_EVEN}),
 * which is the standard choice for financial calculations.</p>
 *
 * <p>The class is {@code final} with a private constructor because it only contains
 * static utility methods – it should never be instantiated or extended.</p>
 */
public final class Money {

    /** Number of decimal places used for every amount (cents). */
    public static final int SCALE = 2;

    /** Rounding rule used whenever an amount has to be rounded. */
    public static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

    /** Zero with the correct scale, handy as a starting value for sums. */
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE, ROUNDING);

    private Money() {
        // Utility class – no instances allowed.
    }

    /**
     * Creates a money value from text, e.g. {@code Money.of("19.99")}.
     * Using a String (not a double) avoids binary rounding errors.
     *
     * @param amount the amount as text
     * @return the amount rounded to two decimal places
     * @throws NumberFormatException if the text is not a valid number
     */
    public static BigDecimal of(String amount) {
        return normalize(new BigDecimal(amount.trim()));
    }

    /**
     * Rounds an amount to exactly two decimal places.
     *
     * @param amount any amount (must not be {@code null})
     * @return the same amount with scale 2
     * @throws IllegalArgumentException if {@code amount} is {@code null}
     */
    public static BigDecimal normalize(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount must not be empty");
        }
        return amount.setScale(SCALE, ROUNDING);
    }

    /**
     * Validates that an amount is strictly greater than zero and normalizes it.
     * Used by deposit, withdraw and transfer, where zero or negative amounts make no sense.
     *
     * @param amount the amount to check
     * @return the normalized (2 decimal places) amount
     * @throws IllegalArgumentException if the amount is {@code null}, zero or negative
     */
    public static BigDecimal requirePositive(BigDecimal amount) {
        BigDecimal value = normalize(amount);
        if (value.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        return value;
    }

    /**
     * Formats an amount for display, e.g. {@code 1234.5 -> "$1,234.50"} and
     * {@code -20 -> "-$20.00"}.
     *
     * @param amount the amount to format
     * @return a human-friendly currency string
     */
    public static String format(BigDecimal amount) {
        BigDecimal value = normalize(amount);
        String digits = String.format(Locale.US, "%,.2f", value.abs());
        return (value.signum() < 0 ? "-$" : "$") + digits;
    }
}
