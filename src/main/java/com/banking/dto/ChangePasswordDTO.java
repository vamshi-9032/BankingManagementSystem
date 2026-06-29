package com.banking.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO for Change Password form.
 * Validates all three password fields.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChangePasswordDTO {

    /** Current (old) password for verification */
    @NotBlank(message = "Current password is required")
    private String oldPassword;

    /** New password */
    @NotBlank(message = "New password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String newPassword;

    /** Confirm new password */
    @NotBlank(message = "Please confirm your new password")
    private String confirmPassword;
}
