package com.devcircle.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for user profile update requests.
 * 
 * This class encapsulates the information that can be updated in a user's profile.
 * All fields are optional to allow partial updates.
 * 
 * Validation Rules:
 * - First Name: Maximum 50 characters
 * - Last Name: Maximum 50 characters
 * - Email: Valid email format, maximum 100 characters
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserProfileRequest {

    /**
     * The user's updated first name.
     * Optional field for partial updates.
     */
    @Size(max = 50, message = "First name must not exceed 50 characters")
    private String firstName;

    /**
     * The user's updated last name.
     * Optional field for partial updates.
     */
    @Size(max = 50, message = "Last name must not exceed 50 characters")
    private String lastName;

    /**
     * The user's updated email address.
     * Must be unique across the system if provided.
     */
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;
}