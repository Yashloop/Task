/**
 * =============================================================================
 * USERDETAILSSERVICEIMPL.JAVA - Custom UserDetailsService Implementation
 * =============================================================================
 * 
 * This class implements Spring Security's UserDetailsService interface.
 * It's responsible for loading user data from the database during authentication.
 * 
 * Spring Security uses this service to:
 * 1. Load user by username during login
 * 2. Verify user exists in the database
 * 3. Get user's roles/authorities
 * 
 * The loaded UserDetails is used by Spring Security to:
 * - Compare passwords during login
 * - Set up the security context
 * - Check authorities for protected endpoints
 * 
 * Since our User entity already implements UserDetails, we can return it directly.
 */
package com.taskmanager.security;

import com.taskmanager.entity.User;
import com.taskmanager.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Custom implementation of Spring Security's UserDetailsService
 * Loads user data from MySQL database
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    // Logger for debugging
    private static final Logger logger = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    /**
     * User repository for database operations
     */
    @Autowired
    private UserRepository userRepository;

    /**
     * Load user by username for Spring Security
     * 
     * @param username Username to search for
     * @return UserDetails object (our User entity implements this)
     * @throws UsernameNotFoundException if user not found
     * 
     * This method is called by Spring Security during:
     * 1. Login authentication
     * 2. JWT token validation (loading user from token's username)
     */
    @Override
    @Transactional(readOnly = true)  // Read-only transaction for better performance
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.debug("Loading user by username: {}", username);

        // Find user in database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.error("User not found with username: {}", username);
                    return new UsernameNotFoundException(
                            "User not found with username: " + username
                    );
                });

        logger.debug("User found: {} with roles: {}", user.getUsername(), user.getRoles());

        // Return the User entity (it implements UserDetails)
        return user;
    }

    /**
     * Load user by ID
     * Useful for scenarios where you have the user ID instead of username
     * 
     * @param id User ID
     * @return UserDetails object
     * @throws UsernameNotFoundException if user not found
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long id) throws UsernameNotFoundException {
        logger.debug("Loading user by ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("User not found with ID: {}", id);
                    return new UsernameNotFoundException(
                            "User not found with ID: " + id
                    );
                });

        return user;
    }
}
