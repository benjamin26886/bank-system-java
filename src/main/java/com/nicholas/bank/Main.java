package com.nicholas.bank;

import com.nicholas.bank.exception.BankException;
import com.nicholas.bank.model.Account;
import com.nicholas.bank.model.CheckingAccount;
import com.nicholas.bank.model.Customer;
import com.nicholas.bank.model.SavingsAccount;
import com.nicholas.bank.model.Transaction;
import com.nicholas.bank.service.Bank;
import com.nicholas.bank.util.Money;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive command-line interface (CLI) for the Bank Account Management System.
 *
 * <p>Run this class to explore creating customers, opening savings and checking accounts,
 * depositing, withdrawing, transferring money, applying monthly interest, and viewing
 * transaction histories and bank-wide summary reports.</p>
 */
public class Main {

    private final Bank bank = new Bank("Horizon Community Bank");
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().run();
    }

    public void run() {
        printBanner();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = prompt("Select an option (0-10): ");
            System.out.println();

            try {
                switch (choice) {
                    case "1" -> registerCustomerFlow();
                    case "2" -> openSavingsAccountFlow();
                    case "3" -> openCheckingAccountFlow();
                    case "4" -> depositFlow();
                    case "5" -> withdrawFlow();
                    case "6" -> transferFlow();
                    case "7" -> viewAccountStatementFlow();
                    case "8" -> applyMonthlyInterestFlow();
                    case "9" -> viewBankSummaryFlow();
                    case "10" -> loadSampleDataFlow();
                    case "0" -> {
                        System.out.println("Thank you for banking with " + bank.getBankName() + ". Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Unknown option '" + choice + "'. Please choose 0-10.");
                }
            } catch (BankException | IllegalArgumentException e) {
                System.out.println("[!] Error: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void printBanner() {
        System.out.println("============================================================");
        System.out.println("       Welcome to " + bank.getBankName());
        System.out.println("       Java OOP Bank Account Management System");
        System.out.println("============================================================");
        System.out.println("Tip: Choose option 10 first to load realistic sample data!\n");
    }

    private void printMenu() {
        System.out.println("------------------------------------------------------------");
        System.out.println("  1. Register new customer");
        System.out.println("  2. Open Savings Account (earns interest)");
        System.out.println("  3. Open Checking Account (with overdraft protection)");
        System.out.println("  4. Deposit money");
        System.out.println("  5. Withdraw money");
        System.out.println("  6. Transfer between accounts");
        System.out.println("  7. View account details & transaction statement");
        System.out.println("  8. Apply monthly interest to all savings accounts");
        System.out.println("  9. View all customers, accounts & bank summary report");
        System.out.println(" 10. Load demo data (3 customers, 4 accounts, sample activity)");
        System.out.println("  0. Exit");
        System.out.println("------------------------------------------------------------");
    }

    private void registerCustomerFlow() {
        String name = prompt("Customer full name: ");
        String email = prompt("Customer email: ");
        Customer customer = bank.registerCustomer(name, email);
        System.out.println("Registered customer: " + customer);
    }

    private void openSavingsAccountFlow() throws BankException {
        String customerId = prompt("Owner customer ID (e.g. CUST-101): ");
        BigDecimal initialDeposit = promptAmount("Initial deposit ($): ");
        BigDecimal aprPercent = promptAmount("Annual interest rate in % (e.g. 4.5): ");
        BigDecimal annualRate = aprPercent.divide(BigDecimal.valueOf(100), 6, Money.ROUNDING);

        SavingsAccount account = bank.openSavingsAccount(customerId, initialDeposit, annualRate);
        System.out.println("Opened Savings Account: " + account);
    }

    private void openCheckingAccountFlow() throws BankException {
        String customerId = prompt("Owner customer ID (e.g. CUST-101): ");
        BigDecimal initialDeposit = promptAmount("Initial deposit ($): ");
        BigDecimal overdraft = promptAmount("Overdraft limit ($): ");

        CheckingAccount account = bank.openCheckingAccount(customerId, initialDeposit, overdraft);
        System.out.println("Opened Checking Account: " + account);
    }

    private void depositFlow() throws BankException {
        String accountNumber = prompt("Account number (e.g. ACC-1001): ");
        BigDecimal amount = promptAmount("Deposit amount ($): ");
        String note = prompt("Description (press Enter for 'Cash deposit'): ");
        bank.deposit(accountNumber, amount, note);
        Account updated = bank.getAccount(accountNumber);
        System.out.println("Deposit complete. New balance: " + Money.format(updated.getBalance()));
    }

    private void withdrawFlow() throws BankException {
        String accountNumber = prompt("Account number (e.g. ACC-1001): ");
        BigDecimal amount = promptAmount("Withdrawal amount ($): ");
        String note = prompt("Description (press Enter for 'Cash withdrawal'): ");
        bank.withdraw(accountNumber, amount, note);
        Account updated = bank.getAccount(accountNumber);
        System.out.println("Withdrawal complete. New balance: " + Money.format(updated.getBalance()));
    }

    private void transferFlow() throws BankException {
        String fromNumber = prompt("From account number: ");
        String toNumber = prompt("To account number: ");
        BigDecimal amount = promptAmount("Transfer amount ($): ");
        bank.transfer(fromNumber, toNumber, amount);
        System.out.println("Transferred " + Money.format(amount) + " from " + fromNumber + " to " + toNumber + ".");
        System.out.println("  " + fromNumber + " balance: " + Money.format(bank.getAccount(fromNumber).getBalance()));
        System.out.println("  " + toNumber + " balance: " + Money.format(bank.getAccount(toNumber).getBalance()));
    }

    private void viewAccountStatementFlow() throws BankException {
        String accountNumber = prompt("Account number (e.g. ACC-1001): ");
        Account account = bank.getAccount(accountNumber);
        Customer owner = bank.getCustomer(account.getCustomerId());

        System.out.println("=== Account Statement ===");
        System.out.println("Account  : " + account);
        System.out.println("Owner    : " + owner.getName() + " (" + owner.getEmail() + ")");
        System.out.println("Available: " + Money.format(account.getMaxWithdrawable()));
        System.out.println("--- Transactions (" + account.getTransactions().size() + ") ---");
        if (account.getTransactions().isEmpty()) {
            System.out.println("  (no transactions recorded yet)");
        } else {
            for (Transaction tx : account.getTransactions()) {
                System.out.println("  " + tx);
            }
        }
    }

    private void applyMonthlyInterestFlow() {
        BigDecimal totalInterest = bank.applyMonthlyInterestToAll();
        System.out.println("Monthly interest applied across all interest-bearing accounts.");
        System.out.println("Total interest credited: " + Money.format(totalInterest));
    }

    private void viewBankSummaryFlow() {
        System.out.println("=== " + bank.getBankName() + " – Summary Report ===");
        System.out.println("\nCustomers (" + bank.getAllCustomers().size() + "):");
        if (bank.getAllCustomers().isEmpty()) {
            System.out.println("  (none)");
        } else {
            bank.getAllCustomers().forEach(c -> System.out.println("  " + c));
        }

        System.out.println("\nAccounts (" + bank.getAllAccounts().size() + "):");
        if (bank.getAllAccounts().isEmpty()) {
            System.out.println("  (none)");
        } else {
            bank.getAllAccounts().forEach(a -> System.out.println("  " + a));
        }

        System.out.println("\nTotal Positive Deposits: " + Money.format(bank.getTotalDeposits()));
        List<Account> topAccounts = bank.getTopAccounts(3);
        if (!topAccounts.isEmpty()) {
            System.out.println("Top Accounts by Balance:");
            for (int i = 0; i < topAccounts.size(); i++) {
                System.out.println("  #" + (i + 1) + "  " + topAccounts.get(i));
            }
        }
    }

    private void loadSampleDataFlow() throws BankException {
        Customer alice = bank.registerCustomer("Alice Johnson", "alice@example.com");
        Customer bob = bank.registerCustomer("Bob Martinez", "bob@example.com");
        Customer clara = bank.registerCustomer("Clara Chen", "clara@example.com");

        SavingsAccount aliceSavings = bank.openSavingsAccount(
                alice.getCustomerId(), Money.of("2500.00"), new BigDecimal("0.045"));
        CheckingAccount aliceChecking = bank.openCheckingAccount(
                alice.getCustomerId(), Money.of("800.00"), Money.of("300.00"));
        CheckingAccount bobChecking = bank.openCheckingAccount(
                bob.getCustomerId(), Money.of("450.00"), Money.of("200.00"));
        SavingsAccount claraSavings = bank.openSavingsAccount(
                clara.getCustomerId(), Money.of("5000.00"), new BigDecimal("0.050"));

        bank.deposit(aliceChecking.getAccountNumber(), Money.of("1200.00"), "Paycheck deposit");
        bank.withdraw(bobChecking.getAccountNumber(), Money.of("125.50"), "Grocery store");
        bank.transfer(aliceChecking.getAccountNumber(), bobChecking.getAccountNumber(), Money.of("200.00"));
        BigDecimal interestCredited = bank.applyMonthlyInterestToAll();

        System.out.println("Sample data loaded!");
        System.out.println("  Created customers: " + alice.getCustomerId() + ", "
                + bob.getCustomerId() + ", " + clara.getCustomerId());
        System.out.println("  Created accounts : " + aliceSavings.getAccountNumber() + ", "
                + aliceChecking.getAccountNumber() + ", "
                + bobChecking.getAccountNumber() + ", "
                + claraSavings.getAccountNumber());
        System.out.println("  Sample interest credited: " + Money.format(interestCredited));
    }

    private String prompt(String label) {
        System.out.print(label);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
    }

    private BigDecimal promptAmount(String label) {
        String raw = prompt(label);
        try {
            return Money.of(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + raw + "' is not a valid dollar amount");
        }
    }
}
