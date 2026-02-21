-- =============================================================================
-- SCHEMA.SQL - Database Schema for Task Manager Application
-- =============================================================================
-- 
-- This SQL script creates the necessary database and tables for the 
-- Task Manager application. Run this script in MySQL before starting
-- the Spring Boot application.
-- 
-- Prerequisites:
-- - MySQL 8.0 or higher
-- - MySQL client or workbench
-- 
-- Usage:
-- mysql -u root -p < schema.sql
-- 
-- Or run in MySQL Workbench/client
-- =============================================================================

-- =============================================================================
-- DATABASE CREATION
-- =============================================================================

-- Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS taskmanager
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Use the database
USE taskmanager;

-- =============================================================================
-- USER TABLE
-- =============================================================================
-- Stores user account information
-- The password field stores BCrypt hashed passwords

CREATE TABLE IF NOT EXISTS users (
    -- Primary key
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Username (unique, used for login)
    username VARCHAR(50) NOT NULL UNIQUE,
    
    -- Email address (unique)
    email VARCHAR(100) NOT NULL UNIQUE,
    
    -- Password (BCrypt hashed)
    password VARCHAR(255) NOT NULL,
    
    -- User roles (comma-separated)
    -- Example: "ROLE_USER" or "ROLE_USER,ROLE_ADMIN"
    roles VARCHAR(255) NOT NULL DEFAULT 'ROLE_USER',
    
    -- Account creation timestamp
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Indexes for faster queries
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- TASK TABLE
-- =============================================================================
-- Stores task information
-- Each task belongs to a user (user_id foreign key)

CREATE TABLE IF NOT EXISTS tasks (
    -- Primary key
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Task title (required)
    title VARCHAR(100) NOT NULL,
    
    -- Task description (optional)
    description VARCHAR(500),
    
    -- Task status: TODO, IN_PROGRESS, DONE
    status VARCHAR(20) NOT NULL DEFAULT 'TODO',
    
    -- Task creation timestamp
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key to users table
    user_id BIGINT NOT NULL,
    
    -- Foreign key constraint
    CONSTRAINT fk_task_user 
        FOREIGN KEY (user_id) 
        REFERENCES users(id) 
        ON DELETE CASCADE,
    
    -- Indexes for faster queries
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- CREATE APPLICATION USER (Optional)
-- =============================================================================
-- Create a dedicated MySQL user for the application
-- This is more secure than using root

-- Create user (if not exists)
-- Note: Change the password 'taskpassword' to something more secure in production!
CREATE USER IF NOT EXISTS 'taskuser'@'localhost' IDENTIFIED BY 'taskpassword';

-- Grant privileges to the taskmanager database
GRANT ALL PRIVILEGES ON taskmanager.* TO 'taskuser'@'localhost';

-- Apply privilege changes
FLUSH PRIVILEGES;

-- =============================================================================
-- SAMPLE DATA (Optional - for testing)
-- =============================================================================
-- Uncomment the following section to insert sample data

/*
-- Insert a sample user (password: password123)
-- BCrypt hash for "password123"
INSERT INTO users (username, email, password, roles) VALUES
('demo', 'demo@example.com', '$2a$10$CwTycUXWue0Thq9StjUM0uW1jtj3G5v5rnU6Z0TnY6h6fN8GqwHjG', 'ROLE_USER');

-- Insert sample tasks for the demo user
INSERT INTO tasks (title, description, status, user_id) VALUES
('Complete project setup', 'Set up the development environment and install dependencies', 'DONE', 1),
('Design database schema', 'Create ERD and define table structures', 'DONE', 1),
('Implement user authentication', 'Add JWT-based authentication system', 'IN_PROGRESS', 1),
('Create REST API endpoints', 'Implement CRUD operations for tasks', 'IN_PROGRESS', 1),
('Build frontend UI', 'Create React components for the dashboard', 'TODO', 1),
('Add pagination', 'Implement server-side pagination for tasks', 'TODO', 1),
('Write unit tests', 'Add JUnit tests for service layer', 'TODO', 1),
('Deploy to production', 'Deploy application to cloud server', 'TODO', 1);
*/

-- =============================================================================
-- VERIFICATION QUERIES
-- =============================================================================
-- Run these queries to verify the setup

-- Show created tables
SHOW TABLES;

-- Describe users table
DESCRIBE users;

-- Describe tasks table
DESCRIBE tasks;

-- Show grants for taskuser
SHOW GRANTS FOR 'taskuser'@'localhost';
