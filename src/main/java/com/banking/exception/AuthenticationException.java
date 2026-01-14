package com.banking.exception;

/**
 * Custom exception for authentication failures
 */
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
