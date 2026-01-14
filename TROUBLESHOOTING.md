# Connection Troubleshooting Guide

## Common Connection Errors and Solutions

### Error 1: "Access denied for user 'root'@'localhost'"

**Symptoms:**
```
Error Code: 1045
SQL State: 28000
Message: Access denied for user 'root'@'localhost' (using password: YES)
```

**Solutions:**

1. **Update password in DBConnection.java:**
   ```java
   private static final String DB_PASSWORD = "your_actual_mysql_password";
   ```

2. **Reset MySQL root password (if forgotten):**
   ```bash
   # Stop MySQL service
   # Windows: net stop MySQL
   # Linux: sudo systemctl stop mysql
   
   # Start MySQL in safe mode
   mysqld --skip-grant-tables
   
   # In another terminal, connect and reset password
   mysql -u root
   USE mysql;
   UPDATE user SET authentication_string=PASSWORD('newpassword') WHERE User='root';
   FLUSH PRIVILEGES;
   EXIT;
   
   # Restart MySQL normally
   ```

3. **Test MySQL connection manually:**
   ```bash
   mysql -u root -p
   # Enter your password when prompted
   ```

---

### Error 2: "Unknown database 'banking_system'"

**Symptoms:**
```
Error Code: 1049
SQL State: 42000
Message: Unknown database 'banking_system'
```

**Solutions:**

1. **Create the database:**
   ```bash
   mysql -u root -p
   ```
   ```sql
   CREATE DATABASE banking_system;
   EXIT;
   ```

2. **Run setup script:**
   ```bash
   mysql -u root -p banking_system < database/setup_all.sql
   ```

3. **Verify database exists:**
   ```bash
   mysql -u root -p -e "SHOW DATABASES;"
   ```

---

### Error 3: "Communications link failure" or "Connection refused"

**Symptoms:**
```
Error Code: 0
Message: Communications link failure
or
Error Code: 2003
Message: Can't connect to MySQL server on 'localhost' (10061)
```

**Solutions:**

1. **Check if MySQL is running:**
   ```bash
   # Windows
   net start MySQL
   # Or check Services (services.msc)
   
   # Linux
   sudo systemctl status mysql
   sudo systemctl start mysql
   
   # Mac (Homebrew)
   brew services list
   brew services start mysql
   ```

2. **Verify MySQL port (default: 3306):**
   ```bash
   # Windows
   netstat -an | findstr 3306
   
   # Linux/Mac
   netstat -an | grep 3306
   # or
   lsof -i :3306
   ```

3. **Check MySQL configuration:**
   ```bash
   # Find MySQL config file
   # Windows: C:\ProgramData\MySQL\MySQL Server 8.0\my.ini
   # Linux: /etc/mysql/my.cnf or /etc/my.cnf
   # Mac: /usr/local/mysql/my.cnf
   
   # Verify bind-address is not blocking connections
   # Should be: bind-address = 127.0.0.1 or 0.0.0.0
   ```

---

### Error 4: "ClassNotFoundException: com.mysql.cj.jdbc.Driver"

**Symptoms:**
```
Exception in thread "main" java.lang.ClassNotFoundException: com.mysql.cj.jdbc.Driver
```

**Solutions:**

1. **Using Maven (Recommended):**
   ```bash
   mvn clean compile
   mvn exec:java
   ```
   Maven will automatically download the MySQL connector.

2. **Manual Setup:**
   - Download MySQL Connector/J from: https://dev.mysql.com/downloads/connector/j/
   - Extract and place `mysql-connector-j-8.0.33.jar` in `lib/` folder
   - Compile with classpath:
     ```bash
     javac -cp "lib/mysql-connector-j-8.0.33.jar" ...
     java -cp "target/classes:lib/mysql-connector-j-8.0.33.jar" ...
     ```

3. **Verify JAR is in classpath:**
   ```bash
   # Check if file exists
   ls lib/mysql-connector-j-*.jar
   # or on Windows
   dir lib\mysql-connector-j-*.jar
   ```

---

### Error 5: "Table doesn't exist" or "Procedure doesn't exist"

**Symptoms:**
```
Error: Table 'banking_system.accounts' doesn't exist
or
Error: Procedure 'banking_system.sp_risk_check' doesn't exist
```

