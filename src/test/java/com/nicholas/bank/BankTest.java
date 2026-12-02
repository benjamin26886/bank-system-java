package com.nicholas.bank;

import com.nicholas.bank.exception.AccountNotFoundException;
import com.nicholas.bank.exception.BankException;
import com.nicholas.bank.exception.CustomerNotFoundException;
import com.nicholas.bank.model.Account;
import com.nicholas.bank.model.CheckingAccount;
import com.nicholas.bank.model.Customer;
import com.nicholas.bank.model.SavingsAccount;
import com.nicholas.bank.service.Bank;
import com.nicholas.bank.util.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration-style unit tests for {@link Bank}.
 */
class BankTest {

    private Bank bank;
    private Customer alice;
    private Customer bob;

    @BeforeEach
    void setUp() {
        bank = new Bank("Test Bank");
        alice = bank.registerCustomer("Alice Johnson", "alice@example.com");
        bob = bank.registerCustomer("Bob Martinez", "bob@example.com");
    }

    @Test
    void openAccountsAndTransferBetweenCustomers() throws BankException {
        SavingsAccount aliceSavings = bank.openSavingsAccount(
                alice.getCustomerId(), Money.of("1000.00"), new BigDecimal("0.06"));
        CheckingAccount bobChecking = bank.openCheckingAccount(
                bob.getCustomerId(), Money.of("200.00"), Money.of("100.00"));

        bank.transfer(aliceSavings.getAccountNumber(), bobChecking.getAccountNumber(), Money.of("250.00"));

        assertEquals(Money.of("750.00"), aliceSavings.getBalance());
        assertEquals(Money.of("450.00"), bobChecking.getBalance());
    }

    @Test
    void applyMonthlyInterestCreditsOnlyInterestBearingAccounts() throws BankException {
        SavingsAccount s1 = bank.openSavingsAccount(
                alice.getCustomerId(), Money.of("1200.00"), new BigDecimal("0.06")); // +$6.00
        CheckingAccount c1 = bank.openCheckingAccount(
                bob.getCustomerId(), Money.of("5000.00"), Money.of("500.00"));       // +$0.00

        BigDecimal totalInterest = bank.applyMonthlyInterestToAll();

        assertEquals(Money.of("6.00"), totalInterest);
        assertEquals(Money.of("1206.00"), s1.getBalance());
        assertEquals(Money.of("5000.00"), c1.getBalance());
    }

    @Test
    void streamsReportsComputeTotalDepositsAndTopAccounts() throws BankException {
        bank.openSavingsAccount(alice.getCustomerId(), Money.of("1500.00"), new BigDecimal("0.04"));
        CheckingAccount overdrawn = bank.openCheckingAccount(
                alice.getCustomerId(), Money.of("100.00"), Money.of("300.00"));
        bank.withdraw(overdrawn.getAccountNumber(), Money.of("250.00"), "Car repair"); // -$150.00
        SavingsAccount highest = bank.openSavingsAccount(
                bob.getCustomerId(), Money.of("4000.00"), new BigDecimal("0.05"));

        // Only positive balances count toward total deposits: $1,500 + $4,000 = $5,500
        assertEquals(Money.of("5500.00"), bank.getTotalDeposits());

        List<Account> topTwo = bank.getTopAccounts(2);
        assertEquals(2, topTwo.size());
        assertEquals(highest.getAccountNumber(), topTwo.get(0).getAccountNumber());
    }

    @Test
    void unknownIdsThrowSpecificCheckedExceptions() {
        assertThrows(CustomerNotFoundException.class, () -> bank.getCustomer("CUST-999"));
        assertThrows(AccountNotFoundException.class, () -> bank.getAccount("ACC-9999"));
    }
}
