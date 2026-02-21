/**
 * =============================================================================
 * JWTAUTHENTICATIONFILTER.JAVA - JWT Authentication Filter
 * =============================================================================
 * 
 * This filter intercepts every HTTP request to:
 * 1. Extract the JWT token from the Authorization header
 * 2. Validate the token
 * 3. Load user details from the database
 * 4. Set up Spring Security authentication context
 * 
 * Filter Chain Position:
 * Request → JwtAuthenticationFilter → ... → Controller
 * 
 * The filter runs before any controller method is executed.
 * If the token is valid, the user is authenticated for that request.
 * 
 * Authorization Header Format:
 * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
 * 
 * This is a "stateless" authentication mechanism:
 * - No session stored on server
 * - Each request is authenticated independently
 * - Token contains all necessary information
 */
package com.taskmanager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter
 * Extends OncePerRequestFilter to ensure it runs once per request
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Logger for debugging
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    /**
     * JWT Token Provider for token operations
     */
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * UserDetailsService for loading user from database
     */
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * Main filter method - runs for every HTTP request
     * 
     * @param request HTTP request object
     * @param response HTTP response object
     * @param filterChain Chain of filters to continue processing
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // Step 1: Extract JWT token from request
            String jwt = getJwtFromRequest(request);

            // Step 2: Validate token and set authentication
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                
                // Step 3: Extract username from token
                String username = jwtTokenProvider.getUsernameFromToken(jwt);
                
                // Log for debugging
                logger.debug("JWT Token valid for user: {}", username);

                // Step 4: Load user details from database
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // Step 5: Create authentication object
                // UsernamePasswordAuthenticationToken is Spring's standard authentication token
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,                    // Principal (user)
                                null,                           // Credentials (not needed, already authenticated)
                                userDetails.getAuthorities()    // User's roles/authorities
                        );

                // Add request details to authentication
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Step 6: Set authentication in Security Context
                // This makes the user "logged in" for this request
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                logger.debug("User {} authenticated successfully", username);
            }
        } catch (Exception ex) {
            // Log but don't throw - let the request continue
            // SecurityContext won't be set, so user won't be authenticated
            logger.error("Could not set user authentication in security context", ex);
        }

        // Continue the filter chain
        // Even if authentication fails, we continue (controller will handle unauthorized)
        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from the Authorization header
     * 
     * @param request HTTP request
     * @return JWT token string or null if not found
     * 
     * Expected header format: "Authorization: Bearer <token>"
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        // Get the Authorization header
        String bearerToken = request.getHeader("Authorization");

        // Check if header exists and starts with "Bearer "
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            // Extract the token (everything after "Bearer ")
            return bearerToken.substring(7);
        }

        return null;
    }
}
