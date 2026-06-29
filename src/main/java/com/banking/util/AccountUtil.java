package com.banking.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Utility class for generating unique Account Numbers and Customer IDs.
 * Account Numbers: 10-digit numeric string
 * Customer IDs: Format CUST + 6-digit zero-padded sequence
 */
public class AccountUtil {

    private static final AtomicLong customerCounter = new AtomicLong(1);
    private static final Random random = new Random();

    private AccountUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Generates a unique 10-digit account number.
     * Format: timestamp-based prefix + random suffix to ensure uniqueness.
     *
     * @return 10-digit account number as String
     */
    public static String generateAccountNumber() {
        // Use current timestamp millis (last 7 digits) + 3 random digits
        String timestamp = String.valueOf(System.currentTimeMillis());
        String prefix = timestamp.substring(timestamp.length() - 7);
        String suffix = String.format("%03d", random.nextInt(1000));
        return prefix + suffix;
    }

    /**
     * Generates a Customer ID in the format: CUST + 6-digit zero-padded number.
     * Example: CUST000001, CUST000002, ...
     *
     * @param sequence sequential number for this customer
     * @return Customer ID string
     */
    public static String generateCustomerId(long sequence) {
        return String.format("CUST%06d", sequence);
    }

    /**
     * Gets the next customer counter value (thread-safe).
     *
     * @return next sequential value
     */
    public static long getNextCustomerSequence() {
        return customerCounter.getAndIncrement();
    }

    /**
     * Formats a LocalDateTime for display in statements.
     *
     * @param dateTime the date-time to format
     * @return formatted string like "27 Jun 2025, 02:30 PM"
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "N/A";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        return dateTime.format(formatter);
    }
}
