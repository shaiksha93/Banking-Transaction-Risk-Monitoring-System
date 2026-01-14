-- ============================================
-- PL/SQL Stored Procedures and Functions
-- Banking Transaction & Risk Monitoring System
-- ============================================

DELIMITER $$

-- ============================================
-- RISK CHECK PROCEDURE
-- Checks if transaction is HIGH_RISK based on:
-- 1. Amount > 100000
-- 2. More than 3 transfers in last 10 minutes
-- ============================================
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
