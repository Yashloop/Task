/**
 * =============================================================================
 * LOGINRESPONSE.JAVA - Login Response DTO
 * =============================================================================
 * 
 * This DTO represents the response sent to the frontend after successful login.
 * It contains the JWT token and user information.
 * 
 * The frontend will:
 * 1. Store the JWT token in localStorage
 * 2. Include the token in the Authorization header of subsequent requests
 * 3. Display user information in the UI
 * 
 * JSON Response Example:
 * {
 *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
 *   "type": "Bearer",
 *   "username": "john_doe",
 *   "email": "john@example.com",
 *   "roles": ["ROLE_USER"]
 * }
 * 
 * Security Note:
 * - Never include sensitive information like passwords in responses
 * - The token should be treated as a secret by the frontend
 */
package com.taskmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO for login response containing JWT token and user info
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /**
     * JWT access token
     * Used for authenticating subsequent API requests
     * Format: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIi...
     */
    private String token;

    /**
     * Token type
     * Always "Bearer" for JWT tokens
     * Frontend should use: "Authorization: Bearer <token>"
     */
    @Builder.Default
    private String type = "Bearer";

    /**
     * Username of the authenticated user
     * Used for display purposes in the UI
     */
    private String username;

    /**
     * Email of the authenticated user
     * Used for display purposes in the UI
     */
    private String email;

    /**
     * List of roles assigned to the user
     * Example: ["ROLE_USER"] or ["ROLE_USER", "ROLE_ADMIN"]
     * Used for frontend authorization (showing/hiding features)
     */
    private List<String> roles;
}
