package com.devcircle.service;

import com.devcircle.entity.User;
import com.devcircle.entity.UserRole;
import com.devcircle.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for User entity operations.
 * 
 * This service implements the business logic for user management,
 * following the Single Responsibility Principle by focusing solely
 * on user-related operations. It provides a clean interface between
 * the controller and repository layers.
 * 
 * Features:
 * - User registration and profile management
 * - User search and discovery
 * - Activity tracking and statistics
 * - Security and validation
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a new user account.
     * 
     * @param username The desired username
     * @param email The user's email address
     * @param password The user's password (will be encoded)
     * @param firstName The user's first name
     * @param lastName The user's last name
     * @return The created user entity
     * @throws IllegalArgumentException if username or email already exists
     */
    @Transactional
    public User createUser(String username, String email, String password, 
                          String firstName, String lastName) {
        log.info("Creating new user with username: {}", username);

        // Validate uniqueness
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }

        // Create and save user
        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .role(UserRole.USER)
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Successfully created user with ID: {}", savedUser.getId());
        
        return savedUser;
    }

    /**
     * Finds a user by ID.
     * 
     * @param id The user ID
     * @return Optional containing the user if found
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Finds a user by username.
     * 
     * @param username The username
     * @return Optional containing the user if found
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Finds a user by email.
     * 
     * @param email The email address
     * @return Optional containing the user if found
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Finds a user by username or email.
     * 
     * @param usernameOrEmail The username or email
     * @return Optional containing the user if found
     */
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail);
    }

    /**
     * Gets all active users with pagination.
     * 
     * @param pageable Pagination parameters
     * @return Page of active users
     */
    public Page<User> getActiveUsers(Pageable pageable) {
        return userRepository.findActiveUsers(pageable);
    }

    /**
     * Searches users by name or email.
     * 
     * @param searchTerm The search term
     * @param pageable Pagination parameters
     * @return Page of matching users
     */
    public Page<User> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.searchUsers(searchTerm, pageable);
    }

    /**
     * Updates a user's profile information including email.
     * 
     * @param userId The user ID
     * @param firstName The new first name
     * @param lastName The new last name
     * @param email The new email address
     * @return The updated user
     * @throws IllegalArgumentException if user not found or email already exists
     */
    @Transactional
    public User updateUserProfile(Long userId, String firstName, String lastName, String email) {
        log.info("Updating user profile for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // Check if email is being changed and if new email already exists
        if (email != null && !email.equals(user.getEmail())) {
            if (userRepository.existsByEmail(email)) {
                throw new IllegalArgumentException("Email already exists: " + email);
            }
        }

        // Update profile information
        if (firstName != null) {
            user.setFirstName(firstName);
        }
        if (lastName != null) {
            user.setLastName(lastName);
        }
        if (email != null) {
            user.setEmail(email);
        }
        
        User updatedUser = userRepository.save(user);
        log.info("Successfully updated user profile for user ID: {}", userId);
        
        return updatedUser;
    }

    /**
     * Updates a user's profile information (legacy method for internal use).
     * 
     * @param userId The user ID
     * @param firstName The new first name
     * @param lastName The new last name
     * @param profileImageUrl The new profile image URL
     * @return The updated user
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public User updateProfile(Long userId, String firstName, String lastName, String profileImageUrl) {
        log.info("Updating profile for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        user.updateProfile(firstName, lastName, profileImageUrl);
        
        User updatedUser = userRepository.save(user);
        log.info("Successfully updated profile for user ID: {}", userId);
        
        return updatedUser;
    }

    /**
     * Changes a user's password.
     * 
     * @param userId The user ID
     * @param currentPassword The current password for verification
     * @param newPassword The new password
     * @return true if password was changed successfully, false if current password is invalid
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public boolean changePassword(Long userId, String currentPassword, String newPassword) {
        log.info("Changing password for user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // Verify current password
        if (!user.validatePassword(currentPassword, passwordEncoder)) {
            log.warn("Invalid current password for user ID: {}", userId);
            return false;
        }

        user.updatePassword(newPassword, passwordEncoder);
        userRepository.save(user);
        
        log.info("Successfully changed password for user ID: {}", userId);
        return true;
    }

    /**
     * Updates a user's last login timestamp.
     * 
     * @param userId The user ID
     */
    @Transactional
    public void updateLastLogin(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.updateLastLogin();
            userRepository.save(user);
        }
    }

    /**
     * Deactivates a user account.
     * 
     * @param userId The user ID
     * @return true if user was deactivated, false if user not found
     */
    @Transactional
    public boolean deactivateUser(Long userId) {
        log.info("Deactivating user ID: {}", userId);

        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isEmpty()) {
            log.warn("User not found for deactivation: {}", userId);
            return false;
        }

        User user = userOptional.get();
        user.deactivate();
        userRepository.save(user);
        
        log.info("Successfully deactivated user ID: {}", userId);
        return true;
    }

    /**
     * Activates a user account.
     * 
     * @param userId The user ID
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public void activateUser(Long userId) {
        log.info("Activating user ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        user.activate();
        userRepository.save(user);
        
        log.info("Successfully activated user ID: {}", userId);
    }

    /**
     * Updates a user's role (admin operation).
     * 
     * @param userId The user ID
     * @param newRole The new role
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public void updateUserRole(Long userId, UserRole newRole) {
        log.info("Updating role for user ID: {} to {}", userId, newRole);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        user.setRole(newRole);
        userRepository.save(user);
        
        log.info("Successfully updated role for user ID: {} to {}", userId, newRole);
    }

    /**
     * Checks if a username is available.
     * 
     * @param username The username to check
     * @return true if the username is available
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    /**
     * Checks if an email is available.
     * 
     * @param email The email to check
     * @return true if the email is available
     */
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    /**
     * Gets similar usernames for suggestion purposes.
     * 
     * @param baseUsername The base username
     * @param limit Maximum number of suggestions
     * @return List of similar usernames
     */
    public List<String> getSimilarUsernames(String baseUsername, int limit) {
        return userRepository.findSimilarUsernames(baseUsername, limit);
    }

    /**
     * Gets users by email domain.
     * 
     * @param domain The email domain
     * @return List of users with emails from the domain
     */
    public List<User> getUsersByEmailDomain(String domain) {
        return userRepository.findByEmailDomain(domain);
    }

    /**
     * Gets recently active users.
     * 
     * @param days Number of days to look back
     * @return List of recently active users
     */
    public List<User> getRecentlyActiveUsers(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        return userRepository.findRecentlyActiveUsers(cutoffDate);
    }

    /**
     * Gets users who haven't logged in recently.
     * 
     * @param days Number of days to look back
     * @return List of inactive users
     */
    public List<User> getInactiveUsers(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        return userRepository.findUsersNotLoggedInSince(cutoffDate);
    }

    /**
     * Gets user statistics.
     * 
     * @param userId The user ID
     * @return User statistics object
     */
    public UserStatistics getUserStatistics(Long userId) {
        Object[] stats = userRepository.getUserStatistics(userId);
        
        if (stats != null && stats.length >= 3) {
            return UserStatistics.builder()
                    .projectCount(((Number) stats[0]).longValue())
                    .teamCount(((Number) stats[1]).longValue())
                    .collaborationCount(((Number) stats[2]).longValue())
                    .build();
        }
        
        return UserStatistics.builder()
                .projectCount(0L)
                .teamCount(0L)
                .collaborationCount(0L)
                .build();
    }

    /**
     * Gets count of users by role.
     * 
     * @param role The user role
     * @return Number of users with the specified role
     */
    public long getUserCountByRole(UserRole role) {
        return userRepository.countByRole(role);
    }

    /**
     * Gets users created within a date range.
     * 
     * @param startDate The start date
     * @param endDate The end date
     * @return List of users created in the date range
     */
    public List<User> getUsersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return userRepository.findByCreatedAtBetween(startDate, endDate);
    }

    /**
     * Finds all active users with pagination.
     * 
     * @param pageable Pagination information
     * @return Page of active users
     */
    public Page<User> findAllActiveUsers(Pageable pageable) {
        log.debug("Finding all active users with pagination");
        return userRepository.findByIsActiveTrue(pageable);
    }

    /**
     * Gets the total count of all users.
     * 
     * @return Total user count
     */
    public long getTotalUserCount() {
        log.debug("Getting total user count");
        return userRepository.count();
    }

    /**
     * Gets the count of active users.
     * 
     * @return Active user count
     */
    public long getActiveUserCount() {
        log.debug("Getting active user count");
        return userRepository.countByIsActiveTrue();
    }

    /**
     * Gets the count of new users since a specific date.
     * 
     * @param since The date since when to count new users
     * @return Count of new users
     */
    public long getNewUsersCountSince(LocalDateTime since) {
        log.debug("Getting new users count since: {}", since);
        return userRepository.countByCreatedAtAfter(since);
    }

    /**
     * Inner class for user statistics.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UserStatistics {
        private Long projectCount;
        private Long teamCount;
        private Long collaborationCount;
    }
}