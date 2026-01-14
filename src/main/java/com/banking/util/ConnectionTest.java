package com.banking.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * Connection Test Utility
 * Tests database connection and provides diagnostic information
 */
public class ConnectionTest {
    
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  Database Connection Test");
        System.out.println("==========================================\n");
        
        testConnection();
    }
    
    /**
     * Test database connection and display diagnostic information
     */
    public static void testConnection() {
        Connection connection = null;
        try {
            System.out.println("Attempting to connect to database...");
            System.out.println("URL: jdbc:mysql://localhost:3306/banking_system");
            System.out.println("User: root\n");
            
            connection = DBConnection.getConnection();
            
            if (connection != null && !connection.isClosed()) {
                System.out.println("✓ Connection successful!\n");
                
                // Get database metadata
                DatabaseMetaData metaData = connection.getMetaData();
                System.out.println("Database Information:");
                System.out.println("  Database Product: " + metaData.getDatabaseProductName());
                System.out.println("  Database Version: " + metaData.getDatabaseProductVersion());
                System.out.println("  Driver Name: " + metaData.getDriverName());
                System.out.println("  Driver Version: " + metaData.getDriverVersion());
                System.out.println("  URL: " + metaData.getURL());
                System.out.println("  Username: " + metaData.getUserName());
                
                // Test if database exists and has tables
                System.out.println("\nChecking database schema...");
                java.sql.ResultSet tables = metaData.getTables("banking_system", null, null, new String[]{"TABLE"});
                int tableCount = 0;
                System.out.println("  Tables found:");
                while (tables.next()) {
                    tableCount++;
                    System.out.println("    - " + tables.getString("TABLE_NAME"));
                }
                tables.close();
                
                if (tableCount == 0) {
                    System.out.println("\n⚠ Warning: No tables found in 'banking_system' database!");
                    System.out.println("  Run: mysql -u root -p banking_system < database/setup_all.sql");
                } else {
                    System.out.println("\n✓ Database schema is set up correctly (" + tableCount + " tables)");
                }
                
                System.out.println("\n✓ All checks passed! Database is ready to use.");
                
            } else {
                System.out.println("✗ Connection failed: Connection object is null or closed");
            }
            
        } catch (Exception e) {
            System.out.println("\n✗ Connection failed!");
            System.out.println("\n" + e.getMessage());
            
            if (e.getCause() != null) {
                System.out.println("\nRoot Cause:");
                e.getCause().printStackTrace();
            }
            
            System.out.println("\n==========================================");
            System.out.println("  Troubleshooting Steps");
            System.out.println("==========================================");
            System.out.println("1. Verify MySQL server is running:");
            System.out.println("   Windows: Check Services or run 'net start MySQL'");
            System.out.println("   Linux/Mac: Run 'sudo systemctl status mysql' or 'brew services list'");
            System.out.println();
            System.out.println("2. Verify database exists:");
            System.out.println("   mysql -u root -p");
            System.out.println("   SHOW DATABASES;");
            System.out.println("   (Should see 'banking_system' in the list)");
            System.out.println();
            System.out.println("3. If database doesn't exist, create it:");
            System.out.println("   CREATE DATABASE banking_system;");
            System.out.println("   Then run: mysql -u root -p banking_system < database/setup_all.sql");
            System.out.println();
            System.out.println("4. Update credentials in DBConnection.java:");
            System.out.println("   - DB_USER: Your MySQL username (default: root)");
            System.out.println("   - DB_PASSWORD: Your MySQL password");
            System.out.println();
            System.out.println("5. Verify MySQL connector JAR is in classpath:");
            System.out.println("   - Maven: Should download automatically");
            System.out.println("   - Manual: Place mysql-connector-j-8.0.33.jar in lib/ folder");
            System.out.println();
            System.out.println("6. Test MySQL connection manually:");
            System.out.println("   mysql -u root -p -h localhost -P 3306");
            
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                    System.out.println("\nConnection closed.");
                } catch (SQLException e) {
                    System.err.println("Error closing connection: " + e.getMessage());
                }
            }
        }
    }
}
