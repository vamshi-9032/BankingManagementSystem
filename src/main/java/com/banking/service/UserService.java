package com.banking.service;

import com.banking.dto.ChangePasswordDTO;
import com.banking.dto.RegisterDTO;
import com.banking.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for User operations.
 * Defines the contract for user registration, profile, and password management.
 */
public interface UserService {

    /** Register a new user (status: PENDING) */
    User registerUser(RegisterDTO registerDTO);

    /** Find user by username */
    Optional<User> findByUsername(String username);

    /** Find user by account number */
    Optional<User> findByAccountNumber(String accountNumber);

    /** Get user by ID or throw UserNotFoundException */
    User getUserById(Long id);

    /** Get all users with PENDING status */
    List<User> getPendingUsers();

    /** Get all ACTIVE users with pagination */
    Page<User> getActiveUsers(Pageable pageable);

    /** Check if username is already taken */
    boolean isUsernameTaken(String username);

    /** Check if email is already registered */
    boolean isEmailTaken(String email);

    /** Change password for a user */
    void changePassword(String username, ChangePasswordDTO changePasswordDTO);
}
