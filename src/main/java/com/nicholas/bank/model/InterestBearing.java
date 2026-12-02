package com.nicholas.bank.model;

import java.math.BigDecimal;

/**
 * Something that earns interest.
 *
 * <p><b>OOP concept – Interfaces:</b> an interface is a contract. It says <i>what</i> a class
 * can do, without saying <i>how</i>. Any class that {@code implements InterestBearing}
 * promises to provide these methods.</p>
 *
 * <p><b>Why an interface instead of putting this in {@link Account}?</b> Not every account
 * earns interest (a checking account doesn't). With an interface, the {@code Bank} can ask
 * "give me everything that earns interest" without knowing the concrete classes – if we
 * later add a {@code CertificateOfDepositAccount}, it just implements this interface and
 * the bank's interest logic keeps working unchanged.</p>
 */
public interface InterestBearing {

    /**
     * @return the yearly interest rate as a fraction, e.g. {@code 0.03} for 3%
     */
    BigDecimal getAnnualInterestRate();

    /**
     * Calculates one month of interest (annual rate / 12) on the current balance and adds it
     * to the account.
     *
     * @return the amount of interest that was added (may be zero)
     */
    BigDecimal applyMonthlyInterest();
}
