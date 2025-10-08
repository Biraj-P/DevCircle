package com.devcircle.entity;

/**
 * Enumeration representing user roles in the DevCircle platform.
 * 
 * This enum defines the different levels of access and permissions that users
 * can have within the system. The roles are hierarchical, with each role
 * inheriting the permissions of the roles below it.
 * 
 * Role hierarchy (from lowest to highest):
 * USER -> MODERATOR -> ADMIN
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
public enum UserRole {
    
    /**
     * Regular user with basic platform access.
     * 
     * Permissions:
     * - Create and manage own projects
     * - Join teams when invited
     * - Collaborate on shared projects
     * - Use compilation services
     * - Access public content
     */
    USER("Regular User", "Basic platform access with project creation and collaboration"),
    
    /**
     * Moderator with enhanced administrative capabilities.
     * 
     * Permissions:
     * - All USER permissions
     * - Moderate user-generated content
     * - Manage reported issues
     * - Access to moderation tools
     * - View platform analytics
     */
    MODERATOR("Moderator", "Enhanced access with content moderation capabilities"),
    
    /**
     * Administrator with full platform access.
     * 
     * Permissions:
     * - All MODERATOR permissions
     * - Full user management
     * - System configuration
     * - Platform maintenance
     * - Access to all content and settings
     */
    ADMIN("Administrator", "Full platform access with all administrative privileges");

    private final String displayName;
    private final String description;

    /**
     * Constructor for UserRole enum.
     * 
     * @param displayName The human-readable name for the role
     * @param description The description of the role's capabilities
     */
    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Gets the display name of the role.
     * 
     * @return The human-readable role name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Gets the description of the role.
     * 
     * @return The role description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Checks if this role has higher or equal privileges than the specified role.
     * 
     * @param other The role to compare against
     * @return true if this role has higher or equal privileges
     */
    public boolean hasPrivilegesOf(UserRole other) {
        return this.ordinal() >= other.ordinal();
    }

    /**
     * Checks if this role is administrative (MODERATOR or ADMIN).
     * 
     * @return true if the role has administrative privileges
     */
    public boolean isAdministrative() {
        return this == MODERATOR || this == ADMIN;
    }

    /**
     * Gets the default role for new users.
     * 
     * @return The default user role
     */
    public static UserRole getDefaultRole() {
        return USER;
    }
}