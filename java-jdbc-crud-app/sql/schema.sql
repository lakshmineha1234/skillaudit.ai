-- Run this once against your MySQL server to create the database and table.
-- Example: mysql -u root -p < sql\schema.sql

CREATE DATABASE IF NOT EXISTS skillaudit_crud;
USE skillaudit_crud;

CREATE TABLE IF NOT EXISTS employee (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  NOT NULL UNIQUE,
    department VARCHAR(100)  NOT NULL,
    salary     DECIMAL(10,2) NOT NULL
);
