/**
 * =============================================================================
 * LOGINREQUEST.JAVA - Login Request DTO
 * =============================================================================
 * 
 * This DTO (Data Transfer Object) captures login request data from the frontend.
 * It's used to transfer login credentials from the HTTP request body to the
 * authentication controller.
 * 
 * DTOs serve several purposes:
 * 1. Separate API contract from entity structure
 * 2. Only expose necessary fields (not all entity fields)
 * 3. Input validation at the API level
 * 4. Prevent over-posting attacks
 * 
 * JSON Request Example:
 * {
 *   "username": "john_doe",
 *   "password": "secretPassword123"
 * }
 */
package com.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for login request payload
 */
@Data  // Lombok: Generates getters, setters, toString, equals, hashCode
@Builder  // Lombok: Enables builder pattern
@NoArgsConstructor  // Lombok: Generates no-args constructor (required for JSON deserialization)
@AllArgsConstructor  // Lombok: Generates all-args constructor
public class LoginRequest {

    /**
     * Username for authentication
     * Cannot be null or blank
     */
    @NotBlank(message = "Username is required")
    private String username;

    /**
     * Password for authentication
     * Cannot be null or blank
     * Note: This is the plain text password that will be verified against
     * the BCrypt hash stored in the database
     */
    @NotBlank(message = "Password is required")
    private String password;
}
