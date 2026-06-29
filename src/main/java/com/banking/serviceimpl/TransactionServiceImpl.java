package com.banking.serviceimpl;

import com.banking.dto.TransferDTO;
import com.banking.entity.Transaction;
import com.banking.entity.Transaction.TransactionType;
import com.banking.entity.User;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidTransferException;
import com.banking.exception.UserNotFoundException;
import com.banking.repository.TransactionRepository;
import com.banking.repository.UserRepository;
import com.banking.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementation of TransactionService.
 * Handles deposit, withdrawal, and money transfer operations.
 * All monetary operations are wrapped in transactions for atomicity.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Deposit money into an account.
     * Validates amount > 0, updates balance, and records transaction.
     */
    @Override
    public Transaction deposit(String accountNumber, BigDecimal amount, String description) {
        log.info("Deposit ₹{} into account: {}", amount, accountNumber);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        }

        User user = userRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new UserNotFoundException("Account not found: " + accountNumber));

        // Update balance
        BigDecimal newBalance = user.getBalance().add(amount);
        user.setBalance(newBalance);
        userRepository.save(user);

        // Record transaction
        Transaction transaction = Transaction.builder()
                .accountNumber(accountNumber)
                .transactionType(TransactionType.CREDIT)
                .amount(amount)
                .balanceAfterTransaction(newBalance)
                .description(description != null ? description : "Deposit")
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Deposit successful. New balance: ₹{}", newBalance);
        return saved;
    }

    /**
     * Withdraw money from an account.
     * Validates sufficient balance before deducting.
     */
    @Override
    public Transaction withdraw(String accountNumber, BigDecimal amount, String description) {
        log.info("Withdrawal ₹{} from account: {}", amount, accountNumber);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero");
        }

        User user = userRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new UserNotFoundException("Account not found: " + accountNumber));

        // Check sufficient balance
        if (user.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                String.format("Insufficient balance. Available: ₹%.2f, Requested: ₹%.2f",
                    user.getBalance(), amount));
        }

        // Deduct balance
        BigDecimal newBalance = user.getBalance().subtract(amount);
        user.setBalance(newBalance);
        userRepository.save(user);

        // Record transaction
        Transaction transaction = Transaction.builder()
                .accountNumber(accountNumber)
                .transactionType(TransactionType.DEBIT)
                .amount(amount)
                .balanceAfterTransaction(newBalance)
                .description(description != null ? description : "Withdrawal")
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Withdrawal successful. New balance: ₹{}", newBalance);
        return saved;
    }

    /**
     * Transfer money from sender to receiver.
     * Validates receiver exists, not self-transfer, and sufficient balance.
     * Creates two transaction records (DEBIT for sender, CREDIT for receiver).
     */
    @Override
    public void transfer(String senderAccountNumber, TransferDTO transferDTO) {
        log.info("Transfer ₹{} from {} to {}",
            transferDTO.getAmount(), senderAccountNumber, transferDTO.getReceiverAccountNumber());

        String receiverAccountNumber = transferDTO.getReceiverAccountNumber();

        // Validate not self-transfer
        if (senderAccountNumber.equals(receiverAccountNumber)) {
            throw new InvalidTransferException("Cannot transfer money to your own account");
        }

        // Get sender
        User sender = userRepository.findByAccountNumber(senderAccountNumber)
                .orElseThrow(() -> new UserNotFoundException("Sender account not found: " + senderAccountNumber));

        // Get receiver
        User receiver = userRepository.findByAccountNumber(receiverAccountNumber)
                .orElseThrow(() -> new InvalidTransferException(
                    "Receiver account not found: " + receiverAccountNumber + ". Please check the account number."));

        BigDecimal amount = transferDTO.getAmount();

        // Check sender's balance
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                String.format("Insufficient balance for transfer. Available: ₹%.2f, Requested: ₹%.2f",
                    sender.getBalance(), amount));
        }

        // Deduct from sender
        BigDecimal senderNewBalance = sender.getBalance().subtract(amount);
        sender.setBalance(senderNewBalance);
        userRepository.save(sender);

        // Credit to receiver
        BigDecimal receiverNewBalance = receiver.getBalance().add(amount);
        receiver.setBalance(receiverNewBalance);
        userRepository.save(receiver);

        String remark = transferDTO.getDescription() != null && !transferDTO.getDescription().isBlank()
                ? transferDTO.getDescription()
                : "Transfer";

        // Record DEBIT transaction for sender
        transactionRepository.save(Transaction.builder()
                .accountNumber(senderAccountNumber)
                .transactionType(TransactionType.DEBIT)
                .amount(amount)
                .balanceAfterTransaction(senderNewBalance)
                .description("Transfer to A/C " + receiverAccountNumber + " | " + remark)
                .build());

        // Record CREDIT transaction for receiver
        transactionRepository.save(Transaction.builder()
                .accountNumber(receiverAccountNumber)
                .transactionType(TransactionType.CREDIT)
                .amount(amount)
                .balanceAfterTransaction(receiverNewBalance)
                .description("Transfer from A/C " + senderAccountNumber + " | " + remark)
                .build());

        log.info("Transfer successful. Sender balance: ₹{}, Receiver balance: ₹{}",
            senderNewBalance, receiverNewBalance);
    }

    /** Get last 10 transactions for mini statement */
    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getMiniStatement(String accountNumber) {
        return transactionRepository.findTop10ByAccountNumberOrderByDateTimeDesc(accountNumber);
    }

    /** Get all transactions (full statement) */
    @Override
    @Transactional(readOnly = true)
    public List<Transaction> getFullStatement(String accountNumber) {
        return transactionRepository.findByAccountNumberOrderByDateTimeDesc(accountNumber);
    }

    /** Get paginated full statement */
    @Override
    @Transactional(readOnly = true)
    public Page<Transaction> getFullStatementPaged(String accountNumber, Pageable pageable) {
        return transactionRepository.findByAccountNumberOrderByDateTimeDesc(accountNumber, pageable);
    }
}
