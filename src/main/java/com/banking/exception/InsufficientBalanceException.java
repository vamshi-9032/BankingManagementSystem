package com.banking.exception;

/**
 * Thrown when a user's account balance is insufficient
 * for a withdrawal or transfer operation.
 */
public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(String message) {
        super(message);
    }

    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
    }
}
