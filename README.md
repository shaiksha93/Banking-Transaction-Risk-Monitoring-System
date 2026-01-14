# Banking Transaction & Risk Monitoring System

A complete, production-grade console-based banking system built with Java 17, MySQL 8+, and PL/SQL. This system demonstrates core Java concepts, JDBC transaction management with ACID properties, and business logic implementation using stored procedures and triggers.

## Features

- **User Authentication**: Secure login with account number and PIN, with 3-attempt lockout mechanism
- **Account Management**: View account details, check balance, monitor account status
- **Fund Transfer**: ACID-compliant fund transfers with comprehensive validation
- **Transaction Logging**: Complete audit trail of all transactions
- **Risk Monitoring**: PL/SQL-based risk assessment for high-value or suspicious transactions
- **Database Triggers**: Automatic balance updates and negative balance prevention

## Technology Stack

- **Java**: 17 (Core Java only, no frameworks)
- **Database**: MySQL 8+
- **JDBC**: For database connectivity
- **PL/SQL**: Stored procedures and triggers

## Architecture

```
src/main/java/com/banking/
├── entity/          # Domain models (User, Account, Transaction)
├── dao/             # Data Access Objects (AccountDAO, TransactionDAO)
├── service/         # Business logic (AuthService, BankingService, RiskService)
├── util/            # Utilities (DBConnection, InputUtil, PinHasher)
├── exception/       # Custom exceptions
└── main/            # Main application entry point
```

## Database Setup

### Prerequisites

1. Install MySQL 8+ server
2. Create a database named `banking_system`
3. Update database credentials in `DBConnection.java` if needed

### Step 1: Create Database

```sql
CREATE DATABASE banking_system;
USE banking_system;
```

### Step 2: Run Schema Script

Execute the schema creation script:

```bash
mysql -u root -p banking_system < database/schema.sql
```

### Step 3: Create Stored Procedures

Execute the procedures script:

```bash
mysql -u root -p banking_system < database/procedures.sql
```

### Step 4: Create Triggers

Execute the triggers script:

```bash
mysql -u root -p banking_system < database/triggers.sql
```

### Step 5: Insert Sample Data

Execute the sample data script:

```bash
mysql -u root -p banking_system < database/sample_data.sql
```

## Configuration

Update database connection details in `src/main/java/com/banking/util/DBConnection.java`:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/banking_system";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_password";
```

## Sample Accounts

The system comes with 3 sample accounts:

| Account Number | PIN  | Balance    | Status |
|----------------|------|------------|--------|
| ACC001         | 1234 | ₹500,000   | ACTIVE |
| ACC002         | 5678 | ₹250,000   | ACTIVE |
| ACC003         | 9012 | ₹100,000   | ACTIVE |

## Building and Running

### Using Maven

1. **Compile the project:**
   ```bash
   mvn clean compile
   ```

2. **Run the application:**
   ```bash
   mvn exec:java
   ```

### Using Command Line (Java)

1. **Compile all Java files:**
   ```bash
   javac -cp "lib/mysql-connector-j-8.0.33.jar" -d target/classes src/main/java/com/banking/**/*.java
   ```

2. **Run the application:**
   ```bash
   java -cp "target/classes:lib/mysql-connector-j-8.0.33.jar" com.banking.main.MainApp
   ```

## Usage Example

### Login Flow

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
```

### Main Menu

```
==========================================
           MAIN MENU
==========================================
1. View Account Details
2. Check Balance
3. Transfer Funds
4. View Recent Transactions
5. Logout
==========================================
Enter your choice: 1
```

### Transfer Funds

```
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

## Database Schema

### Users Table
- `user_id` (PK)
- `username`
- `full_name`
- `email`
- `phone`
- `created_at`

### Accounts Table
- `account_number` (PK)
- `user_id` (FK)
- `pin` (hashed)
- `balance`
- `account_status` (ACTIVE/BLOCKED)
- `daily_transfer_limit`
- `daily_transfer_used`
- `failed_login_attempts`

### Transactions Table
- `transaction_id` (PK)
- `from_account` (FK)
- `to_account` (FK)
- `amount`
- `transaction_type`
- `status` (SUCCESS/FAILED/PENDING)
- `risk_flag` (LOW_RISK/HIGH_RISK)
- `transaction_timestamp`

## PL/SQL Components

### Stored Procedure: `sp_risk_check`

Marks transactions as HIGH_RISK if:
- Amount > ₹100,000
- More than 3 transfers in last 10 minutes

### Triggers

1. **trg_update_balance_after_transaction**: Automatically updates account balances when transaction status changes to SUCCESS
2. **trg_prevent_negative_balance**: Prevents negative balance updates

## Security Features

- PIN hashing (MD5 for demo - use BCrypt/Argon2 in production)
- Account blocking after 3 failed login attempts
- Daily transfer limits
- Transaction validation and rollback on failure
- Risk monitoring for suspicious activities

## Error Handling

The system includes comprehensive error handling:

- `AuthenticationException`: Invalid credentials
- `AccountBlockedException`: Account is blocked
- `InsufficientBalanceException`: Insufficient funds
- `TransferLimitExceededException`: Daily limit exceeded
- `DatabaseException`: Database-related errors

## ACID Properties

The fund transfer operation ensures:

- **Atomicity**: All-or-nothing execution using transactions
- **Consistency**: Database constraints maintain data integrity
- **Isolation**: Transaction isolation prevents concurrent access issues
- **Durability**: Committed transactions are permanently stored

## Project Structure

```
.
├── database/
│   ├── schema.sql          # Database schema
│   ├── procedures.sql      # PL/SQL stored procedures
│   ├── triggers.sql        # Database triggers
│   └── sample_data.sql     # Sample data
├── src/main/java/com/banking/
│   ├── entity/             # Entity classes
│   ├── dao/                # Data Access Objects
│   ├── service/            # Service layer
│   ├── util/               # Utility classes
│   ├── exception/          # Custom exceptions
│   └── main/               # Main application
├── pom.xml                 # Maven configuration
└── README.md               # This file
```

## Testing Scenarios

### High-Risk Transaction
Transfer more than ₹100,000 to trigger HIGH_RISK flag:
```
Enter Amount: ₹150000
Risk Flag: HIGH_RISK
```

### Insufficient Balance
Attempt transfer exceeding account balance:
```
✗ Transfer failed: Insufficient balance. Available: ₹50000, Required: ₹100000
```

### Account Blocking
Enter wrong PIN 3 times:
```
✗ Account blocked due to 3 failed login attempts. Please contact customer service.
```

## Notes

- This is a demonstration system. For production use:
  - Replace MD5 with BCrypt/Argon2 for PIN hashing
  - Add SSL/TLS for database connections
  - Implement proper logging framework
  - Add comprehensive unit tests
  - Use connection pooling
  - Implement proper session management

## License

This project is for educational and demonstration purposes.
