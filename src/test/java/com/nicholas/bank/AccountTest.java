package com.nicholas.bank;

import com.nicholas.bank.exception.InsufficientFundsException;
import com.nicholas.bank.model.CheckingAccount;
import com.nicholas.bank.model.SavingsAccount;
import com.nicholas.bank.model.TransactionType;
import com.nicholas.bank.util.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link SavingsAccount} and {@link CheckingAccount}.
 */
class AccountTest {

    @Test
    void savingsDepositAndWithdrawUpdateBalanceAndHistory() throws InsufficientFundsException {
        SavingsAccount savings = new SavingsAccount(
                "ACC-1001", "CUST-101", Money.of("500.00"), new BigDecimal("0.04"));

        savings.deposit(Money.of("150.25"), "Birthday gift");
        savings.withdraw(Money.of("50.25"), "ATM withdrawal");

        assertEquals(Money.of("600.00"), savings.getBalance());
        assertEquals(3, savings.getTransactions().size());
        assertEquals(TransactionType.WITHDRAWAL, savings.getTransactions().get(2).type());
    }

    @Test
    void savingsRejectsWithdrawalAboveBalance() {
        SavingsAccount savings = new SavingsAccount(
                "ACC-1001", "CUST-101", Money.of("100.00"), new BigDecimal("0.04"));

        InsufficientFundsException ex = assertThrows(
                InsufficientFundsException.class,
                () -> savings.withdraw(Money.of("100.01"))
        );

        assertEquals("ACC-1001", ex.getAccountNumber());
        assertEquals(Money.of("100.00"), savings.getBalance());
    }

    @Test
    void savingsAppliesMonthlyInterestWithBankersRounding() {
        // $1,200.00 at 6% APR -> $6.00 for one month
        SavingsAccount savings = new SavingsAccount(
                "ACC-1001", "CUST-101", Money.of("1200.00"), new BigDecimal("0.06"));

        BigDecimal interest = savings.applyMonthlyInterest();

        assertEquals(Money.of("6.00"), interest);
        assertEquals(Money.of("1206.00"), savings.getBalance());
        assertEquals(TransactionType.INTEREST,
                savings.getTransactions().get(savings.getTransactions().size() - 1).type());
    }

    @Test
    void checkingAllowsOverdraftWithinLimitAndBlocksExcess() throws InsufficientFundsException {
        CheckingAccount checking = new CheckingAccount(
                "ACC-1002", "CUST-101", Money.of("100.00"), Money.of("250.00"));

        // Can withdraw $300.00 -> balance becomes -$200.00 (within -$250.00 limit)
        checking.withdraw(Money.of("300.00"), "Rent payment");
        assertEquals(Money.of("-200.00"), checking.getBalance());
        assertEquals(Money.of("50.00"), checking.getMaxWithdrawable());

        // Asking for $50.01 more exceeds the remaining $50.00 overdraft room
        assertThrows(InsufficientFundsException.class, () -> checking.withdraw(Money.of("50.01")));
    }

    @Test
    void transferUpdatesBothAccountsAndLogsTransactions() throws InsufficientFundsException {
        CheckingAccount source = new CheckingAccount(
                "ACC-1001", "CUST-101", Money.of("400.00"), Money.of("100.00"));
        SavingsAccount target = new SavingsAccount(
                "ACC-1002", "CUST-102", Money.of("200.00"), new BigDecimal("0.03"));

        source.transferTo(target, Money.of("125.00"));

        assertEquals(Money.of("275.00"), source.getBalance());
        assertEquals(Money.of("325.00"), target.getBalance());
        assertEquals(TransactionType.TRANSFER_OUT,
                source.getTransactions().get(source.getTransactions().size() - 1).type());
        assertEquals(TransactionType.TRANSFER_IN,
                target.getTransactions().get(target.getTransactions().size() - 1).type());
    }
}
