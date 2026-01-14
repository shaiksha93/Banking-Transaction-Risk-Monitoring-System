-- ============================================
-- Sample Data Insertion
-- Banking Transaction & Risk Monitoring System
-- ============================================

-- Clear existing data
DELETE FROM transactions;
DELETE FROM accounts;
DELETE FROM users;

-- Reset auto increment
ALTER TABLE users AUTO_INCREMENT = 1;
ALTER TABLE transactions AUTO_INCREMENT = 1;

-- ============================================
-- Insert Sample Users
-- ============================================
INSERT INTO users (username, full_name, email, phone) VALUES
('john_doe', 'John Doe', 'john.doe@email.com', '1234567890'),
('jane_smith', 'Jane Smith', 'jane.smith@email.com', '0987654321'),
('bob_wilson', 'Bob Wilson', 'bob.wilson@email.com', '5555555555');

-- ============================================
-- Insert Sample Accounts
-- PINs are hashed (using simple hash for demo: actual PINs are 1234, 5678, 9012)
-- In production, use proper password hashing (BCrypt, Argon2, etc.)
-- ============================================
INSERT INTO accounts (account_number, user_id, pin, balance, account_status, daily_transfer_limit) VALUES
('ACC001', 1, '81dc9bdb52d04dc20036dbd8313ed055', 500000.00, 'ACTIVE', 100000.00),  -- PIN: 1234
('ACC002', 2, 'e2c420d928d4bf8ce0ff2ec19b371514', 250000.00, 'ACTIVE', 100000.00),  -- PIN: 5678
('ACC003', 3, '5e40d09fa0529781afdbb4bc44df796e', 100000.00, 'ACTIVE', 100000.00);  -- PIN: 9012

-- ============================================
-- Insert Sample Transaction (High-Risk Scenario)
-- Transaction with amount > 100000
-- ============================================
INSERT INTO transactions (from_account, to_account, amount, transaction_type, status, risk_flag, transaction_timestamp) VALUES
('ACC001', 'ACC002', 150000.00, 'TRANSFER', 'SUCCESS', 'HIGH_RISK', DATE_SUB(NOW(), INTERVAL 5 MINUTE));

-- Update balances for the sample transaction
UPDATE accounts SET balance = balance - 150000.00 WHERE account_number = 'ACC001';
UPDATE accounts SET balance = balance + 150000.00 WHERE account_number = 'ACC002';
UPDATE accounts SET daily_transfer_used = 150000.00 WHERE account_number = 'ACC001';
