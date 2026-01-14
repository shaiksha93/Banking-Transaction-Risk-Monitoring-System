package com.banking.service;

import com.banking.entity.Transaction;
import com.banking.exception.DatabaseException;
import com.banking.util.DBConnection;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Risk Monitoring Service
 * Handles risk assessment using PL/SQL stored procedures
 */
public class RiskService {
    private static final String CALL_RISK_CHECK = "{CALL sp_risk_check(?, ?, ?)}";

    /**
     * Check transaction risk using PL/SQL stored procedure
     * @param fromAccount Source account number
     * @param amount Transaction amount
     * @return Risk flag (LOW_RISK or HIGH_RISK)
     * @throws DatabaseException if database error occurs
     */
    public Transaction.RiskFlag checkTransactionRisk(String fromAccount, java.math.BigDecimal amount) 
            throws DatabaseException {
        Connection connection = null;
        try {
            connection = DBConnection.getConnection();
            CallableStatement cs = connection.prepareCall(CALL_RISK_CHECK);
            cs.setString(1, fromAccount);
            cs.setBigDecimal(2, amount);
            cs.registerOutParameter(3, java.sql.Types.VARCHAR);
            
            cs.execute();
            
            String riskFlagStr = cs.getString(3);
            Transaction.RiskFlag riskFlag = Transaction.RiskFlag.valueOf(riskFlagStr);
            
            DBConnection.commit(connection);
            return riskFlag;
        } catch (SQLException e) {
            DBConnection.rollback(connection);
            throw new DatabaseException("Error checking transaction risk: " + e.getMessage(), e);
        } finally {
            DBConnection.closeConnection(connection);
        }
    }
}
