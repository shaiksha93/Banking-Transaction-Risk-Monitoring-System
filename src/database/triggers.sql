-- ============================================
-- Database Triggers
-- Banking Transaction & Risk Monitoring System
-- ============================================

DELIMITER $$

-- ============================================
-- TRIGGER: Auto-update account balance after successful transaction
-- ============================================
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

-- ============================================
-- TRIGGER: Prevent negative balance
-- ============================================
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
