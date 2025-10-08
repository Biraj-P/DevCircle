package com.devcircle.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT Token Provider for handling JWT token creation and validation.
 * 
 * This component is responsible for:
 * - Creating JWT access and refresh tokens
 * - Validating JWT tokens
 * - Extracting user information from tokens
 * - Managing token expiration
 * 
 * Security features:
 * - Uses strong secret key for signing
 * - Includes proper token validation
 * - Handles token expiration gracefully
 * - Provides both access and refresh token functionality
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Component
@Slf4j
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long jwtExpirationMs;
    private final long jwtRefreshExpirationMs;
    private final String issuer;

    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration}") long jwtExpirationMs,
            @Value("${app.jwt.refresh-expiration}") long jwtRefreshExpirationMs,
            @Value("${app.jwt.issuer}") String issuer) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        this.jwtExpirationMs = jwtExpirationMs;
        this.jwtRefreshExpirationMs = jwtRefreshExpirationMs;
        this.issuer = issuer;
    }

    /**
     * Creates a JWT access token for the authenticated user.
     * 
     * @param authentication The authentication object containing user details
     * @return JWT access token string
     */
    public String createToken(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return createTokenForUser(userPrincipal, jwtExpirationMs);
    }

    /**
     * Creates a JWT access token for a specific user.
     * 
     * @param userPrincipal The user principal
     * @return JWT access token string
     */
    public String createToken(UserPrincipal userPrincipal) {
        return createTokenForUser(userPrincipal, jwtExpirationMs);
    }

    /**
     * Creates a JWT refresh token for the authenticated user.
     * 
     * @param authentication The authentication object containing user details
     * @return JWT refresh token string
     */
    public String createRefreshToken(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return createTokenForUser(userPrincipal, jwtRefreshExpirationMs);
    }

    /**
     * Creates a JWT refresh token for a specific user.
     * 
     * @param userPrincipal The user principal
     * @return JWT refresh token string
     */
    public String createRefreshToken(UserPrincipal userPrincipal) {
        return createTokenForUser(userPrincipal, jwtRefreshExpirationMs);
    }

    /**
     * Creates a JWT token for a user with specified expiration.
     * 
     * @param userPrincipal The user principal
     * @param expirationMs The expiration time in milliseconds
     * @return JWT token string
     */
    private String createTokenForUser(UserPrincipal userPrincipal, long expirationMs) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(Long.toString(userPrincipal.getId()))
                .issuedAt(now)
                .expiration(expiryDate)
                .issuer(issuer)
                .claim("username", userPrincipal.getUsername())
                .claim("email", userPrincipal.getEmail())
                .claim("role", userPrincipal.getRole())
                .signWith(secretKey)
                .compact();
    }

    /**
     * Extracts the user ID from the JWT token.
     * 
     * @param token The JWT token
     * @return The user ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return Long.parseLong(claims.getSubject());
    }

    /**
     * Extracts the username from the JWT token.
     * 
     * @param token The JWT token
     * @return The username
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.get("username", String.class);
    }

    /**
     * Extracts the email from the JWT token.
     * 
     * @param token The JWT token
     * @return The email address
     */
    public String getEmailFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.get("email", String.class);
    }

    /**
     * Extracts the role from the JWT token.
     * 
     * @param token The JWT token
     * @return The user role
     */
    public String getRoleFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.get("role", String.class);
    }

    /**
     * Gets the expiration date from the JWT token.
     * 
     * @param token The JWT token
     * @return The expiration date
     */
    public Date getExpirationDateFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getExpiration();
    }

    /**
     * Validates a JWT token.
     * 
     * @param token The JWT token to validate
     * @return true if the token is valid
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (SecurityException ex) {
            log.error("Invalid JWT signature: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("Expired JWT token: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty: {}", ex.getMessage());
        } catch (Exception ex) {
            log.error("JWT token validation error: {}", ex.getMessage());
        }
        return false;
    }

    /**
     * Checks if a token is expired.
     * 
     * @param token The JWT token
     * @return true if the token is expired
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expiration = getExpirationDateFromToken(token);
            return expiration.before(new Date());
        } catch (Exception e) {
            return true; // Consider invalid tokens as expired
        }
    }

    /**
     * Gets the remaining time until token expiration.
     * 
     * @param token The JWT token
     * @return Remaining time in milliseconds, or 0 if expired/invalid
     */
    public long getRemainingTimeMs(String token) {
        try {
            Date expiration = getExpirationDateFromToken(token);
            long remainingTime = expiration.getTime() - new Date().getTime();
            return Math.max(0, remainingTime);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Checks if a token needs refresh (expires within a certain threshold).
     * 
     * @param token The JWT token
     * @param thresholdMs The threshold in milliseconds
     * @return true if the token needs refresh
     */
    public boolean needsRefresh(String token, long thresholdMs) {
        return getRemainingTimeMs(token) < thresholdMs;
    }

    /**
     * Extracts all claims from the token.
     * 
     * @param token The JWT token
     * @return Claims object containing all token claims
     */
    public Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Creates a token with custom claims.
     * 
     * @param userPrincipal The user principal
     * @param customClaims Additional custom claims
     * @param expirationMs Expiration time in milliseconds
     * @return JWT token string
     */
    public String createCustomToken(UserPrincipal userPrincipal, 
                                   java.util.Map<String, Object> customClaims, 
                                   long expirationMs) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        JwtBuilder builder = Jwts.builder()
                .subject(Long.toString(userPrincipal.getId()))
                .issuedAt(now)
                .expiration(expiryDate)
                .issuer(issuer)
                .claim("username", userPrincipal.getUsername())
                .claim("email", userPrincipal.getEmail())
                .claim("role", userPrincipal.getRole());

        // Add custom claims
        if (customClaims != null) {
            customClaims.forEach(builder::claim);
        }

        return builder.signWith(secretKey).compact();
    }

    /**
     * Gets token expiration configuration.
     * 
     * @return Token expiration in milliseconds
     */
    public long getTokenExpiration() {
        return jwtExpirationMs;
    }

    /**
     * Gets refresh token expiration configuration.
     * 
     * @return Refresh token expiration in milliseconds
     */
    public long getRefreshTokenExpiration() {
        return jwtRefreshExpirationMs;
    }
}