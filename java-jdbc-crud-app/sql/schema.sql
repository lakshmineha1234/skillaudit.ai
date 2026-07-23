-- Run this once against your MySQL server to create the database and table.
-- Example: mysql -u root -p < sql\schema.sql

CREATE DATABASE IF NOT EXISTS skillaudit_bank_jdbc;
USE skillaudit_bank_jdbc;

CREATE TABLE IF NOT EXISTS bank_account (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    account_holder_name VARCHAR(100)  NOT NULL,
    account_type        VARCHAR(20)   NOT NULL,
    balance             DECIMAL(12,2) NOT NULL
);