**Solutions:**

1. **Run complete setup:**
   ```bash
   mysql -u root -p banking_system < database/setup_all.sql
   ```

2. **Or run scripts individually:**
   ```bash
   mysql -u root -p banking_system < database/schema.sql
   mysql -u root -p banking_system < database/procedures.sql
   mysql -u root -p banking_system < database/triggers.sql
   mysql -u root -p banking_system < database/sample_data.sql
   ```

3. **Verify tables exist:**
   ```bash
   mysql -u root -p banking_system
   ```
   ```sql
   SHOW TABLES;
   -- Should show: accounts, transactions, users
   
   SHOW PROCEDURES;
   -- Should show: sp_risk_check
   
   SHOW TRIGGERS;
   -- Should show: trg_update_balance_after_transaction, trg_prevent_negative_balance
   ```

---

## Quick Diagnostic Steps

### Step 1: Test MySQL Connection

```bash
mysql -u root -p
```

If this fails, MySQL is not running or credentials are wrong.

### Step 2: Verify Database Exists

```sql
SHOW DATABASES;
```

Look for `banking_system` in the list.

### Step 3: Check Database Schema

```sql
USE banking_system;
SHOW TABLES;
```

Should show: `accounts`, `transactions`, `users`

### Step 4: Run Connection Test Utility

```bash
# Compile ConnectionTest
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d target/classes src/main/java/com/banking/util/ConnectionTest.java

# Run ConnectionTest
java -cp "target/classes:lib/mysql-connector-j-8.0.33.jar" com.banking.util.ConnectionTest
```

This will provide detailed diagnostic information.

---

## Platform-Specific Issues

### Windows

1. **MySQL Service not starting:**
   ```cmd
   net start MySQL
   # Check Event Viewer for errors
   ```

2. **Port already in use:**
   ```cmd
   netstat -ano | findstr :3306
   # Kill process if needed
   taskkill /PID <process_id> /F
   ```

3. **Path issues with backslashes:**
   - Use double backslashes: `lib\\mysql-connector-j-8.0.33.jar`
   - Or use forward slashes: `lib/mysql-connector-j-8.0.33.jar`

### Linux

1. **Permission denied:**
   ```bash
   sudo systemctl start mysql
   sudo mysql -u root -p
   ```

2. **SELinux blocking:**
   ```bash
   sudo setsebool -P httpd_can_network_connect_db 1
   ```

### Mac

1. **MySQL installed via Homebrew:**
   ```bash
   brew services start mysql
   mysql -u root -p
   ```

2. **MySQL installed via DMG:**
   - Check System Preferences → MySQL
   - Start MySQL service from there

---

## Connection String Variations

If default connection doesn't work, try these variations in `DBConnection.java`:

```java
// Standard connection
"jdbc:mysql://localhost:3306/banking_system"

// With timezone
"jdbc:mysql://localhost:3306/banking_system?serverTimezone=UTC"

// With SSL disabled (if SSL issues)
"jdbc:mysql://localhost:3306/banking_system?useSSL=false"

// With allowPublicKeyRetrieval (MySQL 8+)
"jdbc:mysql://localhost:3306/banking_system?allowPublicKeyRetrieval=true"

// Remote connection
"jdbc:mysql://your-server-ip:3306/banking_system"
```

---

## Still Having Issues?

1. **Check MySQL error log:**
   - Windows: `C:\ProgramData\MySQL\MySQL Server 8.0\Data\*.err`
   - Linux: `/var/log/mysql/error.log`
   - Mac: `/usr/local/mysql/data/*.err`

2. **Enable detailed logging:**
   Add this to connection URL:
   ```java
   "jdbc:mysql://localhost:3306/banking_system?logger=Slf4JLogger&profileSQL=true"
   ```

3. **Test with MySQL Workbench or phpMyAdmin:**
   - If these tools can connect, the issue is with Java/JDBC
   - If these tools can't connect, the issue is with MySQL itself

4. **Run the ConnectionTest utility:**
   ```bash
   java -cp "target/classes:lib/mysql-connector-j-8.0.33.jar" com.banking.util.ConnectionTest
   ```

This will provide comprehensive diagnostic information.
