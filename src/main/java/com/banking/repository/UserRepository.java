package com.banking.repository;

import com.banking.entity.User;
import com.banking.entity.User.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity.
 * Provides CRUD operations and custom queries via Spring Data JPA.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Find user by username (for login) */
    Optional<User> findByUsername(String username);

    /** Find user by email */
    Optional<User> findByEmail(String email);

    /** Find user by 10-digit account number */
    Optional<User> findByAccountNumber(String accountNumber);

    /** Check if username already exists */
    boolean existsByUsername(String username);

    /** Check if email already exists */
    boolean existsByEmail(String email);

    /** Get all users with a specific status */
    List<User> findByStatus(UserStatus status);

    /** Get paginated users by status */
    Page<User> findByStatus(UserStatus status, Pageable pageable);

    /** Search users by name, username, email, or account number */
    @Query("SELECT u FROM User u WHERE u.role = 'ROLE_USER' AND " +
           "(LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "u.accountNumber LIKE CONCAT('%', :keyword, '%'))")
    List<User> searchUsers(@Param("keyword") String keyword);

    /** Get all non-admin users with pagination */
    Page<User> findByRole(String role, Pageable pageable);

    /** Count users by status */
    long countByStatus(UserStatus status);
}
