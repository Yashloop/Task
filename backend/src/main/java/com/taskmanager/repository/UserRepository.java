/**
 * =============================================================================
 * USERREPOSITORY.JAVA - User Data Access Layer
 * =============================================================================
 * 
 * This interface provides database operations for User entities.
 * Extends JpaRepository which provides standard CRUD operations:
 * - save(): Create or update a user
 * - findById(): Find user by ID
 * - findAll(): Get all users
 * - delete(): Delete a user
 * - count(): Count total users
 * 
 * Custom query methods:
 * - findByUsername(): Find user by username (for login)
 * - findByEmail(): Find user by email
 * - existsByUsername(): Check if username exists (for registration)
 * - existsByEmail(): Check if email exists (for registration)
 * 
 * Spring Data JPA automatically implements these methods based on naming conventions.
 * No manual SQL queries needed!
 */
package com.taskmanager.repository;

import com.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for User entity database operations
 * Spring Data JPA generates the implementation at runtime
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their username
     * Used during login and authentication
     * 
     * @param username The username to search for
     * @return Optional containing the User if found, empty otherwise
     * 
     * Example: findByUsername("john_doe")
     * SQL: SELECT * FROM users WHERE username = 'john_doe'
     */
    Optional<User> findByUsername(String username);

    /**
     * Find a user by their email address
     * 
     * @param email The email to search for
     * @return Optional containing the User if found, empty otherwise
     * 
     * Example: findByEmail("john@example.com")
     * SQL: SELECT * FROM users WHERE email = 'john@example.com'
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a username already exists in the database
     * Used during registration to prevent duplicate usernames
     * 
     * @param username The username to check
     * @return true if the username exists, false otherwise
     * 
     * Example: existsByUsername("john_doe")
     * SQL: SELECT COUNT(*) > 0 FROM users WHERE username = 'john_doe'
     */
    Boolean existsByUsername(String username);

    /**
     * Check if an email already exists in the database
     * Used during registration to prevent duplicate emails
     * 
     * @param email The email to check
     * @return true if the email exists, false otherwise
     * 
     * Example: existsByEmail("john@example.com")
     * SQL: SELECT COUNT(*) > 0 FROM users WHERE email = 'john@example.com'
     */
    Boolean existsByEmail(String email);
}
