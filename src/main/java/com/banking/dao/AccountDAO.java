package com.banking.dao;

import com.banking.entity.Account;
import com.banking.exception.DatabaseException;
import com.banking.util.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Access Object for Account operations
 */
public class AccountDAO {
    private static final String SELECT_BY_ACCOUNT_NUMBER = 
        "SELECT account_number, user_id, pin, balance, account_status, " +
        "daily_transfer_limit, daily_transfer_used, last_reset_date, " +
        "failed_login_attempts, last_login_attempt, created_at " +
        "FROM accounts WHERE account_number = ?";

    private static final String UPDATE_FAILED_LOGIN_ATTEMPTS = 
        "UPDATE accounts SET failed_login_attempts = ?, last_login_attempt = ? " +
        "WHERE account_number = ?";

    private static final String RESET_FAILED_LOGIN_ATTEMPTS = 
        "UPDATE accounts SET failed_login_attempts = 0, last_login_attempt = ? " +
        "WHERE account_number = ?";

    private static final String UPDATE_DAILY_TRANSFER_RESET = 
        "UPDATE accounts SET daily_transfer_used = 0, last_reset_date = ? " +
        "WHERE last_reset_date < ?";

    private static final String BLOCK_ACCOUNT = 
        "UPDATE accounts SET account_status = 'BLOCKED' WHERE account_number = ?";

    /**
     * Get account by account number
     * @param accountNumber Account number
     * @return Account object or null if not found
     * @throws DatabaseException if database error occurs
     */
    public Account getAccountByAccountNumber(String accountNumber) throws DatabaseException {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(SELECT_BY_ACCOUNT_NUMBER);
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Account account = mapResultSetToAccount(rs);
                DBConnection.commit(connection);
                return account;
            }
            DBConnection.commit(connection);
            return null;
        } catch (SQLException e) {
            DBConnection.rollback(connection);
            throw new DatabaseException("Error retrieving account: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }

    /**
     * Update failed login attempts
     * @param accountNumber Account number
     * @param attempts Number of failed attempts
     * @throws DatabaseException if database error occurs
     */
    public void updateFailedLoginAttempts(String accountNumber, int attempts) throws DatabaseException {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(UPDATE_FAILED_LOGIN_ATTEMPTS);
            ps.setInt(1, attempts);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(3, accountNumber);
            ps.executeUpdate();
            DBConnection.commit(connection);
        } catch (SQLException e) {
            DBConnection.rollback(connection);
            throw new DatabaseException("Error updating failed login attempts: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }

    /**
     * Reset failed login attempts
     * @param accountNumber Account number
     * @throws DatabaseException if database error occurs
     */
    public void resetFailedLoginAttempts(String accountNumber) throws DatabaseException {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(RESET_FAILED_LOGIN_ATTEMPTS);
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setString(2, accountNumber);
            ps.executeUpdate();
            DBConnection.commit(connection);
        } catch (SQLException e) {
            DBConnection.rollback(connection);
            throw new DatabaseException("Error resetting failed login attempts: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }

    /**
     * Reset daily transfer limits for accounts where date has changed
     * @throws DatabaseException if database error occurs
     */
    public void resetDailyTransferLimits() throws DatabaseException {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(UPDATE_DAILY_TRANSFER_RESET);
            LocalDate today = LocalDate.now();
            ps.setDate(1, Date.valueOf(today));
            ps.setDate(2, Date.valueOf(today));
            ps.executeUpdate();
            DBConnection.commit(connection);
        } catch (SQLException e) {
            DBConnection.rollback(connection);
            throw new DatabaseException("Error resetting daily transfer limits: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }

    /**
     * Block an account
     * @param accountNumber Account number
     * @throws DatabaseException if database error occurs
     */
    public void blockAccount(String accountNumber) throws DatabaseException {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            PreparedStatement ps = connection.prepareStatement(BLOCK_ACCOUNT);
            ps.setString(1, accountNumber);
            ps.executeUpdate();
            DBConnection.commit(connection);
        } catch (SQLException e) {
            DBConnection.rollback(connection);
            throw new DatabaseException("Error blocking account: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }

    /**
     * Map ResultSet to Account object
     */
    private Account mapResultSetToAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountNumber(rs.getString("account_number"));
        account.setUserId(rs.getInt("user_id"));
        account.setPin(rs.getString("pin"));
        account.setBalance(rs.getBigDecimal("balance"));
        
        String statusStr = rs.getString("account_status");
        account.setAccountStatus(Account.AccountStatus.valueOf(statusStr));
        
        account.setDailyTransferLimit(rs.getBigDecimal("daily_transfer_limit"));
        account.setDailyTransferUsed(rs.getBigDecimal("daily_transfer_used"));
        
        Date lastResetDate = rs.getDate("last_reset_date");
        if (lastResetDate != null) {
            account.setLastResetDate(lastResetDate.toLocalDate());
        }
        
        account.setFailedLoginAttempts(rs.getInt("failed_login_attempts"));
        
        Timestamp lastLoginAttempt = rs.getTimestamp("last_login_attempt");
        if (lastLoginAttempt != null) {
            account.setLastLoginAttempt(lastLoginAttempt.toLocalDateTime());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            account.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return account;
    }
}
