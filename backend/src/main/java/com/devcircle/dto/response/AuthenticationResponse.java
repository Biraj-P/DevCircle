package com.devcircle.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for authentication responses.
 * 
 * This class encapsulates the authentication result including JWT tokens
 * and user information. It follows the OAuth2 standard response format
 * for consistency with common authentication practices.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationResponse {

    /**
     * The JWT access token for API authentication.
     * This token should be included in the Authorization header
     * for subsequent API requests.
     */
    private String accessToken;

    /**
     * The JWT refresh token for obtaining new access tokens.
     * This token has a longer expiration time and can be used
     * to refresh the access token without re-authentication.
     */
    private String refreshToken;

    /**
     * The type of token (typically "Bearer" for JWT tokens).
     * This value should be prepended to the access token
     * in the Authorization header.
     */
    @Builder.Default
    private String tokenType = "Bearer";

    /**
     * The expiration time of the access token in seconds.
     * Clients can use this to determine when to refresh the token.
     */
    private Long expiresIn;

    /**
     * The authenticated user's information.
     * Contains public user data that can be safely exposed to clients.
     */
    private UserResponse user;
}