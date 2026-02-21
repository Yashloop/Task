/**
 * =============================================================================
 * AUTHCONTROLLER.JAVA - Authentication REST Controller
 * =============================================================================
 * 
 * This controller handles all authentication-related HTTP endpoints:
 * - POST /api/auth/register - Register a new user
 * - POST /api/auth/login - Authenticate and get JWT token
 * 
 * All endpoints in this controller are PUBLIC (no authentication required).
 * This is configured in SecurityConfig.java.
 * 
 * Request/Response Examples:
 * 
 * Register:
 * POST /api/auth/register
 * Request: {"username": "john", "email": "john@example.com", "password": "secret123"}
 * Response: {"message": "User registered successfully!"}
 * 
 * Login:
 * POST /api/auth/login
 * Request: {"username": "john", "password": "secret123"}
 * Response: {"token": "eyJ...", "type": "Bearer", "username": "john", ...}
 */
package com.taskmanager.controller;

import com.taskmanager.dto.LoginRequest;
import com.taskmanager.dto.LoginResponse;
import com.taskmanager.dto.MessageResponse;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication endpoints
 * Base path: /api/auth
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)  // Allow cross-origin requests
public class AuthController {

    // Logger for tracking requests
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    /**
     * Register a new user
     * 
     * @param request Registration data (username, email, password)
     * @return Success message or error
     * 
     * HTTP Method: POST
     * URL: /api/auth/register
     * Request Body: RegisterRequest JSON
     * Response: MessageResponse JSON
     * 
     * Success: 201 Created
     * Failure: 400 Bad Request (validation error or duplicate user)
     */
    @PostMapping("/register")
    public ResponseEntity<MessageResponse> registerUser(
            @Valid @RequestBody RegisterRequest request) {
        
        logger.info("Registration request received for username: {}", request.getUsername());

        // Register the user (throws exception if username/email exists)
        authService.registerUser(request);

        // Return success message
        return new ResponseEntity<>(
                MessageResponse.success("User registered successfully!"),
                HttpStatus.CREATED
        );
    }

    /**
     * Authenticate user and return JWT token
     * 
     * @param request Login credentials (username, password)
     * @return JWT token and user info
     * 
     * HTTP Method: POST
     * URL: /api/auth/login
     * Request Body: LoginRequest JSON
     * Response: LoginResponse JSON (contains JWT token)
     * 
     * Success: 200 OK with JWT token
     * Failure: 401 Unauthorized (invalid credentials)
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticateUser(
            @Valid @RequestBody LoginRequest request) {
        
        logger.info("Login request received for username: {}", request.getUsername());

        // Authenticate user and generate token
        LoginResponse response = authService.authenticateUser(request);

        logger.info("User logged in successfully: {}", request.getUsername());
        return ResponseEntity.ok(response);
    }

    /**
     * Validate JWT token endpoint (optional)
     * Can be used by frontend to check if token is still valid
     * 
     * @return Success message if token is valid
     * 
     * HTTP Method: GET
     * URL: /api/auth/validate
     * Headers: Authorization: Bearer <token>
     * 
     * Success: 200 OK (token is valid)
     * Failure: 401 Unauthorized (token invalid/expired)
     */
    @GetMapping("/validate")
    public ResponseEntity<MessageResponse> validateToken() {
        // If this endpoint is reached, the token is valid
        // (JwtAuthenticationFilter already validated it)
        return ResponseEntity.ok(MessageResponse.success("Token is valid"));
    }
}
