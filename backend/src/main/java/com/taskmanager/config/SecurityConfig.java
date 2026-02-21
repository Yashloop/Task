/**
 * =============================================================================
 * SECURITYCONFIG.JAVA - Spring Security Configuration
 * =============================================================================
 * 
 * This class configures Spring Security for the application.
 * It defines:
 * - Which endpoints are public (no authentication required)
 * - Which endpoints are protected (require JWT token)
 * - How authentication is handled
 * - Password encoding mechanism
 * - CORS and CSRF settings
 * 
 * Security Configuration Summary:
 * - /api/auth/** - Public (login, register)
 * - /api/tasks/** - Protected (requires valid JWT)
 * - All other endpoints - Protected
 * 
 * Authentication Flow:
 * 1. User sends credentials to /api/auth/login
 * 2. Server validates and returns JWT token
 * 3. User includes token in Authorization header
 * 4. JwtAuthenticationFilter validates token on each request
 * 5. If valid, user can access protected endpoints
 */
package com.taskmanager.config;

import com.taskmanager.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security Configuration Class
 */
@Configuration
@EnableWebSecurity  // Enable Spring Security
@EnableMethodSecurity  // Enable method-level security (@PreAuthorize, etc.)
public class SecurityConfig {

    /**
     * Custom UserDetailsService for loading users from database
     */
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * JWT Authentication Filter
     */
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Password Encoder Bean
     * BCrypt is a strong hashing algorithm with built-in salt
     * 
     * @return BCryptPasswordEncoder instance
     * 
     * Usage:
     * String hashed = passwordEncoder.encode("plainPassword");
     * boolean matches = passwordEncoder.matches("plainPassword", hashed);
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Authentication Provider Bean
     * Configures how authentication is performed
     * 
     * @return DaoAuthenticationProvider configured with our UserDetailsService
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        
        // Set the UserDetailsService for loading users
        authProvider.setUserDetailsService(userDetailsService);
        
        // Set the password encoder for comparing passwords
        authProvider.setPasswordEncoder(passwordEncoder());
        
        return authProvider;
    }

    /**
     * Authentication Manager Bean
     * Used for authenticating users in the login process
     * 
     * @param authConfig Authentication configuration
     * @return AuthenticationManager instance
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) 
            throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Security Filter Chain Bean
     * Main security configuration that defines security rules
     * 
     * @param http HttpSecurity builder
     * @return Configured SecurityFilterChain
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // =========================================================
            // CSRF Configuration
            // Disable CSRF for stateless REST API
            // CSRF protection is mainly for browser-based form submissions
            // =========================================================
            .csrf(csrf -> csrf.disable())

            // =========================================================
            // CORS Configuration
            // Enable CORS (configured in CorsConfig.java)
            // =========================================================
            .cors(cors -> cors.configure(http))

            // =========================================================
            // Session Management
            // STATELESS: No session created, each request authenticated independently
            // This is required for JWT-based authentication
            // =========================================================
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // =========================================================
            // URL Authorization Rules
            // Define which endpoints require authentication
            // =========================================================
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - no authentication required
                .requestMatchers("/api/auth/**").permitAll()
                
                // Error endpoints - allow access
                .requestMatchers("/error").permitAll()
                
                // Health check endpoint (if needed)
                .requestMatchers("/actuator/health").permitAll()
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )

            // =========================================================
            // Authentication Provider
            // Set our custom authentication provider
            // =========================================================
            .authenticationProvider(authenticationProvider())

            // =========================================================
            // JWT Filter
            // Add our JWT filter before the standard authentication filter
            // This allows JWT to authenticate users before other mechanisms
            // =========================================================
            .addFilterBefore(
                jwtAuthenticationFilter, 
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
