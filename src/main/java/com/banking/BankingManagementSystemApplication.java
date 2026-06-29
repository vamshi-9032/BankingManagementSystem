package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Banking Management System.
 * This application provides full banking operations with admin and user roles.
 */
@SpringBootApplication
public class BankingManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingManagementSystemApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  Banking Management System Started!");
        System.out.println("  URL: http://localhost:8080");
        System.out.println("  Admin Login: admin / admin123");
        System.out.println("==============================================");
    }
}
