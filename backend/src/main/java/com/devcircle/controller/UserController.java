package com.devcircle.controller;

import com.devcircle.dto.request.UpdateUserProfileRequest;
import com.devcircle.dto.request.ChangePasswordRequest;
import com.devcircle.dto.response.UserResponse;
import com.devcircle.entity.User;
import com.devcircle.security.UserPrincipal;
import com.devcircle.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * REST Controller for user management operations.
 * 
 * This controller handles user-related operations including:
 * - User profile management
 * - User search and discovery
 * - Password management
 * - User statistics and activity tracking
 * 
 * The controller requires proper authentication for most operations
 * and implements role-based access control where appropriate.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "User profile and management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final UserService userService;

    /**
     * Gets the current authenticated user's profile.
     * 
     * @param userPrincipal The authenticated user
     * @return ResponseEntity containing the user's profile information
     */
    @GetMapping("/me")
    @Operation(
        summary = "Get current user profile",
        description = "Retrieves the profile information for the currently authenticated user"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        log.debug("Getting profile for user: {}", userPrincipal.getUsername());

        Optional<User> userOptional = userService.findById(userPrincipal.getId());
        if (userOptional.isEmpty()) {
            log.warn("User not found: {}", userPrincipal.getId());
            return ResponseEntity.notFound().build();
        }

        UserResponse userResponse = UserResponse.fromUser(userOptional.get());
        return ResponseEntity.ok(userResponse);
    }

    /**
     * Gets a user's profile by ID.
     * 
     * @param userId The ID of the user to retrieve
     * @return ResponseEntity containing the user's profile information
     */
    @GetMapping("/{userId}")
    @Operation(
        summary = "Get user profile by ID",
        description = "Retrieves the profile information for a specific user"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User profile retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable @Parameter(description = "User ID") Long userId) {
        
        log.debug("Getting user profile for ID: {}", userId);

        Optional<User> userOptional = userService.findById(userId);
        if (userOptional.isEmpty() || !userOptional.get().getIsActive()) {
            return ResponseEntity.notFound().build();
        }

        UserResponse userResponse = UserResponse.fromUser(userOptional.get());
        return ResponseEntity.ok(userResponse);
    }

    /**
     * Updates the current user's profile.
     * 
     * @param userPrincipal The authenticated user
     * @param updateRequest The profile update request
     * @return ResponseEntity containing the updated user profile
     */
    @PutMapping("/me")
    @Operation(
        summary = "Update current user profile",
        description = "Updates the profile information for the currently authenticated user"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<UserResponse> updateCurrentUserProfile(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody @Parameter(description = "Profile update data") UpdateUserProfileRequest updateRequest) {
        
        log.info("Updating profile for user: {}", userPrincipal.getUsername());

        try {
            User updatedUser = userService.updateUserProfile(
                    userPrincipal.getId(),
                    updateRequest.getFirstName(),
                    updateRequest.getLastName(),
                    updateRequest.getEmail()
            );

            UserResponse userResponse = UserResponse.fromUser(updatedUser);
            log.info("Successfully updated profile for user: {}", userPrincipal.getUsername());
            return ResponseEntity.ok(userResponse);
            
        } catch (IllegalArgumentException e) {
            log.warn("Profile update failed for user {}: {}", userPrincipal.getUsername(), e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Unexpected error updating profile for user {}: {}", 
                     userPrincipal.getUsername(), e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Changes the current user's password.
     * 
     * @param userPrincipal The authenticated user
     * @param changePasswordRequest The password change request
     * @return ResponseEntity indicating the result
     */
    @PutMapping("/me/password")
    @Operation(
        summary = "Change current user password",
        description = "Changes the password for the currently authenticated user"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Password changed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid current password or new password"),
        @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody @Parameter(description = "Password change data") ChangePasswordRequest changePasswordRequest) {
        
        log.info("Password change request for user: {}", userPrincipal.getUsername());

        try {
            boolean success = userService.changePassword(
                    userPrincipal.getId(),
                    changePasswordRequest.getCurrentPassword(),
                    changePasswordRequest.getNewPassword()
            );

            if (success) {
                log.info("Password changed successfully for user: {}", userPrincipal.getUsername());
                return ResponseEntity.ok().build();
            } else {
                log.warn("Password change failed for user: {}", userPrincipal.getUsername());
                return ResponseEntity.badRequest().build();
            }
            
        } catch (Exception e) {
            log.error("Error changing password for user {}: {}", 
                     userPrincipal.getUsername(), e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Searches for users based on query parameters.
     * 
     * @param query The search query (username, name, or email)
     * @param page The page number (0-based)
     * @param size The page size
     * @param sort The sort criteria
     * @return ResponseEntity containing the search results
     */
    @GetMapping("/search")
    @Operation(
        summary = "Search users",
        description = "Searches for users based on username, name, or email"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Search completed successfully"),
        @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @RequestParam(required = false) @Parameter(description = "Search query") String query,
            @RequestParam(defaultValue = "0") @Parameter(description = "Page number") int page,
            @RequestParam(defaultValue = "20") @Parameter(description = "Page size") int size,
            @RequestParam(defaultValue = "username") @Parameter(description = "Sort field") String sort) {
        
        log.debug("Searching users with query: {}", query);

        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
            Page<User> users;
            
            if (query != null && !query.trim().isEmpty()) {
                users = userService.searchUsers(query, pageable);
            } else {
                users = userService.findAllActiveUsers(pageable);
            }

            Page<UserResponse> userResponses = users.map(UserResponse::fromUser);
            return ResponseEntity.ok(userResponses);
            
        } catch (Exception e) {
            log.error("Error searching users: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Gets user statistics (admin only).
     * 
     * @return ResponseEntity containing user statistics
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Get user statistics",
        description = "Retrieves user statistics and metrics (admin only)"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Authentication required"),
        @ApiResponse(responseCode = "403", description = "Admin access required")
    })
    public ResponseEntity<Object> getUserStatistics() {
        
        log.debug("Getting user statistics");

        try {
            // Get various statistics
            long totalUsers = userService.getTotalUserCount();
            long activeUsers = userService.getActiveUserCount();
            long newUsersToday = userService.getNewUsersCountSince(
                    java.time.LocalDateTime.now().toLocalDate().atStartOfDay()
            );

            java.util.Map<String, Object> stats = java.util.Map.of(
                    "totalUsers", totalUsers,
                    "activeUsers", activeUsers,
                    "inactiveUsers", totalUsers - activeUsers,
                    "newUsersToday", newUsersToday
            );

            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            log.error("Error getting user statistics: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Deactivates a user account (admin only).
     * 
     * @param userId The ID of the user to deactivate
     * @return ResponseEntity indicating the result
     */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Deactivate user account",
        description = "Deactivates a user account (admin only)"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User deactivated successfully"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "401", description = "Authentication required"),
        @ApiResponse(responseCode = "403", description = "Admin access required")
    })
    public ResponseEntity<Void> deactivateUser(
            @PathVariable @Parameter(description = "User ID") Long userId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        log.info("Deactivating user {} by admin {}", userId, currentUser.getUsername());

        try {
            boolean success = userService.deactivateUser(userId);
            
            if (success) {
                log.info("Successfully deactivated user: {}", userId);
                return ResponseEntity.ok().build();
            } else {
                log.warn("User not found for deactivation: {}", userId);
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            log.error("Error deactivating user {}: {}", userId, e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}