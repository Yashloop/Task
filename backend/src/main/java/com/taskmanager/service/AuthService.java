/**
 * =============================================================================
 * AUTHSERVICE.JAVA - Authentication Service
 * =============================================================================
 * 
 * This service handles all authentication business logic:
 * - User registration
 * - User login
 * - JWT token generation
 * 
 * It acts as a bridge between the controller and repository layers,
 * implementing business rules and validation.
 * 
 * Security:
 * - Passwords are hashed using BCrypt before storing
 * - JWT tokens are generated using JwtTokenProvider
 * - Duplicate username/email checks during registration
 * 
 * Transaction Management:
 * - @Transactional ensures data consistency
 * - If any operation fails, the entire transaction is rolled back
 */
package com.taskmanager.service;

import com.taskmanager.dto.LoginRequest;
import com.taskmanager.dto.LoginResponse;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.entity.User;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * Service class for authentication operations
 */
@Service
public class AuthService {

    // Logger for debugging and tracking
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * Register a new user
     * 
     * @param request Registration request containing username, email, password
     * @return Created User entity (without password in response)
     * @throws RuntimeException if username or email already exists
     * 
     * Process:
     * 1. Check if username already exists
     * 2. Check if email already exists
     * 3. Hash the password with BCrypt
     * 4. Create User entity
     * 5. Save to database
     */
    @Transactional
    public User registerUser(RegisterRequest request) {
        logger.info("Registering new user: {}", request.getUsername());

        // Check if username is already taken
        if (userRepository.existsByUsername(request.getUsername())) {
            logger.warn("Registration failed: Username {} already exists", request.getUsername());
            throw new RuntimeException("Username is already taken!");
        }

        // Check if email is already registered
        if (userRepository.existsByEmail(request.getEmail())) {
            logger.warn("Registration failed: Email {} already exists", request.getEmail());
            throw new RuntimeException("Email is already in use!");
        }

        // Create new user entity
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))  // Hash password
                .roles("ROLE_USER")  // Default role
                .build();

        // Save user to database
        User savedUser = userRepository.save(user);
        logger.info("User registered successfully: {}", savedUser.getUsername());

        return savedUser;
    }

    /**
     * Authenticate user and generate JWT token
     * 
     * @param request Login request containing username and password
     * @return LoginResponse containing JWT token and user info
     * @throws AuthenticationException if credentials are invalid
     * 
     * Process:
     * 1. Authenticate using Spring Security's AuthenticationManager
     * 2. If successful, set authentication in SecurityContext
     * 3. Generate JWT token
     * 4. Build and return response with token and user info
     */
    @Transactional(readOnly = true)
    public LoginResponse authenticateUser(LoginRequest request) {
        logger.info("Authenticating user: {}", request.getUsername());

        // Create authentication token with credentials
        UsernamePasswordAuthenticationToken authToken = 
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                );

        // Authenticate using AuthenticationManager
        // This will use UserDetailsService to load user and compare passwords
        // Throws AuthenticationException if credentials are invalid
        Authentication authentication = authenticationManager.authenticate(authToken);

        // Set authentication in security context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate JWT token
        String jwt = jwtTokenProvider.generateToken(authentication);

        // Get user details for response
        User user = (User) authentication.getPrincipal();

        // Parse roles from user
        List<String> roles = Arrays.asList(user.getRoles().split(","));

        logger.info("User authenticated successfully: {}", user.getUsername());

        // Build and return response
        return LoginResponse.builder()
                .token(jwt)
                .type("Bearer")
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(roles)
                .build();
    }

    /**
     * Get the currently authenticated user
     * 
     * @return User entity of the current user
     * @throws RuntimeException if no user is authenticated
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("No authenticated user found");
        }

        return (User) authentication.getPrincipal();
    }
}
