package com.banking.exception;

/**
 * Custom exception for insufficient balance scenarios
 */
public class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
