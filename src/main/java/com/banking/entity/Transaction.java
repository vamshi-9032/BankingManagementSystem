package com.banking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction entity to record all banking operations.
 * Each deposit, withdrawal, or transfer creates a transaction record.
 */
@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Account number linked to this transaction */
    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    /**
     * Type of transaction:
     * CREDIT - Deposit or incoming transfer
     * DEBIT  - Withdrawal or outgoing transfer
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    /** Amount of the transaction */
    @Column(name = "amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;

    /** Balance in the account after the transaction */
    @Column(name = "balance_after_transaction", precision = 15, scale = 2)
    private BigDecimal balanceAfterTransaction;

    /** Human-readable description (e.g., "Transfer to XXXX") */
    @Column(name = "description")
    private String description;

    /** Timestamp of the transaction */
    @Column(name = "date_time")
    private LocalDateTime dateTime;

    /** Set timestamp before persisting */
    @PrePersist
    protected void onCreate() {
        this.dateTime = LocalDateTime.now();
    }

    /** Enum for transaction types */
    public enum TransactionType {
        CREDIT, DEBIT
    }
}
