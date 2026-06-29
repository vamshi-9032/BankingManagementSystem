package com.banking.repository;

import com.banking.entity.Transaction;
import com.banking.entity.Transaction.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Transaction entity.
 * Provides methods to fetch transaction history for accounts.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Get all transactions for an account ordered by dateTime descending
     * (latest first).
     */
    List<Transaction> findByAccountNumberOrderByDateTimeDesc(String accountNumber);

    /** Get paginated transactions for an account (latest first) */
    Page<Transaction> findByAccountNumberOrderByDateTimeDesc(String accountNumber, Pageable pageable);

    /** Get latest N transactions for mini statement */
    List<Transaction> findTop10ByAccountNumberOrderByDateTimeDesc(String accountNumber);

    /** Get transactions by type for an account */
    List<Transaction> findByAccountNumberAndTransactionTypeOrderByDateTimeDesc(
            String accountNumber, TransactionType transactionType);

    /** Count total transactions for an account */
    long countByAccountNumber(String accountNumber);
}
