# Quick Start Guide

## Prerequisites

1. **Java 17** installed and configured
2. **MySQL 8+** server running
3. **Maven** (optional, for easier build)

## Step-by-Step Setup

### 1. Database Setup

```bash
# Login to MySQL
mysql -u root -p

# Create database
CREATE DATABASE banking_system;

# Exit MySQL
exit;

# Run complete setup script
mysql -u root -p banking_system < database/setup_all.sql
```

**OR** run individual scripts in order:
```bash
mysql -u root -p banking_system < database/schema.sql
mysql -u root -p banking_system < database/procedures.sql
mysql -u root -p banking_system < database/triggers.sql
mysql -u root -p banking_system < database/sample_data.sql
```

### 2. Configure Database Connection

Edit `src/main/java/com/banking/util/DBConnection.java`:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/banking_system";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_mysql_password";
```

### 3. Download MySQL Connector

Download `mysql-connector-j-8.0.33.jar` from:
https://dev.mysql.com/downloads/connector/j/

Place it in a `lib/` directory in the project root.

### 4. Compile and Run

#### Option A: Using Maven

```bash
# Compile
mvn clean compile

# Run
mvn exec:java
```

#### Option B: Using Command Line

```bash
# Create output directory
mkdir -p target/classes

# Compile (Windows)
javac -cp "lib\mysql-connector-j-8.0.33.jar" -d target\classes src\main\java\com\banking\**\*.java

# Compile (Linux/Mac)
javac -cp "lib/mysql-connector-j-8.0.33.jar" -d target/classes src/main/java/com/banking/**/*.java

# Run (Windows)
java -cp "target\classes;lib\mysql-connector-j-8.0.33.jar" com.banking.main.MainApp

# Run (Linux/Mac)
java -cp "target/classes:lib/mysql-connector-j-8.0.33.jar" com.banking.main.MainApp
```

## Testing the System

### Login Test

```
Enter Account Number: ACC001
Enter PIN: 1234
```

Expected: ✓ Login successful!

### View Account Details

After login, select option `1`:
- Should display account balance, status, and transfer limits

### Transfer Funds Test

After login, select option `3`:
```
Enter Recipient Account Number: ACC002
Enter Amount: ₹50000
```

Expected: ✓ Transfer successful with transaction details

### High-Risk Transaction Test

Transfer more than ₹100,000:
```
Enter Recipient Account Number: ACC002
Enter Amount: ₹150000
```

Expected: Risk Flag: HIGH_RISK

### Insufficient Balance Test

Try transferring more than available balance:
```
Enter Recipient Account Number: ACC002
Enter Amount: ₹1000000
```

Expected: ✗ Transfer failed: Insufficient balance

### Account Blocking Test

Enter wrong PIN 3 times:
```
Enter Account Number: ACC001
Enter PIN: 9999  (wrong)
Enter PIN: 9999  (wrong)
Enter PIN: 9999  (wrong)
```

Expected: ✗ Account blocked due to 3 failed login attempts

## Sample Accounts

| Account | PIN  | Balance    |
|---------|------|------------|
| ACC001  | 1234 | ₹500,000   |
| ACC002  | 5678 | ₹250,000   |
| ACC003  | 9012 | ₹100,000   |

## Troubleshooting

### Connection Error

**Error**: `Failed to establish database connection`

**Solution**: 
- Verify MySQL is running: `mysqladmin -u root -p status`
- Check database exists: `SHOW DATABASES;`
- Verify credentials in `DBConnection.java`

### ClassNotFoundException

**Error**: `ClassNotFoundException: com.mysql.cj.jdbc.Driver`

**Solution**: 
- Ensure MySQL connector JAR is in classpath
- Check JAR file name matches version in pom.xml

### Procedure Not Found

**Error**: `Procedure 'banking_system.sp_risk_check' doesn't exist`

**Solution**: 
- Run `database/procedures.sql` script
- Verify procedure exists: `SHOW PROCEDURE STATUS WHERE Db = 'banking_system';`

### Trigger Error

**Error**: `Trigger doesn't exist`

**Solution**: 
- Run `database/triggers.sql` script
- Verify triggers: `SHOW TRIGGERS FROM banking_system;`

## Console Output Example

```
==========================================
  Banking Transaction & Risk Monitoring
           System v1.0
==========================================

--- LOGIN ---
Enter Account Number: ACC001
Enter PIN: 1234

✓ Login successful!
Welcome, Account: ACC001

==========================================
           MAIN MENU
==========================================
1. View Account Details
2. Check Balance
3. Transfer Funds
4. View Recent Transactions
5. Logout
==========================================
Enter your choice: 3

--- TRANSFER FUNDS ---
Enter Recipient Account Number: ACC002
Enter Amount: ₹50000

✓ Transfer successful!
Transaction ID: 2
From: ACC001
To: ACC002
Amount: ₹50000
Risk Flag: LOW_RISK
Status: SUCCESS
```

## Next Steps

- Review the code structure in `src/main/java/com/banking/`
- Explore database schema in `database/schema.sql`
- Test different scenarios and edge cases
- Review PL/SQL procedures and triggers
