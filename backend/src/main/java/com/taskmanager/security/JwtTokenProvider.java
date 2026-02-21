/**
 * =============================================================================
 * JWTTOKENPROVIDER.JAVA - JWT Token Utility Class
 * =============================================================================
 * 
 * This class handles all JWT (JSON Web Token) operations:
 * - Generate JWT tokens upon successful login
 * - Validate JWT tokens from incoming requests
 * - Extract user information from JWT tokens
 * 
 * JWT Structure:
 * - Header: {"alg": "HS256", "typ": "JWT"}
 * - Payload: {"sub": "username", "iat": 1234567890, "exp": 1234654290}
 * - Signature: HMACSHA256(base64UrlEncode(header) + "." + base64UrlEncode(payload), secret)
 * 
 * Security Configuration (from application.properties):
 * - app.jwt.secret: Secret key for signing tokens
 * - app.jwt.expiration: Token validity period in milliseconds
 * 
 * Token Flow:
 * 1. User logs in with username/password
 * 2. Server validates credentials
 * 3. Server generates JWT token using this class
 * 4. Client stores token and sends it in Authorization header
 * 5. Server validates token on each request using this class
 */
package com.taskmanager.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT Token Provider - Generates and validates JWT tokens
 */
@Component
public class JwtTokenProvider {

    // Logger for debugging and error tracking
    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);

    /**
     * Secret key for signing JWT tokens
     * Loaded from application.properties: app.jwt.secret
     * IMPORTANT: Use a long, random string in production!
     */
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    /**
     * Token expiration time in milliseconds
     * Loaded from application.properties: app.jwt.expiration
     * Default: 24 hours (86400000 ms)
     */
    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Generate a JWT token for an authenticated user
     * 
     * @param authentication Spring Security authentication object
     * @return JWT token string
     * 
     * The token contains:
     * - Subject (sub): Username
     * - Issued At (iat): Current timestamp
     * - Expiration (exp): Current time + expiration period
     */
    public String generateToken(Authentication authentication) {
        // Get the UserDetails from the authentication object
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();

        // Current time for token timestamps
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        // Build and sign the JWT token
        return Jwts.builder()
                .subject(userPrincipal.getUsername())  // Set the username as subject
                .issuedAt(now)                          // Token creation time
                .expiration(expiryDate)                 // Token expiry time
                .signWith(getSigningKey())              // Sign with secret key
                .compact();                             // Build the token string
    }

    /**
     * Generate a JWT token directly from username
     * Useful when you don't have an Authentication object
     * 
     * @param username Username to embed in token
     * @return JWT token string
     */
    public String generateTokenFromUsername(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extract username from a JWT token
     * 
     * @param token JWT token string
     * @return Username embedded in the token
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())  // Verify signature
                .build()
                .parseSignedClaims(token)      // Parse the token
                .getPayload();                 // Get the payload (claims)

        return claims.getSubject();            // Return the subject (username)
    }

    /**
     * Validate a JWT token
     * Checks if the token is properly signed and not expired
     * 
     * @param token JWT token string
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            // Parse and verify the token
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (MalformedJwtException ex) {
            // Token format is invalid
            logger.error("Invalid JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            // Token has expired
            logger.error("Expired JWT token: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            // Token type is not supported
            logger.error("Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            // Token string is empty or null
            logger.error("JWT claims string is empty: {}", ex.getMessage());
        } catch (SecurityException ex) {
            // Signature validation failed
            logger.error("JWT signature validation failed: {}", ex.getMessage());
        }
        return false;
    }

    /**
     * Get the signing key from the secret string
     * Converts the base64-encoded secret to a SecretKey object
     * 
     * @return SecretKey for signing/verifying tokens
     */
    private SecretKey getSigningKey() {
        // For simple secrets, we can use it directly
        // For base64-encoded secrets: byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        byte[] keyBytes = jwtSecret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
