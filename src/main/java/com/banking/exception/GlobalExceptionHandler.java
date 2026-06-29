package com.banking.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Global Exception Handler using @ControllerAdvice.
 * Catches all custom exceptions and renders appropriate error views.
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handle InsufficientBalanceException.
     * Shown when user tries to withdraw/transfer more than balance.
     */
    @ExceptionHandler(InsufficientBalanceException.class)
    public String handleInsufficientBalance(InsufficientBalanceException ex, Model model) {
        log.error("Insufficient Balance: {}", ex.getMessage());
        model.addAttribute("errorTitle", "Insufficient Balance");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorIcon", "bi-exclamation-triangle-fill");
        return "error/error";
    }

    /**
     * Handle UserNotFoundException.
     * Shown when a user cannot be found by the given identifier.
     */
    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFound(UserNotFoundException ex, Model model) {
        log.error("User Not Found: {}", ex.getMessage());
        model.addAttribute("errorTitle", "User Not Found");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorIcon", "bi-person-x-fill");
        return "error/error";
    }

    /**
     * Handle InvalidTransferException.
     * Shown on self-transfer or invalid account number.
     */
    @ExceptionHandler(InvalidTransferException.class)
    public String handleInvalidTransfer(InvalidTransferException ex, Model model) {
        log.error("Invalid Transfer: {}", ex.getMessage());
        model.addAttribute("errorTitle", "Invalid Transfer");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorIcon", "bi-arrow-left-right");
        return "error/error";
    }

    /**
     * Handle all other uncaught exceptions.
     */
    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        log.error("Unexpected Error: {}", ex.getMessage(), ex);
        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute("errorMessage", "An unexpected error occurred. Please try again later.");
        model.addAttribute("errorIcon", "bi-bug-fill");
        return "error/error";
    }
}
