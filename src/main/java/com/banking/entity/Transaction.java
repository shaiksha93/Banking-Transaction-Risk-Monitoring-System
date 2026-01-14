package com.banking.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction Entity Class
 * Represents a banking transaction
 */
public class Transaction {
    private int transactionId;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private TransactionType transactionType;
    private TransactionStatus status;
    private RiskFlag riskFlag;
    private String failureReason;
    private LocalDateTime transactionTimestamp;

    public enum TransactionType {
        TRANSFER, DEPOSIT, WITHDRAWAL
    }

    public enum TransactionStatus {
        SUCCESS, FAILED, PENDING
    }

    public enum RiskFlag {
        LOW_RISK, HIGH_RISK
    }

    public Transaction() {
    }

    public Transaction(int transactionId, String fromAccount, String toAccount, 
                       BigDecimal amount, TransactionType transactionType, 
                       TransactionStatus status, RiskFlag riskFlag, 
                       String failureReason, LocalDateTime transactionTimestamp) {
        this.transactionId = transactionId;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.transactionType = transactionType;
        this.status = status;
        this.riskFlag = riskFlag;
        this.failureReason = failureReason;
        this.transactionTimestamp = transactionTimestamp;
    }

    // Getters and Setters
    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public String getFromAccount() {
        return fromAccount;
    }

    public void setFromAccount(String fromAccount) {
        this.fromAccount = fromAccount;
    }

    public String getToAccount() {
        return toAccount;
    }

    public void setToAccount(String toAccount) {
        this.toAccount = toAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public RiskFlag getRiskFlag() {
        return riskFlag;
    }

    public void setRiskFlag(RiskFlag riskFlag) {
        this.riskFlag = riskFlag;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public LocalDateTime getTransactionTimestamp() {
        return transactionTimestamp;
    }

    public void setTransactionTimestamp(LocalDateTime transactionTimestamp) {
        this.transactionTimestamp = transactionTimestamp;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId=" + transactionId +
                ", fromAccount='" + fromAccount + '\'' +
                ", toAccount='" + toAccount + '\'' +
                ", amount=" + amount +
                ", transactionType=" + transactionType +
                ", status=" + status +
                ", riskFlag=" + riskFlag +
                ", failureReason='" + failureReason + '\'' +
                ", transactionTimestamp=" + transactionTimestamp +
                '}';
    }
}
