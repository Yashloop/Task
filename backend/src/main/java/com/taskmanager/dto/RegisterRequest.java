/**
 * =============================================================================
 * REGISTERREQUEST.JAVA - Registration Request DTO
 * =============================================================================
 * 
 * This DTO captures user registration data from the frontend.
 * It includes validation rules that are checked before processing.
 * 
 * Validation Rules:
 * - Username: Required, 3-50 characters
 * - Email: Required, valid email format
 * - Password: Required, minimum 6 characters
 * 
 * JSON Request Example:
 * {
 *   "username": "john_doe",
 *   "email": "john@example.com",
 *   "password": "secretPassword123"
 * }
 * 
 * The password will be hashed using BCrypt before storing in the database.
 */
package com.taskmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user registration request payload
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    /**
     * Desired username for the new account
     * Must be unique in the system
     * Length: 3-50 characters
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    /**
     * User's email address
     * Must be unique and valid email format
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    /**
     * Password for the new account
     * Minimum 6 characters required
     * Will be hashed with BCrypt before storing
     */
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}
