package com.banking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * User entity representing a bank customer.
 * Stores registration details, account info, and status.
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Auto-generated unique Customer ID (e.g., CUST000001) */
    @Column(name = "customer_id", unique = true)
    private String customerId;

    /** Auto-generated unique 10-digit Account Number */
    @Column(name = "account_number", unique = true)
    private String accountNumber;

    /** User's full name */
    @Column(name = "full_name", nullable = false)
    private String fullName;

    /** Unique username for login */
    @Column(name = "username", unique = true, nullable = false)
    private String username;

    /** User email address */
    @Column(name = "email", unique = true, nullable = false)
    private String email;

    /** 10-digit mobile number */
    @Column(name = "mobile", nullable = false)
    private String mobile;

    /** BCrypt-encoded password */
    @Column(name = "password", nullable = false)
    private String password;

    /** Current account balance */
    @Column(name = "balance", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    /**
     * Account status:
     * PENDING - awaiting admin approval
     * ACTIVE  - approved and can login
     * REJECTED - rejected by admin
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private UserStatus status = UserStatus.PENDING;

    /**
     * Spring Security role:
     * ROLE_USER  - regular bank customer
     * ROLE_ADMIN - administrator
     */
    @Column(name = "role", nullable = false)
    @Builder.Default
    private String role = "ROLE_USER";

    /** Timestamp when the user registered */
    @Column(name = "created_date")
    private LocalDateTime createdDate;

    /** Set creation date before persisting */
    @PrePersist
    protected void onCreate() {
        this.createdDate = LocalDateTime.now();
    }

    /** Enum for account status */
    public enum UserStatus {
        PENDING, ACTIVE, REJECTED
    }
}
