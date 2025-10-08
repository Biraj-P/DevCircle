package com.devcircle.security;

import com.devcircle.entity.User;
import com.devcircle.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Custom UserDetailsService implementation for Spring Security.
 * 
 * This service is responsible for loading user details during authentication.
 * It integrates with our User entity and repository to provide Spring Security
 * with the necessary user information for authentication and authorization.
 * 
 * Features:
 * - Loads users by username or email for flexible login
 * - Returns UserPrincipal objects that implement UserDetails
 * - Handles user not found scenarios appropriately
 * - Supports transactional operations for database access
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Loads a user by username for Spring Security authentication.
     * 
     * This method supports loading users by either username or email address,
     * providing flexibility in how users can authenticate.
     * 
     * @param usernameOrEmail The username or email to look up
     * @return UserDetails implementation containing user information
     * @throws UsernameNotFoundException if the user is not found or inactive
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        log.debug("Loading user by username/email: {}", usernameOrEmail);

        // First try to find by username
        User user = userRepository.findByUsername(usernameOrEmail)
                .orElse(null);

        // If not found by username, try by email
        if (user == null) {
            user = userRepository.findByEmail(usernameOrEmail)
                    .orElse(null);
        }

        // If still not found, throw exception
        if (user == null) {
            log.warn("User not found with username/email: {}", usernameOrEmail);
            throw new UsernameNotFoundException("User not found with username or email: " + usernameOrEmail);
        }

        // Check if user is active
        if (!user.getIsActive()) {
            log.warn("Inactive user attempted login: {}", usernameOrEmail);
            throw new UsernameNotFoundException("User account is inactive: " + usernameOrEmail);
        }

        log.debug("Successfully loaded user: {} (ID: {})", user.getUsername(), user.getId());
        return UserPrincipal.create(user);
    }

    /**
     * Loads a user by ID for JWT token validation.
     * 
     * This method is used when validating JWT tokens that contain the user ID.
     * It's more efficient than loading by username when we already have the ID.
     * 
     * @param userId The user ID to look up
     * @return UserDetails implementation containing user information
     * @throws UsernameNotFoundException if the user is not found or inactive
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long userId) throws UsernameNotFoundException {
        log.debug("Loading user by ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", userId);
                    return new UsernameNotFoundException("User not found with ID: " + userId);
                });

        // Check if user is active
        if (!user.getIsActive()) {
            log.warn("Inactive user loaded by ID: {}", userId);
            throw new UsernameNotFoundException("User account is inactive: " + userId);
        }

        log.debug("Successfully loaded user by ID: {} (username: {})", userId, user.getUsername());
        return UserPrincipal.create(user);
    }
}