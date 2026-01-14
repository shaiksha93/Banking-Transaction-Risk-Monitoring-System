package com.banking.exception;

/**
 * Custom exception for daily transfer limit exceeded scenarios
 */
public class TransferLimitExceededException extends Exception {
    public TransferLimitExceededException(String message) {
        super(message);
    }
}
