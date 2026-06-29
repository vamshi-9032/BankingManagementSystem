-- ============================================================
-- Banking Management System - Database Setup Scripts
-- Run these in MySQL Workbench or MySQL CLI
-- ============================================================

-- Step 1: Create the database
CREATE DATABASE IF NOT EXISTS bankdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bankdb;

-- ============================================================
-- Note: Tables are auto-created by Hibernate (ddl-auto=update)
-- The scripts below are for reference and manual setup
-- ============================================================

-- Step 2: View all tables after running the application
-- SHOW TABLES;

-- ============================================================
-- Sample Data - Insert AFTER running the application once
-- (The admin is hardcoded in SecurityConfig, not in DB)
-- ============================================================

-- Step 3: You can verify the auto-created schema
-- DESCRIBE users;
-- DESCRIBE transactions;

-- Step 4: Check all registered users
-- SELECT id, customer_id, account_number, full_name, username, email, status, balance, created_date FROM users;

-- Step 5: Check all transactions
-- SELECT * FROM transactions ORDER BY date_time DESC;

-- ============================================================
-- Useful Admin Queries
-- ============================================================

-- Count users by status
-- SELECT status, COUNT(*) as count FROM users GROUP BY status;

-- View active users with their balances
-- SELECT full_name, account_number, customer_id, balance, email, created_date
-- FROM users
-- WHERE status = 'ACTIVE'
-- ORDER BY created_date DESC;

-- View latest 20 transactions
-- SELECT t.account_number, u.full_name, t.transaction_type, t.amount,
--        t.balance_after_transaction, t.description, t.date_time
-- FROM transactions t
-- JOIN users u ON u.account_number = t.account_number
-- ORDER BY t.date_time DESC
-- LIMIT 20;

-- ============================================================
-- Reset all user data (for testing purposes only!)
-- ============================================================
-- DELETE FROM transactions;
-- DELETE FROM users;
-- ALTER TABLE users AUTO_INCREMENT = 1;
-- ALTER TABLE transactions AUTO_INCREMENT = 1;
