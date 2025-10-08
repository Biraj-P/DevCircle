package com.devcircle.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for password change requests.
 * 
 * This class encapsulates the information required to change a user's password,
 * including the current password for verification and the new password.
 * 
 * Validation Rules:
 * - Current Password: Required, not blank
 * - New Password: 8-100 characters, required
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {

    /**
     * The user's current password for verification.
     * Required to ensure the user is authorized to change the password.
     */
    @NotBlank(message = "Current password is required")
    private String currentPassword;

    /**
     * The new password to set for the user.
     * Will be encrypted before storage in the database.
     */
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "New password must be between 8 and 100 characters")
    private String newPassword;
}