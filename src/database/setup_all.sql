-- ============================================
-- Complete Database Setup Script
-- Banking Transaction & Risk Monitoring System
-- Run this script to set up everything at once
-- ============================================

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS banking_system;
USE banking_system;

-- ============================================
-- SCHEMA CREATION
-- ============================================

-- Drop existing tables if they exist (in reverse order of dependencies)
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS users;

-- USERS TABLE
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ACCOUNTS TABLE
CREATE TABLE accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    user_id INT NOT NULL,
    pin VARCHAR(255) NOT NULL,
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

-- TRANSACTIONS TABLE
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

-- ============================================
-- STORED PROCEDURES
-- ============================================

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_risk_check$$

CREATE PROCEDURE sp_risk_check(
    IN p_from_account VARCHAR(20),
    IN p_amount DECIMAL(15, 2),
    OUT p_risk_flag VARCHAR(20)
)
BEGIN
    DECLARE v_transaction_count INT DEFAULT 0;
    DECLARE v_risk_level VARCHAR(20) DEFAULT 'LOW_RISK';
    
    -- Check 1: Amount > 100000
    IF p_amount > 100000 THEN
        SET v_risk_level = 'HIGH_RISK';
    END IF;
    
    -- Check 2: More than 3 transfers in last 10 minutes
    SELECT COUNT(*) INTO v_transaction_count
    FROM transactions
    WHERE from_account = p_from_account
      AND transaction_timestamp >= DATE_SUB(NOW(), INTERVAL 10 MINUTE)
      AND status = 'SUCCESS'
      AND transaction_type = 'TRANSFER';
    
    IF v_transaction_count >= 3 THEN
        SET v_risk_level = 'HIGH_RISK';
    END IF;
    
    SET p_risk_flag = v_risk_level;
END$$

DELIMITER ;

-- ============================================
-- TRIGGERS
-- ============================================

DELIMITER $$

DROP TRIGGER IF EXISTS trg_update_balance_after_transaction$$

CREATE TRIGGER trg_update_balance_after_transaction
AFTER UPDATE ON transactions
FOR EACH ROW
BEGIN
    -- Only process if status changed to SUCCESS
    IF NEW.status = 'SUCCESS' AND (OLD.status IS NULL OR OLD.status != 'SUCCESS') THEN
        -- Deduct from sender account
        UPDATE accounts
        SET balance = balance - NEW.amount
        WHERE account_number = NEW.from_account;
        
        -- Add to receiver account
        UPDATE accounts
        SET balance = balance + NEW.amount
        WHERE account_number = NEW.to_account;
        
        -- Update daily transfer used for sender
        UPDATE accounts
        SET daily_transfer_used = daily_transfer_used + NEW.amount
        WHERE account_number = NEW.from_account;
    END IF;
END$$

DROP TRIGGER IF EXISTS trg_prevent_negative_balance$$

CREATE TRIGGER trg_prevent_negative_balance
BEFORE UPDATE ON accounts
FOR EACH ROW
BEGIN
    IF NEW.balance < 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Insufficient balance: Cannot have negative balance';
    END IF;
END$$

DELIMITER ;

-- ============================================
-- SAMPLE DATA
-- ============================================

-- Clear existing data
DELETE FROM transactions;
DELETE FROM accounts;
DELETE FROM users;

-- Reset auto increment
ALTER TABLE users AUTO_INCREMENT = 1;
ALTER TABLE transactions AUTO_INCREMENT = 1;

-- Insert Sample Users
INSERT INTO users (username, full_name, email, phone) VALUES
('john_doe', 'John Doe', 'john.doe@email.com', '1234567890'),
('jane_smith', 'Jane Smith', 'jane.smith@email.com', '0987654321'),
('bob_wilson', 'Bob Wilson', 'bob.wilson@email.com', '5555555555');

-- Insert Sample Accounts
-- PINs are hashed (using MD5 for demo: actual PINs are 1234, 5678, 9012)
INSERT INTO accounts (account_number, user_id, pin, balance, account_status, daily_transfer_limit) VALUES
('ACC001', 1, '81dc9bdb52d04dc20036dbd8313ed055', 500000.00, 'ACTIVE', 100000.00),  -- PIN: 1234
('ACC002', 2, 'e2c420d928d4bf8ce0ff2ec19b371514', 250000.00, 'ACTIVE', 100000.00),  -- PIN: 5678
('ACC003', 3, '5e40d09fa0529781afdbb4bc44df796e', 100000.00, 'ACTIVE', 100000.00);  -- PIN: 9012

-- Insert Sample Transaction (High-Risk Scenario)
INSERT INTO transactions (from_account, to_account, amount, transaction_type, status, risk_flag, transaction_timestamp) VALUES
('ACC001', 'ACC002', 150000.00, 'TRANSFER', 'SUCCESS', 'HIGH_RISK', DATE_SUB(NOW(), INTERVAL 5 MINUTE));

-- Update balances for the sample transaction
UPDATE accounts SET balance = balance - 150000.00 WHERE account_number = 'ACC001';
UPDATE accounts SET balance = balance + 150000.00 WHERE account_number = 'ACC002';
UPDATE accounts SET daily_transfer_used = 150000.00 WHERE account_number = 'ACC001';

-- ============================================
-- SETUP COMPLETE
-- ============================================
SELECT 'Database setup completed successfully!' AS Status;
