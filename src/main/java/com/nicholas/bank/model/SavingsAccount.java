package com.nicholas.bank.model;

import com.nicholas.bank.util.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A savings account that cannot go below $0.00 and earns monthly interest.
 *
 * <p><b>OOP concepts:</b>
 * <ul>
 *   <li><b>Inheritance ({@code extends Account}):</b> reuses all the balance, deposit,
 *       withdraw, transfer and transaction-history logic from {@link Account}.</li>
 *   <li><b>Interface implementation ({@code implements InterestBearing}):</b> advertises
 *       that this account earns interest and provides the calculation.</li>
 * </ul>
 */
public class SavingsAccount extends Account implements InterestBearing {

    private static final BigDecimal MONTHS_IN_YEAR = BigDecimal.valueOf(12);

    private final BigDecimal annualInterestRate;

    /**
     * @param accountNumber      unique account number
     * @param customerId         owner's customer ID
     * @param initialDeposit     opening balance (&gt;= 0)
     * @param annualInterestRate yearly rate as a decimal (e.g. {@code 0.045} for 4.5%)
     */
    public SavingsAccount(String accountNumber,
                          String customerId,
                          BigDecimal initialDeposit,
                          BigDecimal annualInterestRate) {
        super(accountNumber, customerId, initialDeposit);
        if (annualInterestRate == null || annualInterestRate.signum() < 0) {
            throw new IllegalArgumentException("Annual interest rate must not be negative");
        }
        this.annualInterestRate = annualInterestRate;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    /**
     * A savings account cannot be overdrawn, so you can withdraw at most the current balance.
     */
    @Override
    public BigDecimal getMaxWithdrawable() {
        return balance.max(Money.ZERO);
    }

    @Override
    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    /**
     * Credits one month of interest ({@code balance * (annualRate / 12)}) to the account.
     * If the rounded interest is $0.00 (for example when the balance is zero), nothing is
     * recorded so the transaction history stays clean.
     *
     * @return the interest credited (0.00 if none)
     */
    @Override
    public BigDecimal applyMonthlyInterest() {
        if (balance.signum() <= 0 || annualInterestRate.signum() <= 0) {
            return Money.ZERO;
        }

        BigDecimal monthlyInterest = balance
                .multiply(annualInterestRate)
                .divide(MONTHS_IN_YEAR, Money.SCALE, Money.ROUNDING);

        if (monthlyInterest.signum() > 0) {
            balance = balance.add(monthlyInterest);
            BigDecimal ratePercent = annualInterestRate
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_EVEN);
            recordTransaction(
                    TransactionType.INTEREST,
                    monthlyInterest,
                    "Monthly interest @ " + ratePercent + "% APR"
            );
        }
        return monthlyInterest;
    }

    @Override
    public String toString() {
        BigDecimal ratePercent = annualInterestRate
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_EVEN);
        return super.toString() + String.format(" | APR: %s%%", ratePercent);
    }
}
