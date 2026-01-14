-- ============================================
-- Banking Transaction & Risk Monitoring System
-- Database Schema
-- ============================================

-- Drop existing tables if they exist (in reverse order of dependencies)
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS users;

-- ============================================
-- USERS TABLE
-- ============================================
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- ACCOUNTS TABLE
-- ============================================
CREATE TABLE accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    user_id INT NOT NULL,
    pin VARCHAR(255) NOT NULL, -- Hashed PIN
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    account_status ENUM('ACTIVE', 'BLOCKED') NOT NULL DEFAULT 'ACTIVE',
    daily_transfer_limit DECIMAL(15, 2) NOT NULL DEFAULT 100000.00,
    daily_transfer_used DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    last_reset_date DATE DEFAULT (CURRENT_DATE),
    failed_login_attempts INT NOT NULL DEFAULT 0,
    last_login_attempt TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_account_status (account_status),
    CHECK (balance >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- TRANSACTIONS TABLE
-- ============================================
CREATE TABLE transactions (
    transaction_id INT PRIMARY KEY AUTO_INCREMENT,
    from_account VARCHAR(20) NOT NULL,
    to_account VARCHAR(20) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    transaction_type ENUM('TRANSFER', 'DEPOSIT', 'WITHDRAWAL') NOT NULL DEFAULT 'TRANSFER',
    status ENUM('SUCCESS', 'FAILED', 'PENDING') NOT NULL DEFAULT 'PENDING',
    risk_flag ENUM('LOW_RISK', 'HIGH_RISK') NOT NULL DEFAULT 'LOW_RISK',
    failure_reason VARCHAR(255),
    transaction_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_account) REFERENCES accounts(account_number) ON DELETE RESTRICT,
    FOREIGN KEY (to_account) REFERENCES accounts(account_number) ON DELETE RESTRICT,
    INDEX idx_from_account (from_account),
    INDEX idx_to_account (to_account),
    INDEX idx_transaction_timestamp (transaction_timestamp),
    INDEX idx_status (status),
    INDEX idx_risk_flag (risk_flag),
    CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
