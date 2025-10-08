package com.devcircle.security;

import com.devcircle.entity.User;
import com.devcircle.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * UserPrincipal class implementing Spring Security's UserDetails interface.
 * 
 * This class represents the authenticated user in the Spring Security context.
 * It wraps the User entity and provides the necessary methods for Spring Security
 * to manage authentication and authorization.
 * 
 * Features:
 * - Implements UserDetails for Spring Security integration
 * - Provides role-based authorities
 * - Handles account status checks
 * - Immutable representation of authenticated user
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Data
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    private Long id;
    private String username;
    private String email;
    private String password;
    private UserRole role;
    private boolean isActive;
    private String firstName;
    private String lastName;

    /**
     * Creates a UserPrincipal from a User entity.
     * 
     * @param user The user entity
     * @return UserPrincipal instance
     */
    public static UserPrincipal create(User user) {
        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole(),
                user.getIsActive(),
                user.getFirstName(),
                user.getLastName()
        );
    }

    /**
     * Returns the authorities granted to the user.
     * For this application, we use role-based authorities.
     * 
     * @return Collection of granted authorities
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /**
     * Returns the password used to authenticate the user.
     * 
     * @return The user's password hash
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Returns the username used to authenticate the user.
     * 
     * @return The username
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * Indicates whether the user's account has expired.
     * For this application, accounts don't expire.
     * 
     * @return true (accounts don't expire)
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Indicates whether the user is locked or unlocked.
     * For this application, accounts are not locked.
     * 
     * @return true (accounts are not locked)
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Indicates whether the user's credentials (password) has expired.
     * For this application, credentials don't expire.
     * 
     * @return true (credentials don't expire)
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Indicates whether the user is enabled or disabled.
     * A disabled user cannot be authenticated.
     * 
     * @return true if the user is active
     */
    @Override
    public boolean isEnabled() {
        return isActive;
    }

    /**
     * Gets the user's full name.
     * 
     * @return The full name or username if names are not available
     */
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        } else if (firstName != null) {
            return firstName;
        } else if (lastName != null) {
            return lastName;
        }
        return username;
    }

    /**
     * Checks if the user has a specific role.
     * 
     * @param requiredRole The role to check
     * @return true if the user has the specified role
     */
    public boolean hasRole(UserRole requiredRole) {
        return this.role == requiredRole;
    }

    /**
     * Checks if the user has administrative privileges.
     * 
     * @return true if the user is an admin
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    /**
     * Checks if the user has moderator privileges.
     * 
     * @return true if the user is a moderator or admin
     */
    public boolean isModerator() {
        return role == UserRole.MODERATOR || role == UserRole.ADMIN;
    }

    /**
     * Checks if the user has at least the specified role level.
     * 
     * @param minimumRole The minimum required role
     * @return true if the user has the minimum role or higher
     */
    public boolean hasMinimumRole(UserRole minimumRole) {
        return role.hasPrivilegesOf(minimumRole);
    }

    /**
     * Gets the role as a string with the ROLE_ prefix for Spring Security.
     * 
     * @return The role string for Spring Security
     */
    public String getRoleWithPrefix() {
        return "ROLE_" + role.name();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserPrincipal)) return false;
        UserPrincipal that = (UserPrincipal) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "UserPrincipal{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", isActive=" + isActive +
                "}";
    }
}