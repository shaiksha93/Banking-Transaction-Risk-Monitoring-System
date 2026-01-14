package com.banking.dao;

import com.banking.entity.Transaction;
import com.banking.exception.DatabaseException;
import com.banking.util.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Transaction operations
 */
public class TransactionDAO {
    private static final String INSERT_TRANSACTION = 
        "INSERT INTO transactions (from_account, to_account, amount, transaction_type, " +
        "status, risk_flag, failure_reason) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_TRANSACTION_STATUS = 
        "UPDATE transactions SET status = ?, failure_reason = ? WHERE transaction_id = ?";

    private static final String SELECT_BY_ID = 
        "SELECT transaction_id, from_account, to_account, amount, transaction_type, " +
        "status, risk_flag, failure_reason, transaction_timestamp " +
        "FROM transactions WHERE transaction_id = ?";

    private static final String SELECT_BY_ACCOUNT = 
        "SELECT transaction_id, from_account, to_account, amount, transaction_type, " +
        "status, risk_flag, failure_reason, transaction_timestamp " +
        "FROM transactions WHERE from_account = ? OR to_account = ? " +
        "ORDER BY transaction_timestamp DESC LIMIT 10";

    /**
     * Create a new transaction record
     * @param transaction Transaction object
     * @param connection Database connection (for transaction management)
     * @return Generated transaction ID
     * @throws DatabaseException if database error occurs
     */
    public int createTransaction(Transaction transaction, Connection connection) throws DatabaseException {
        try {
            PreparedStatement ps = connection.prepareStatement(INSERT_TRANSACTION, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, transaction.getFromAccount());
            ps.setString(2, transaction.getToAccount());
            ps.setBigDecimal(3, transaction.getAmount());
            ps.setString(4, transaction.getTransactionType().name());
            ps.setString(5, transaction.getStatus().name());
            ps.setString(6, transaction.getRiskFlag().name());
            ps.setString(7, transaction.getFailureReason());
            
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new DatabaseException("Failed to create transaction");
            }
            
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new DatabaseException("Failed to retrieve transaction ID");
        } catch (SQLException e) {
            throw new DatabaseException("Error creating transaction: " + e.getMessage(), e);
        }
    }

    /**
     * Update transaction status
     * @param transactionId Transaction ID
     * @param status New status
     * @param failureReason Failure reason (if failed)
     * @param connection Database connection
     * @throws DatabaseException if database error occurs
     */
    public void updateTransactionStatus(int transactionId, Transaction.TransactionStatus status, 
                                       String failureReason, Connection connection) throws DatabaseException {
        try {
            PreparedStatement ps = connection.prepareStatement(UPDATE_TRANSACTION_STATUS);
            ps.setString(1, status.name());
            ps.setString(2, failureReason);
            ps.setInt(3, transactionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating transaction status: " + e.getMessage(), e);
        }
    }

    /**
     * Get transaction by ID
     * @param transactionId Transaction ID
     * @return Transaction object or null if not found
     * @throws DatabaseException if database error occurs
     */
    public Transaction getTransactionById(int transactionId) throws DatabaseException {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID);
            ps.setInt(1, transactionId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Transaction transaction = mapResultSetToTransaction(rs);
                DBConnection.commit(connection);
                return transaction;
            }
            DBConnection.commit(connection);
            return null;
        } catch (SQLException e) {
            DBConnection.rollback(connection);
            throw new DatabaseException("Error retrieving transaction: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }

    /**
     * Get recent transactions for an account
     * @param accountNumber Account number
     * @return List of transactions
     * @throws DatabaseException if database error occurs
     */
    public List<Transaction> getRecentTransactions(String accountNumber) throws DatabaseException {
        Connection connection = null;
        List<Transaction> transactions = new ArrayList<>();
        try {
            connection = DBConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(SELECT_BY_ACCOUNT);
            ps.setString(1, accountNumber);
            ps.setString(2, accountNumber);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                transactions.add(mapResultSetToTransaction(rs));
            }
            DBConnection.commit(connection);
            return transactions;
        } catch (SQLException e) {
            DBConnection.rollback(connection);
            throw new DatabaseException("Error retrieving transactions: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }

    /**
     * Map ResultSet to Transaction object
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(rs.getInt("transaction_id"));
        transaction.setFromAccount(rs.getString("from_account"));
        transaction.setToAccount(rs.getString("to_account"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setTransactionType(Transaction.TransactionType.valueOf(rs.getString("transaction_type")));
        transaction.setStatus(Transaction.TransactionStatus.valueOf(rs.getString("status")));
        transaction.setRiskFlag(Transaction.RiskFlag.valueOf(rs.getString("risk_flag")));
        transaction.setFailureReason(rs.getString("failure_reason"));
        
        Timestamp timestamp = rs.getTimestamp("transaction_timestamp");
        if (timestamp != null) {
            transaction.setTransactionTimestamp(timestamp.toLocalDateTime());
        }
        
        return transaction;
    }
}
