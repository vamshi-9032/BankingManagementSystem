package com.banking.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Data Transfer Object for User Registration form.
 * Contains Bean Validation annotations for all fields.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterDTO {

    /** Full name of the user */
    @NotBlank(message = "Full name is required")
    @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
    private String fullName;

    /** Unique username for login */
    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 30, message = "Username must be between 4 and 30 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    private String username;

    /** Email address */
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    /** 10-digit mobile number */
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Please enter a valid 10-digit Indian mobile number")
    private String mobile;

    /** Password (will be encoded before storage) */
    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String password;

    /** Confirm password (validated manually in service) */
    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;
}
