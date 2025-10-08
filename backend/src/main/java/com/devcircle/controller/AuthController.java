package com.devcircle.controller;

import com.devcircle.dto.request.LoginRequest;
import com.devcircle.dto.request.RegisterRequest;
import com.devcircle.dto.response.AuthenticationResponse;
import com.devcircle.dto.response.UserResponse;
import com.devcircle.security.JwtTokenProvider;
import com.devcircle.security.UserPrincipal;
import com.devcircle.service.UserService;
import com.devcircle.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * REST Controller for authentication operations.
 * 
 * This controller handles user authentication and registration operations,
 * providing endpoints for:
 * - User registration
 * - User login with JWT token generation
 * - Token refresh
 * - User logout
 * 
 * The controller follows REST API best practices and includes comprehensive
 * OpenAPI documentation for all endpoints.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "User authentication and registration endpoints")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Registers a new user account.
     * 
     * @param registerRequest The registration request containing user details
     * @return ResponseEntity containing the created user information
     */
    @PostMapping("/register")
    @Operation(
        summary = "Register a new user",
        description = "Creates a new user account with the provided information"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "409", description = "Username or email already exists")
    })
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody @Parameter(description = "Registration details") RegisterRequest registerRequest) {
        
        log.info("Registering new user with username: {}", registerRequest.getUsername());

        try {
            User user = userService.createUser(
                    registerRequest.getUsername(),
                    registerRequest.getEmail(),
                    registerRequest.getPassword(),
                    registerRequest.getFirstName(),
                    registerRequest.getLastName()
            );

            UserResponse userResponse = UserResponse.fromUser(user);
            
            log.info("Successfully registered user with ID: {}", user.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
            
        } catch (IllegalArgumentException e) {
            log.warn("Registration failed for username {}: {}", registerRequest.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Unexpected error during registration for username {}: {}", 
                     registerRequest.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Authenticates a user and returns JWT tokens.
     * 
     * @param loginRequest The login request containing credentials
     * @return ResponseEntity containing JWT tokens and user information
     */
    @PostMapping("/login")
    @Operation(
        summary = "Authenticate user",
        description = "Authenticates a user and returns JWT access and refresh tokens"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Authentication successful"),
        @ApiResponse(responseCode = "401", description = "Invalid credentials"),
        @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<AuthenticationResponse> login(
            @Valid @RequestBody @Parameter(description = "Login credentials") LoginRequest loginRequest) {
        
        log.info("Login attempt for: {}", loginRequest.getUsernameOrEmail());

        try {
            // Authenticate the user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            // Generate tokens
            String accessToken = jwtTokenProvider.createToken(authentication);
            String refreshToken = jwtTokenProvider.createRefreshToken(authentication);

            // Update last login time
            userService.updateLastLogin(userPrincipal.getId());

            AuthenticationResponse response = AuthenticationResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtTokenProvider.getTokenExpiration() / 1000) // Convert to seconds
                    .user(UserResponse.fromUserPrincipal(userPrincipal))
                    .build();

            log.info("Successfully authenticated user: {}", userPrincipal.getUsername());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.warn("Authentication failed for: {}", loginRequest.getUsernameOrEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    /**
     * Refreshes an access token using a refresh token.
     * 
     * @param refreshToken The refresh token
     * @return ResponseEntity containing new JWT tokens
     */
    @PostMapping("/refresh")
    @Operation(
        summary = "Refresh access token",
        description = "Generates a new access token using a valid refresh token"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
        @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    })
    public ResponseEntity<AuthenticationResponse> refreshToken(
            @RequestParam @Parameter(description = "Refresh token") String refreshToken) {
        
        log.info("Token refresh attempt");

        try {
            if (!jwtTokenProvider.validateToken(refreshToken)) {
                log.warn("Invalid refresh token provided");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
            Optional<User> userOptional = userService.findById(userId);
            
            if (userOptional.isEmpty() || !userOptional.get().getIsActive()) {
                log.warn("User not found or inactive for token refresh: {}", userId);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            User user = userOptional.get();
            UserPrincipal userPrincipal = UserPrincipal.create(user);

            // Generate new tokens
            String newAccessToken = jwtTokenProvider.createToken(userPrincipal);
            String newRefreshToken = jwtTokenProvider.createRefreshToken(userPrincipal);

            AuthenticationResponse response = AuthenticationResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtTokenProvider.getTokenExpiration() / 1000)
                    .user(UserResponse.fromUser(user))
                    .build();

            log.info("Successfully refreshed token for user: {}", user.getUsername());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error during token refresh: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    /**
     * Logs out a user by invalidating their session.
     * Note: In a stateless JWT implementation, logout is typically handled client-side
     * by discarding the tokens. This endpoint can be used for additional cleanup.
     * 
     * @return ResponseEntity indicating successful logout
     */
    @PostMapping("/logout")
    @Operation(
        summary = "Logout user",
        description = "Logs out the current user and clears the security context"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Logout successful"),
        @ApiResponse(responseCode = "401", description = "User not authenticated")
    })
    public ResponseEntity<Void> logout() {
        
        log.info("User logout request");

        try {
            SecurityContextHolder.clearContext();
            log.info("User logged out successfully");
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            log.error("Error during logout: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Checks if a username is available for registration.
     * 
     * @param username The username to check
     * @return ResponseEntity containing availability status
     */
    @GetMapping("/check-username")
    @Operation(
        summary = "Check username availability",
        description = "Checks if a username is available for registration"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Username availability checked"),
        @ApiResponse(responseCode = "400", description = "Invalid username format")
    })
    public ResponseEntity<Boolean> checkUsernameAvailability(
            @RequestParam @Parameter(description = "Username to check") String username) {
        
        log.debug("Checking username availability: {}", username);
        
        boolean isAvailable = userService.isUsernameAvailable(username);
        return ResponseEntity.ok(isAvailable);
    }

    /**
     * Checks if an email is available for registration.
     * 
     * @param email The email to check
     * @return ResponseEntity containing availability status
     */
    @GetMapping("/check-email")
    @Operation(
        summary = "Check email availability",
        description = "Checks if an email address is available for registration"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Email availability checked"),
        @ApiResponse(responseCode = "400", description = "Invalid email format")
    })
    public ResponseEntity<Boolean> checkEmailAvailability(
            @RequestParam @Parameter(description = "Email to check") String email) {
        
        log.debug("Checking email availability: {}", email);
        
        boolean isAvailable = userService.isEmailAvailable(email);
        return ResponseEntity.ok(isAvailable);
    }
}