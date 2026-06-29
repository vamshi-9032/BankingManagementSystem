package com.banking.exception;

/**
 * Thrown when a money transfer is invalid (e.g., self-transfer,
 * invalid receiver account, or duplicate accounts).
 */
public class InvalidTransferException extends RuntimeException {

    public InvalidTransferException(String message) {
        super(message);
    }

    public InvalidTransferException(String message, Throwable cause) {
        super(message, cause);
    }
}
