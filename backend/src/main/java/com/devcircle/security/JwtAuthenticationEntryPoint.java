package com.devcircle.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Custom authentication entry point for handling unauthorized access attempts.
 * 
 * This component is responsible for handling cases where users attempt to access
 * protected resources without proper authentication. Instead of redirecting to
 * a login page (traditional web apps), it returns a JSON error response suitable
 * for REST API clients.
 * 
 * Features:
 * - Returns structured JSON error responses
 * - Logs authentication failures for security monitoring
 * - Provides clear error messages for different failure scenarios
 * - Sets appropriate HTTP status codes and headers
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Component
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Handles authentication exceptions by returning a JSON error response.
     * 
     * This method is called whenever an unauthenticated user tries to access
     * a resource that requires authentication. It returns a structured JSON
     * response with error details.
     * 
     * @param request The HTTP request that resulted in authentication failure
     * @param response The HTTP response to write the error to
     * @param authException The authentication exception that occurred
     * @throws IOException if writing the response fails
     * @throws ServletException if servlet processing fails
     */
    @Override
    public void commence(HttpServletRequest request, 
                        HttpServletResponse response,
                        AuthenticationException authException) throws IOException, ServletException {
        
        log.warn("Unauthorized access attempt to: {} from IP: {} - {}", 
                request.getRequestURI(), 
                getClientIpAddress(request),
                authException.getMessage());

        // Set response status and content type
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        // Create error response body
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        errorResponse.put("error", "Unauthorized");
        errorResponse.put("message", "Authentication required to access this resource");
        errorResponse.put("path", request.getRequestURI());
        
        // Add more specific error details if available
        if (authException.getMessage() != null) {
            errorResponse.put("details", authException.getMessage());
        }

        // Write JSON response
        String jsonResponse = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
        
        log.debug("Sent unauthorized response for request to: {}", request.getRequestURI());
    }

    /**
     * Extracts the client IP address from the request.
     * 
     * This method attempts to get the real client IP address even when
     * the request goes through proxies or load balancers.
     * 
     * @param request The HTTP request
     * @return The client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedForHeader = request.getHeader("X-Forwarded-For");
        if (xForwardedForHeader != null && !xForwardedForHeader.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedForHeader)) {
            // X-Forwarded-For can contain multiple IPs, take the first one
            return xForwardedForHeader.split(",")[0].trim();
        }
        
        String xRealIpHeader = request.getHeader("X-Real-IP");
        if (xRealIpHeader != null && !xRealIpHeader.isEmpty() && !"unknown".equalsIgnoreCase(xRealIpHeader)) {
            return xRealIpHeader;
        }
        
        String xForwardedHeader = request.getHeader("X-Forwarded");
        if (xForwardedHeader != null && !xForwardedHeader.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedHeader)) {
            return xForwardedHeader;
        }
        
        String forwardedForHeader = request.getHeader("Forwarded-For");
        if (forwardedForHeader != null && !forwardedForHeader.isEmpty() && !"unknown".equalsIgnoreCase(forwardedForHeader)) {
            return forwardedForHeader;
        }
        
        String forwardedHeader = request.getHeader("Forwarded");
        if (forwardedHeader != null && !forwardedHeader.isEmpty() && !"unknown".equalsIgnoreCase(forwardedHeader)) {
            return forwardedHeader;
        }
        
        // Fall back to remote address
        return request.getRemoteAddr();
    }
}