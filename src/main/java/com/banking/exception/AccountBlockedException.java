package com.banking.exception;

/**
 * Custom exception for blocked account scenarios
 */
public class AccountBlockedException extends Exception {
    public AccountBlockedException(String message) {
        super(message);
    }
}
