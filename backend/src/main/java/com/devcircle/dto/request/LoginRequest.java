package com.devcircle.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for user login requests.
 * 
 * This class encapsulates the credentials required for user authentication.
 * The usernameOrEmail field allows users to login with either their username
 * or email address for improved user experience.
 * 
 * Validation Rules:
 * - Username or Email: Required, not blank
 * - Password: Required, not blank
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /**
     * The username or email address for authentication.
     * Users can login with either their username or email for convenience.
     */
    @NotBlank(message = "Username or email is required")
    private String usernameOrEmail;

    /**
     * The password for authentication.
     */
    @NotBlank(message = "Password is required")
    private String password;
}