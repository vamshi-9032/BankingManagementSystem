package com.banking.service;

import com.banking.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for Admin operations.
 * Handles user approval, rejection, and management.
 */
public interface AdminService {

    /** Approve a pending user: set status ACTIVE, generate account number & customer ID */
    User approveUser(Long userId);

    /** Reject a pending user: set status REJECTED */
    User rejectUser(Long userId);

    /** Delete a user by ID */
    void deleteUser(Long userId);

    /** Search users by keyword (name, username, email, account number) */
    List<User> searchUsers(String keyword);

    /** Get all users with pagination */
    Page<User> getAllUsers(Pageable pageable);

    /** Get count of pending users (for dashboard badge) */
    long getPendingUserCount();

    /** Get count of active users */
    long getActiveUserCount();
}
