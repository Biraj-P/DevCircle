package com.devcircle.repository;

import com.devcircle.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity operations.
 * 
 * This repository provides data access methods for user management,
 * including authentication, user search, and activity tracking.
 * It extends JpaRepository for basic CRUD operations and defines
 * custom queries for specific business requirements.
 * 
 * Features:
 * - User authentication and validation
 * - Advanced user search capabilities
 * - Activity and statistics tracking
 * - Pagination support for large datasets
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by username.
     * 
     * @param username The username to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by email address.
     * 
     * @param email The email address to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds a user by username or email address.
     * Useful for login functionality where users can use either identifier.
     * 
     * @param username The username to search for
     * @param email The email address to search for
     * @return Optional containing the user if found
     */
    @Query("SELECT u FROM User u WHERE u.username = :username OR u.email = :email")
    Optional<User> findByUsernameOrEmail(@Param("username") String username, @Param("email") String email);

    /**
     * Finds a user by username or email using a single parameter.
     * 
     * @param usernameOrEmail The username or email to search for
     * @return Optional containing the user if found
     */
    @Query("SELECT u FROM User u WHERE u.username = :usernameOrEmail OR u.email = :usernameOrEmail")
    Optional<User> findByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);

    /**
     * Checks if a username already exists.
     * 
     * @param username The username to check
     * @return true if the username exists
     */
    boolean existsByUsername(String username);

    /**
     * Checks if an email address already exists.
     * 
     * @param email The email address to check
     * @return true if the email exists
     */
    boolean existsByEmail(String email);

    /**
     * Finds all active users.
     * 
     * @return List of active users
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true ORDER BY u.createdAt DESC")
    List<User> findActiveUsers();

    /**
     * Finds active users with pagination.
     * 
     * @param pageable Pagination parameters
     * @return Page of active users
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true")
    Page<User> findActiveUsers(Pageable pageable);

    /**
     * Searches users by username or email containing the search term.
     * 
     * @param searchTerm The term to search for
     * @param pageable Pagination parameters
     * @return Page of matching users
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true AND " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Finds users created within a specific date range.
     * 
     * @param startDate The start date
     * @param endDate The end date
     * @return List of users created in the date range
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate ORDER BY u.createdAt DESC")
    List<User> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);

    /**
     * Finds users who haven't logged in since a specific date.
     * 
     * @param date The cutoff date
     * @return List of inactive users
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt < :date OR u.lastLoginAt IS NULL")
    List<User> findUsersNotLoggedInSince(@Param("date") LocalDateTime date);

    /**
     * Finds recently active users (logged in within the last N days).
     * 
     * @param date The cutoff date
     * @return List of recently active users
     */
    @Query("SELECT u FROM User u WHERE u.lastLoginAt >= :date ORDER BY u.lastLoginAt DESC")
    List<User> findRecentlyActiveUsers(@Param("date") LocalDateTime date);

    /**
     * Counts users by role.
     * 
     * @param role The user role to count
     * @return Number of users with the specified role
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.isActive = true")
    long countByRole(@Param("role") com.devcircle.entity.UserRole role);

    /**
     * Finds users by first name and last name.
     * 
     * @param firstName The first name
     * @param lastName The last name
     * @return List of matching users
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true AND " +
           "LOWER(u.firstName) = LOWER(:firstName) AND LOWER(u.lastName) = LOWER(:lastName)")
    List<User> findByFirstNameAndLastName(@Param("firstName") String firstName, 
                                          @Param("lastName") String lastName);

    /**
     * Finds users who are project owners.
     * 
     * @return List of users who own at least one project
     */
    @Query("SELECT DISTINCT u FROM User u WHERE u.isActive = true AND " +
           "EXISTS (SELECT p FROM Project p WHERE p.owner = u AND p.isActive = true)")
    List<User> findProjectOwners();

    /**
     * Finds users who are team owners.
     * 
     * @return List of users who own at least one team
     */
    @Query("SELECT DISTINCT u FROM User u WHERE u.isActive = true AND " +
           "EXISTS (SELECT t FROM Team t WHERE t.owner = u AND t.isActive = true)")
    List<User> findTeamOwners();

    /**
     * Finds users who are collaborators on projects.
     * 
     * @return List of users who collaborate on at least one project
     */
    @Query("SELECT DISTINCT u FROM User u WHERE u.isActive = true AND " +
           "EXISTS (SELECT pc FROM ProjectCollaborator pc WHERE pc.user = u AND pc.isActive = true)")
    List<User> findProjectCollaborators();

    /**
     * Finds users by email domain.
     * 
     * @param domain The email domain (e.g., "company.com")
     * @return List of users with emails from the specified domain
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true AND " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%@', :domain))")
    List<User> findByEmailDomain(@Param("domain") String domain);

    /**
     * Gets user statistics including project and team counts.
     * 
     * @param userId The user ID
     * @return Object array containing statistics
     */
    @Query("SELECT " +
           "COUNT(DISTINCT p) as projectCount, " +
           "COUNT(DISTINCT t) as teamCount, " +
           "COUNT(DISTINCT pc) as collaborationCount " +
           "FROM User u " +
           "LEFT JOIN u.ownedProjects p ON p.isActive = true " +
           "LEFT JOIN u.ownedTeams t ON t.isActive = true " +
           "LEFT JOIN u.projectCollaborations pc ON pc.isActive = true " +
           "WHERE u.id = :userId")
    Object[] getUserStatistics(@Param("userId") Long userId);

    /**
     * Finds users with similar usernames (for suggestion purposes).
     * 
     * @param username The base username
     * @param limit Maximum number of suggestions
     * @return List of similar usernames
     */
    @Query(value = "SELECT u.username FROM users u WHERE " +
                   "u.is_active = true AND " +
                   "LOWER(u.username) LIKE LOWER(CONCAT(:username, '%')) AND " +
                   "u.username != :username " +
                   "ORDER BY LENGTH(u.username), u.username " +
                   "LIMIT :limit", 
           nativeQuery = true)
    List<String> findSimilarUsernames(@Param("username") String username, @Param("limit") int limit);

    /**
     * Updates the last login timestamp for a user.
     * 
     * @param userId The user ID
     * @param loginTime The login timestamp
     * @return Number of updated records
     */
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime WHERE u.id = :userId")
    int updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);

    /**
     * Deactivates users who haven't logged in since a specific date.
     * 
     * @param cutoffDate The cutoff date
     * @return Number of deactivated users
     */
    @Query("UPDATE User u SET u.isActive = false WHERE " +
           "(u.lastLoginAt < :cutoffDate OR u.lastLoginAt IS NULL) AND " +
           "u.createdAt < :cutoffDate")
    int deactivateInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Finds the most active users based on recent login activity.
     * 
     * @param days Number of days to look back
     * @param pageable Pagination parameters
     * @return Page of most active users
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true AND " +
           "u.lastLoginAt >= :cutoffDate " +
           "ORDER BY u.lastLoginAt DESC")
    Page<User> findMostActiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate, Pageable pageable);

    /**
     * Finds active users with pagination using Spring Data method naming.
     * 
     * @param pageable Pagination parameters
     * @return Page of active users
     */
    Page<User> findByIsActiveTrue(Pageable pageable);

    /**
     * Counts the number of active users.
     * 
     * @return Count of active users
     */
    long countByIsActiveTrue();

    /**
     * Counts users created after a specific date.
     * 
     * @param date The cutoff date
     * @return Count of users created after the date
     */
    long countByCreatedAtAfter(LocalDateTime date);
}