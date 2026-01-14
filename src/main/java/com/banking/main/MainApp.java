package com.banking.main;

import com.banking.entity.Account;
import com.banking.entity.Transaction;
import com.banking.exception.AccountBlockedException;
import com.banking.exception.AuthenticationException;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.TransferLimitExceededException;
import com.banking.service.AuthService;
import com.banking.service.BankingService;
import com.banking.util.InputUtil;
import java.math.BigDecimal;
import java.util.List;

/**
 * Main Application Class
 * Console-based banking system interface
 */
public class MainApp {
    private AuthService authService;
    private BankingService bankingService;
    private Account currentAccount;

    public MainApp() {
        this.authService = new AuthService();
        this.bankingService = new BankingService();
    }

    public static void main(String[] args) {
        MainApp app = new MainApp();
        app.run();
    }

    /**
     * Main application loop
     */
    public void run() {
        System.out.println("==========================================");
        System.out.println("  Banking Transaction & Risk Monitoring");
        System.out.println("           System v1.0");
        System.out.println("==========================================");
        System.out.println();

        while (true) {
            if (currentAccount == null) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }

    /**
     * Show login menu
     */
    private void showLoginMenu() {
        System.out.println("\n--- LOGIN ---");
        String accountNumber = InputUtil.readString("Enter Account Number: ");
        String pin = InputUtil.readPin("Enter PIN: ");

        try {
            currentAccount = authService.login(accountNumber, pin);
            System.out.println("\n✓ Login successful!");
            System.out.println("Welcome, Account: " + currentAccount.getAccountNumber());
        } catch (AuthenticationException e) {
            System.out.println("\n✗ Authentication failed: " + e.getMessage());
        } catch (AccountBlockedException e) {
            System.out.println("\n✗ " + e.getMessage());
        } catch (DatabaseException e) {
            System.out.println("\n✗ Database error: " + e.getMessage());
        }
    }

    /**
     * Show main menu
     */
    private void showMainMenu() {
        System.out.println("\n==========================================");
        System.out.println("           MAIN MENU");
        System.out.println("==========================================");
        System.out.println("1. View Account Details");
        System.out.println("2. Check Balance");
        System.out.println("3. Transfer Funds");
        System.out.println("4. View Recent Transactions");
        System.out.println("5. Logout");
        System.out.println("==========================================");

        int choice = InputUtil.readInt("Enter your choice: ");

        switch (choice) {
            case 1:
                viewAccountDetails();
                break;
            case 2:
                checkBalance();
                break;
            case 3:
                transferFunds();
                break;
            case 4:
                viewRecentTransactions();
                break;
            case 5:
                logout();
                break;
            default:
                System.out.println("Invalid choice! Please try again.");
        }
    }

    /**
     * View account details
     */
    private void viewAccountDetails() {
        try {
            Account account = bankingService.getAccountDetails(currentAccount.getAccountNumber());
            System.out.println("\n--- ACCOUNT DETAILS ---");
            System.out.println("Account Number: " + account.getAccountNumber());
            System.out.println("Balance: ₹" + account.getBalance());
            System.out.println("Status: " + account.getAccountStatus());
            System.out.println("Daily Transfer Limit: ₹" + account.getDailyTransferLimit());
            System.out.println("Daily Transfer Used: ₹" + account.getDailyTransferUsed());
            BigDecimal remaining = account.getDailyTransferLimit().subtract(account.getDailyTransferUsed());
            System.out.println("Remaining Limit: ₹" + remaining);
        } catch (DatabaseException e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }

    /**
     * Check balance
     */
    private void checkBalance() {
        try {
            BigDecimal balance = bankingService.getBalance(currentAccount.getAccountNumber());
            System.out.println("\n--- BALANCE ---");
            System.out.println("Current Balance: ₹" + balance);
        } catch (DatabaseException e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }

    /**
     * Transfer funds
     */
    private void transferFunds() {
        System.out.println("\n--- TRANSFER FUNDS ---");
        String toAccount = InputUtil.readString("Enter Recipient Account Number: ");
        BigDecimal amount = InputUtil.readBigDecimal("Enter Amount: ₹");

        try {
            Transaction transaction = bankingService.transferFunds(
                currentAccount.getAccountNumber(),
                toAccount,
                amount
            );

            System.out.println("\n✓ Transfer successful!");
            System.out.println("Transaction ID: " + transaction.getTransactionId());
            System.out.println("From: " + transaction.getFromAccount());
            System.out.println("To: " + transaction.getToAccount());
            System.out.println("Amount: ₹" + transaction.getAmount());
            System.out.println("Risk Flag: " + transaction.getRiskFlag());
            System.out.println("Status: " + transaction.getStatus());

            // Refresh current account
            currentAccount = bankingService.getAccountDetails(currentAccount.getAccountNumber());
        } catch (InsufficientBalanceException e) {
            System.out.println("\n✗ Transfer failed: " + e.getMessage());
        } catch (AccountBlockedException e) {
            System.out.println("\n✗ Transfer failed: " + e.getMessage());
        } catch (TransferLimitExceededException e) {
            System.out.println("\n✗ Transfer failed: " + e.getMessage());
        } catch (DatabaseException e) {
            System.out.println("\n✗ Transfer failed: " + e.getMessage());
        }
    }

    /**
     * View recent transactions
     */
    private void viewRecentTransactions() {
        try {
            List<Transaction> transactions = bankingService.getRecentTransactions(
                currentAccount.getAccountNumber()
            );

            System.out.println("\n--- RECENT TRANSACTIONS ---");
            if (transactions.isEmpty()) {
                System.out.println("No transactions found.");
            } else {
                System.out.printf("%-12s %-12s %-12s %-12s %-12s %-12s %-20s%n",
                    "Txn ID", "From", "To", "Amount", "Status", "Risk", "Timestamp");
                System.out.println("----------------------------------------------------------------------------------------");
                for (Transaction txn : transactions) {
                    System.out.printf("%-12d %-12s %-12s ₹%-11s %-12s %-12s %-20s%n",
                        txn.getTransactionId(),
                        txn.getFromAccount(),
                        txn.getToAccount(),
                        txn.getAmount(),
                        txn.getStatus(),
                        txn.getRiskFlag(),
                        txn.getTransactionTimestamp()
                    );
                }
            }
        } catch (DatabaseException e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }

    /**
     * Logout
     */
    private void logout() {
        System.out.println("\n✓ Logged out successfully!");
        currentAccount = null;
    }
}
