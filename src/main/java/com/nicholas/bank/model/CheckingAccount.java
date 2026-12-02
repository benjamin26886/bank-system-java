package com.nicholas.bank.model;

import com.nicholas.bank.util.Money;

import java.math.BigDecimal;

/**
 * A checking account designed for everyday spending with an optional overdraft limit.
 *
 * <p><b>OOP concept – Polymorphism in action:</b> {@code CheckingAccount} overrides
 * {@link #getMaxWithdrawable()} to include {@code overdraftLimit}. Because
 * {@link Account#withdraw} and {@link Account#transferTo} consult {@code getMaxWithdrawable()},
 * they automatically allow a checking account's balance to dip down to
 * {@code -overdraftLimit} without a single {@code if (this instanceof CheckingAccount)} check
 * in {@link Account}.</p>
 */
public class CheckingAccount extends Account {

    private final BigDecimal overdraftLimit;

    /**
     * @param accountNumber  unique account number
     * @param customerId     owner's customer ID
     * @param initialDeposit opening balance (&gt;= 0)
     * @param overdraftLimit how far below $0.00 the balance is allowed to go (&gt;= 0)
     */
    public CheckingAccount(String accountNumber,
                           String customerId,
                           BigDecimal initialDeposit,
                           BigDecimal overdraftLimit) {
        super(accountNumber, customerId, initialDeposit);
        BigDecimal normalizedLimit = Money.normalize(overdraftLimit);
        if (normalizedLimit.signum() < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative");
        }
        this.overdraftLimit = normalizedLimit;
    }

    @Override
    public String getAccountType() {
        return "Checking";
    }

    /**
     * A checking account can withdraw its current balance plus the remaining overdraft room.
     */
    @Override
    public BigDecimal getMaxWithdrawable() {
        BigDecimal available = balance.add(overdraftLimit);
        return available.max(Money.ZERO);
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Overdraft limit: %s", Money.format(overdraftLimit));
    }
}
