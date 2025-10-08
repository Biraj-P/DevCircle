package com.devcircle.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter for processing JWT tokens in HTTP requests.
 * 
 * This filter intercepts incoming HTTP requests to extract and validate JWT tokens
 * from the Authorization header. If a valid token is found, it sets up the
 * Spring Security context with the authenticated user's information.
 * 
 * Features:
 * - Extracts JWT tokens from Authorization Bearer header
 * - Validates tokens using the JWT token provider
 * - Loads user details and sets up security context
 * - Handles invalid or expired tokens gracefully
 * - Supports both access and refresh token validation
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    /**
     * Processes each HTTP request to extract and validate JWT tokens.
     * 
     * This method is called once per request to check for JWT tokens in the
     * Authorization header. If a valid token is found, it authenticates the
     * user and sets up the security context.
     * 
     * @param request The HTTP request
     * @param response The HTTP response
     * @param filterChain The filter chain to continue processing
     * @throws ServletException if servlet processing fails
     * @throws IOException if I/O operations fail
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {

        try {
            // Extract JWT token from request
            String jwt = getJwtFromRequest(request);
            
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                // Extract user ID from token
                Long userId = jwtTokenProvider.getUserIdFromToken(jwt);
                
                // Load user details
                UserDetails userDetails = customUserDetailsService.loadUserById(userId);
                
                // Create authentication token
                UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(
                                userDetails, 
                                null, 
                                userDetails.getAuthorities()
                        );
                
                // Set authentication details
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // Set the authentication in the security context
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.debug("Successfully authenticated user: {} for request: {}", 
                         userDetails.getUsername(), request.getRequestURI());
            } else if (StringUtils.hasText(jwt)) {
                log.debug("Invalid JWT token for request: {}", request.getRequestURI());
            }
            
        } catch (Exception ex) {
            log.error("Could not set user authentication in security context for request: {} - {}", 
                     request.getRequestURI(), ex.getMessage());
            
            // Clear the security context on authentication failure
            SecurityContextHolder.clearContext();
        }

        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }

    /**
     * Extracts the JWT token from the Authorization header.
     * 
     * This method looks for the "Authorization" header and extracts the JWT token
     * from it. It expects the header to be in the format "Bearer <token>".
     * 
     * @param request The HTTP request
     * @return The JWT token string, or null if not found or invalid format
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7); // Remove "Bearer " prefix
            log.debug("Extracted JWT token from Authorization header");
            return token;
        }
        
        // Also check for token in query parameter (for WebSocket connections)
        String queryToken = request.getParameter("token");
        if (StringUtils.hasText(queryToken)) {
            log.debug("Extracted JWT token from query parameter");
            return queryToken;
        }
        
        return null;
    }

    /**
     * Determines whether this filter should be applied to the current request.
     * 
     * This method can be overridden to skip JWT processing for certain paths
     * like public endpoints or health checks.
     * 
     * @param request The HTTP request
     * @return false to skip this filter, true to apply it
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        
        // Skip JWT processing for public endpoints
        return path.startsWith("/auth/") ||
               path.startsWith("/public/") ||
               path.startsWith("/actuator/health") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/swagger-ui") ||
               path.equals("/swagger-ui.html") ||
               path.equals("/favicon.ico");
    }
}