package com.banking.service;

import com.banking.dto.TransferDTO;
import com.banking.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service interface for Transaction operations.
 * Handles deposit, withdraw, transfer, and statement retrieval.
 */
public interface TransactionService {

    /** Deposit amount into user's account */
    Transaction deposit(String accountNumber, BigDecimal amount, String description);

    /** Withdraw amount from user's account */
    Transaction withdraw(String accountNumber, BigDecimal amount, String description);

    /** Transfer money between two accounts */
    void transfer(String senderAccountNumber, TransferDTO transferDTO);

    /** Get last 10 transactions for mini statement */
    List<Transaction> getMiniStatement(String accountNumber);

    /** Get all transactions for full statement */
    List<Transaction> getFullStatement(String accountNumber);

    /** Get paginated transactions for full statement */
    Page<Transaction> getFullStatementPaged(String accountNumber, Pageable pageable);
}
