package com.banking.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

/**
 * DTO for Money Transfer between accounts.
 * Validates receiver account number and transfer amount.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferDTO {

    /** Receiver's 10-digit account number */
    @NotBlank(message = "Receiver account number is required")
    @Pattern(regexp = "^\\d{10}$", message = "Account number must be exactly 10 digits")
    private String receiverAccountNumber;

    /** Amount to transfer */
    @NotNull(message = "Transfer amount is required")
    @DecimalMin(value = "1.00", message = "Transfer amount must be at least ₹1")
    @DecimalMax(value = "1000000.00", message = "Transfer amount cannot exceed ₹10,00,000 per transaction")
    private BigDecimal amount;

    /** Optional description/remark */
    @Size(max = 255, message = "Description cannot exceed 255 characters")
    private String description;
}
