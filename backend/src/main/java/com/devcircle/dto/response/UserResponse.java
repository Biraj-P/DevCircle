package com.devcircle.dto.response;

import com.devcircle.entity.User;
import com.devcircle.entity.UserRole;
import com.devcircle.security.UserPrincipal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for user information responses.
 * 
 * This class represents user data returned by the API, excluding sensitive
 * information like passwords. It provides a safe way to expose user information
 * to clients while maintaining security and encapsulation.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    /**
     * The unique identifier for the user.
     */
    private Long id;

    /**
     * The user's unique username.
     */
    private String username;

    /**
     * The user's email address.
     */
    private String email;

    /**
     * The user's first name.
     */
    private String firstName;

    /**
     * The user's last name.
     */
    private String lastName;

    /**
     * The user's role in the system.
     */
    private UserRole role;

    /**
     * Whether the user account is active.
     */
    private Boolean isActive;

    /**
     * When the user account was created.
     */
    private LocalDateTime createdAt;

    /**
     * When the user account was last updated.
     */
    private LocalDateTime updatedAt;

    /**
     * When the user last logged in.
     */
    private LocalDateTime lastLoginAt;

    /**
     * The user's profile image URL.
     */
    private String profileImageUrl;

    /**
     * Creates a UserResponse from a User entity.
     * 
     * @param user The User entity to convert
     * @return UserResponse containing the user's public information
     */
    public static UserResponse fromUser(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .profileImageUrl(user.getProfileImageUrl())
                .build();
    }

    /**
     * Creates a UserResponse from a UserPrincipal security object.
     * 
     * @param userPrincipal The UserPrincipal to convert
     * @return UserResponse containing the user's public information
     */
    public static UserResponse fromUserPrincipal(UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return null;
        }

        return UserResponse.builder()
                .id(userPrincipal.getId())
                .username(userPrincipal.getUsername())
                .email(userPrincipal.getEmail())
                .firstName(userPrincipal.getFirstName())
                .lastName(userPrincipal.getLastName())
                .role(userPrincipal.getRole())
                .isActive(userPrincipal.isActive())
                .profileImageUrl(null) // UserPrincipal doesn't have these fields
                .createdAt(null)
                .updatedAt(null)
                .lastLoginAt(null)
                .build();
    }

    /**
     * Gets the user's full name by combining first and last names.
     * 
     * @return The user's full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}