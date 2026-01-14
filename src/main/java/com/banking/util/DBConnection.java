package com.banking.util;

import com.banking.exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection Utility Class
 * Manages database connections using JDBC
 */
public class DBConnection {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/banking_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    /**
     * Get a database connection
     * @return Connection object
     * @throws DatabaseException if connection fails
     */
    public static Connection getConnection() throws DatabaseException {
        try {
            Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            connection.setAutoCommit(false); // Enable transaction management
            return connection;
        } catch (SQLException e) {
            String errorMessage = buildDetailedErrorMessage(e);
            throw new DatabaseException(errorMessage, e);
        }
    }

    /**
     * Build detailed error message for connection failures
     * @param e SQLException
     * @return Detailed error message
     */
    private static String buildDetailedErrorMessage(SQLException e) {
        StringBuilder errorMsg = new StringBuilder("Failed to establish database connection.\n");
        errorMsg.append("Connection Details:\n");
        errorMsg.append("  URL: ").append(DB_URL).append("\n");
        errorMsg.append("  User: ").append(DB_USER).append("\n");
        
        int errorCode = e.getErrorCode();
        String sqlState = e.getSQLState();
        String message = e.getMessage();
        
        errorMsg.append("\nError Details:\n");
        errorMsg.append("  Error Code: ").append(errorCode).append("\n");
        errorMsg.append("  SQL State: ").append(sqlState).append("\n");
        errorMsg.append("  Message: ").append(message).append("\n");
        
        // Provide specific troubleshooting based on error code
        errorMsg.append("\nTroubleshooting:\n");
        if (errorCode == 1045) {
            errorMsg.append("  ✗ Access denied - Check username and password in DBConnection.java\n");
            errorMsg.append("  ✗ Current password is set to: ").append(DB_PASSWORD).append("\n");
            errorMsg.append("  ✗ Update DB_PASSWORD in DBConnection.java with your MySQL root password\n");
        } else if (errorCode == 1049) {
            errorMsg.append("  ✗ Database 'banking_system' does not exist\n");
            errorMsg.append("  ✗ Run: CREATE DATABASE banking_system;\n");
            errorMsg.append("  ✗ Then run: mysql -u root -p banking_system < database/setup_all.sql\n");
        } else if (errorCode == 0 && message != null && message.contains("Communications link failure")) {
            errorMsg.append("  ✗ MySQL server is not running or not accessible\n");
            errorMsg.append("  ✗ Check if MySQL service is running\n");
            errorMsg.append("  ✗ Verify MySQL is listening on port 3306\n");
        } else if (errorCode == 2003) {
            errorMsg.append("  ✗ Cannot connect to MySQL server\n");
            errorMsg.append("  ✗ Check if MySQL server is running\n");
            errorMsg.append("  ✗ Verify host and port (default: localhost:3306)\n");
        }
        
        return errorMsg.toString();
    }

    /**
     * Close a database connection
     * @param connection Connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }

    /**
     * Commit transaction
     * @param connection Connection to commit
     * @throws DatabaseException if commit fails
     */
    public static void commit(Connection connection) throws DatabaseException {
        if (connection != null) {
            try {
                connection.commit();
            } catch (SQLException e) {
                throw new DatabaseException("Failed to commit transaction", e);
            }
        }
    }

    /**
     * Rollback transaction
     * @param connection Connection to rollback
     */
    public static void rollback(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException e) {
                System.err.println("Error rolling back transaction: " + e.getMessage());
            }
        }
    }
}
