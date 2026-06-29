package com.banking.serviceimpl;

import com.banking.entity.User;
import com.banking.entity.User.UserStatus;
import com.banking.exception.UserNotFoundException;
import com.banking.repository.UserRepository;
import com.banking.service.AdminService;
import com.banking.util.AccountUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of AdminService.
 * Handles user approval/rejection and admin dashboard data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;

    /**
     * Approve a pending user.
     * Sets status to ACTIVE and generates Account Number + Customer ID.
     */
    @Override
    public User approveUser(Long userId) {
        log.info("Admin approving user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        // Generate unique account number and customer ID
        String accountNumber = AccountUtil.generateAccountNumber();
        // Ensure account number is unique
        while (userRepository.findByAccountNumber(accountNumber).isPresent()) {
            accountNumber = AccountUtil.generateAccountNumber();
        }

        long sequence = userRepository.count() + 1;
        String customerId = AccountUtil.generateCustomerId(sequence);

        user.setStatus(UserStatus.ACTIVE);
        user.setAccountNumber(accountNumber);
        user.setCustomerId(customerId);

        User approvedUser = userRepository.save(user);
        log.info("User approved: {} | Account: {} | Customer ID: {}",
                user.getUsername(), accountNumber, customerId);
        return approvedUser;
    }

    /**
     * Reject a pending user.
     * Sets status to REJECTED.
     */
    @Override
    public User rejectUser(Long userId) {
        log.info("Admin rejecting user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        user.setStatus(UserStatus.REJECTED);
        User rejectedUser = userRepository.save(user);
        log.info("User rejected: {}", user.getUsername());
        return rejectedUser;
    }

    /**
     * Permanently delete a user record.
     */
    @Override
    public void deleteUser(Long userId) {
        log.info("Admin deleting user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        userRepository.delete(user);
        log.info("User deleted: {}", user.getUsername());
    }

    /**
     * Search users by keyword across multiple fields.
     */
    @Override
    @Transactional(readOnly = true)
    public List<User> searchUsers(String keyword) {
        log.debug("Searching users with keyword: {}", keyword);
        return userRepository.searchUsers(keyword);
    }

    /**
     * Get all non-admin users with pagination.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findByRole("ROLE_USER", pageable);
    }

    /**
     * Count users with PENDING status for dashboard notification badge.
     */
    @Override
    @Transactional(readOnly = true)
    public long getPendingUserCount() {
        return userRepository.countByStatus(UserStatus.PENDING);
    }

    /**
     * Count users with ACTIVE status for dashboard stats.
     */
    @Override
    @Transactional(readOnly = true)
    public long getActiveUserCount() {
        return userRepository.countByStatus(UserStatus.ACTIVE);
    }
}
