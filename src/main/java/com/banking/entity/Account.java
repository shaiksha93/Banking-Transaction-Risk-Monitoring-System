package com.banking.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Account Entity Class
 * Represents a bank account in the system
 */
public class Account {
    private String accountNumber;
    private int userId;
    private String pin;
    private BigDecimal balance;
    private AccountStatus accountStatus;
    private BigDecimal dailyTransferLimit;
    private BigDecimal dailyTransferUsed;
    private LocalDate lastResetDate;
    private int failedLoginAttempts;
    private LocalDateTime lastLoginAttempt;
    private LocalDateTime createdAt;

    public enum AccountStatus {
        ACTIVE, BLOCKED
    }

    public Account() {
    }

    public Account(String accountNumber, int userId, String pin, BigDecimal balance, 
                   AccountStatus accountStatus, BigDecimal dailyTransferLimit, 
                   BigDecimal dailyTransferUsed, LocalDate lastResetDate, 
                   int failedLoginAttempts, LocalDateTime lastLoginAttempt, 
                   LocalDateTime createdAt) {
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.pin = pin;
        this.balance = balance;
        this.accountStatus = accountStatus;
        this.dailyTransferLimit = dailyTransferLimit;
        this.dailyTransferUsed = dailyTransferUsed;
        this.lastResetDate = lastResetDate;
        this.failedLoginAttempts = failedLoginAttempts;
        this.lastLoginAttempt = lastLoginAttempt;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public BigDecimal getDailyTransferLimit() {
        return dailyTransferLimit;
    }

    public void setDailyTransferLimit(BigDecimal dailyTransferLimit) {
        this.dailyTransferLimit = dailyTransferLimit;
    }

    public BigDecimal getDailyTransferUsed() {
        return dailyTransferUsed;
    }

    public void setDailyTransferUsed(BigDecimal dailyTransferUsed) {
        this.dailyTransferUsed = dailyTransferUsed;
    }

    public LocalDate getLastResetDate() {
        return lastResetDate;
    }

    public void setLastResetDate(LocalDate lastResetDate) {
        this.lastResetDate = lastResetDate;
    }

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public LocalDateTime getLastLoginAttempt() {
        return lastLoginAttempt;
    }

    public void setLastLoginAttempt(LocalDateTime lastLoginAttempt) {
        this.lastLoginAttempt = lastLoginAttempt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", userId=" + userId +
                ", balance=" + balance +
                ", accountStatus=" + accountStatus +
                ", dailyTransferLimit=" + dailyTransferLimit +
                ", dailyTransferUsed=" + dailyTransferUsed +
                ", failedLoginAttempts=" + failedLoginAttempts +
                '}';
    }
}
