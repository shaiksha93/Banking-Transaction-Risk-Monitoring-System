package com.banking.service;

import com.banking.dao.AccountDAO;
import com.banking.dao.TransactionDAO;
import com.banking.entity.Account;
import com.banking.entity.Transaction;
import com.banking.exception.AccountBlockedException;
import com.banking.exception.DatabaseException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.TransferLimitExceededException;
import com.banking.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;

/**
 * Banking Service
 * Handles core banking operations including fund transfers
 */
public class BankingService {
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private RiskService riskService;

    public BankingService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.riskService = new RiskService();
    }

    /**
     * Transfer funds between two accounts
     * Uses JDBC transaction management with ACID properties
     * @param fromAccountNumber Source account number
     * @param toAccountNumber Destination account number
     * @param amount Transfer amount
     * @return Created Transaction object
     * @throws InsufficientBalanceException if insufficient balance
     * @throws AccountBlockedException if account is blocked
     * @throws TransferLimitExceededException if daily limit exceeded
     * @throws DatabaseException if database error occurs
     */
    public Transaction transferFunds(String fromAccountNumber, String toAccountNumber, BigDecimal amount)
            throws InsufficientBalanceException, AccountBlockedException, 
                   TransferLimitExceededException, DatabaseException {
        
        Connection connection = null;
        Transaction transaction = null;
        
        try {
            connection = DBConnection.getConnection();
            
            // Reset daily transfer limits if needed
            accountDAO.resetDailyTransferLimits();
            
            // Get source account
            Account fromAccount = accountDAO.getAccountByAccountNumber(fromAccountNumber);
            if (fromAccount == null) {
                throw new DatabaseException("Source account not found");
            }

            // Get destination account
            Account toAccount = accountDAO.getAccountByAccountNumber(toAccountNumber);
            if (toAccount == null) {
                throw new DatabaseException("Destination account not found");
            }

            // Validate source account status
            if (fromAccount.getAccountStatus() == Account.AccountStatus.BLOCKED) {
                throw new AccountBlockedException("Source account is blocked");
            }

            // Validate destination account status
            if (toAccount.getAccountStatus() == Account.AccountStatus.BLOCKED) {
                throw new AccountBlockedException("Destination account is blocked");
            }

            // Check sufficient balance
            if (fromAccount.getBalance().compareTo(amount) < 0) {
                throw new InsufficientBalanceException(
                    "Insufficient balance. Available: " + fromAccount.getBalance() + 
                    ", Required: " + amount
                );
            }

            // Check daily transfer limit
            BigDecimal remainingLimit = fromAccount.getDailyTransferLimit()
                .subtract(fromAccount.getDailyTransferUsed());
            if (amount.compareTo(remainingLimit) > 0) {
                throw new TransferLimitExceededException(
                    "Daily transfer limit exceeded. Remaining limit: " + remainingLimit + 
                    ", Requested: " + amount
                );
            }

            // Check risk using PL/SQL stored procedure
            Transaction.RiskFlag riskFlag = riskService.checkTransactionRisk(fromAccountNumber, amount);

            // Create transaction record with PENDING status
            transaction = new Transaction();
            transaction.setFromAccount(fromAccountNumber);
            transaction.setToAccount(toAccountNumber);
            transaction.setAmount(amount);
            transaction.setTransactionType(Transaction.TransactionType.TRANSFER);
            transaction.setStatus(Transaction.TransactionStatus.PENDING);
            transaction.setRiskFlag(riskFlag);
            transaction.setFailureReason(null);

            int transactionId = transactionDAO.createTransaction(transaction, connection);
            transaction.setTransactionId(transactionId);

            // Update transaction status to SUCCESS
            // The trigger will automatically update account balances
            transactionDAO.updateTransactionStatus(
                transactionId, 
                Transaction.TransactionStatus.SUCCESS, 
                null, 
                connection
            );

            // Commit transaction
            DBConnection.commit(connection);
            
            // Update transaction object status
            transaction.setStatus(Transaction.TransactionStatus.SUCCESS);
            
            return transaction;

        } catch (InsufficientBalanceException | AccountBlockedException | TransferLimitExceededException e) {
            // Rollback on business logic failure
            DBConnection.rollback(connection);
            
            // Log failed transaction if it was created
            if (transaction != null && transaction.getTransactionId() > 0) {
                try {
                    Connection logConnection = DBConnection.getConnection();
                    transactionDAO.updateTransactionStatus(
                        transaction.getTransactionId(),
                        Transaction.TransactionStatus.FAILED,
                        e.getMessage(),
                        logConnection
                    );
                    DBConnection.commit(logConnection);
                    DBConnection.closeConnection(logConnection);
                } catch (DatabaseException ex) {
                    System.err.println("Error logging failed transaction: " + ex.getMessage());
                }
            }
            
            throw e;
        } catch (DatabaseException e) {
            // Rollback on database error
            DBConnection.rollback(connection);
            
            // Log failed transaction if it was created
            if (transaction != null && transaction.getTransactionId() > 0) {
                try {
                    Connection logConnection = DBConnection.getConnection();
                    transactionDAO.updateTransactionStatus(
                        transaction.getTransactionId(),
                        Transaction.TransactionStatus.FAILED,
                        e.getMessage(),
                        logConnection
                    );
                    DBConnection.commit(logConnection);
                    DBConnection.closeConnection(logConnection);
                } catch (DatabaseException ex) {
                    System.err.println("Error logging failed transaction: " + ex.getMessage());
                }
            }
            
            throw e;
        } catch (Exception e) {
            // Rollback on any other error
            DBConnection.rollback(connection);
            throw new DatabaseException("Unexpected error during transfer: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }

    /**
     * Get account balance
     * @param accountNumber Account number
     * @return Account balance
     * @throws DatabaseException if database error occurs
     */
    public BigDecimal getBalance(String accountNumber) throws DatabaseException {
        Account account = accountDAO.getAccountByAccountNumber(accountNumber);
        if (account == null) {
            throw new DatabaseException("Account not found");
        }
        return account.getBalance();
    }

    /**
     * Get account details
     * @param accountNumber Account number
     * @return Account object
     * @throws DatabaseException if database error occurs
     */
    public Account getAccountDetails(String accountNumber) throws DatabaseException {
        return accountDAO.getAccountByAccountNumber(accountNumber);
    }

    /**
     * Get recent transactions for an account
     * @param accountNumber Account number
     * @return List of recent transactions
     * @throws DatabaseException if database error occurs
     */
    public java.util.List<Transaction> getRecentTransactions(String accountNumber) throws DatabaseException {
        return transactionDAO.getRecentTransactions(accountNumber);
    }
}
