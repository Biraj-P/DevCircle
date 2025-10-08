package com.devcircle.entity;

/**
 * Enumeration representing team member roles in the DevCircle platform.
 * 
 * This enum defines the different levels of access and permissions that team
 * members can have. The roles are hierarchical, with each role inheriting
 * the permissions of the roles below it.
 * 
 * Role hierarchy (from lowest to highest):
 * VIEWER -> EDITOR -> ADMIN -> OWNER
 * 
 * Note: OWNER is typically not used in TeamMember entities as the owner
 * is tracked separately in the Team entity.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
public enum TeamRole {
    
    /**
     * Viewer with read-only access to team resources.
     * 
     * Permissions:
     * - View team projects
     * - View team member list
     * - Read-only access to shared files
     * - Cannot modify team or project settings
     */
    VIEWER("Viewer", "Read-only access to team resources"),
    
    /**
     * Editor with content modification capabilities.
     * 
     * Permissions:
     * - All VIEWER permissions
     * - Edit shared project files
     * - Create new files in team projects
     * - Collaborate in real-time editing sessions
     * - Cannot manage team members or project settings
     */
    EDITOR("Editor", "Content modification access with collaboration capabilities"),
    
    /**
     * Administrator with team and project management capabilities.
     * 
     * Permissions:
     * - All EDITOR permissions
     * - Invite new team members
     * - Modify member roles (except owner)
     * - Create and manage team projects
     * - Configure project settings
     * - Remove team members (except owner)
     */
    ADMIN("Administrator", "Team and project management with member administration"),
    
    /**
     * Owner with full team control.
     * 
     * Permissions:
     * - All ADMIN permissions
     * - Delete the team
     * - Transfer team ownership
     * - Remove admin members
     * - Full control over all team aspects
     * 
     * Note: This role is primarily for reference. Actual ownership
     * is tracked in the Team entity's owner field.
     */
    OWNER("Owner", "Full team control with ownership privileges");

    private final String displayName;
    private final String description;

    /**
     * Constructor for TeamRole enum.
     * 
     * @param displayName The human-readable name for the role
     * @param description The description of the role's capabilities
     */
    TeamRole(String displayName, String description) {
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
    public boolean hasPrivilegesOf(TeamRole other) {
        return this.ordinal() >= other.ordinal();
    }

    /**
     * Checks if this role can manage team members.
     * 
     * @return true if the role can manage members (ADMIN or OWNER)
     */
    public boolean canManageMembers() {
        return this == ADMIN || this == OWNER;
    }

    /**
     * Checks if this role can edit content.
     * 
     * @return true if the role can edit content (EDITOR, ADMIN, or OWNER)
     */
    public boolean canEditContent() {
        return this.ordinal() >= EDITOR.ordinal();
    }

    /**
     * Checks if this role has administrative privileges.
     * 
     * @return true if the role is ADMIN or OWNER
     */
    public boolean isAdministrative() {
        return this == ADMIN || this == OWNER;
    }

    /**
     * Gets the default role for new team members.
     * 
     * @return The default team member role
     */
    public static TeamRole getDefaultRole() {
        return VIEWER;
    }

    /**
     * Gets the role to assign to team creators.
     * 
     * @return The role for team creators
     */
    public static TeamRole getCreatorRole() {
        return OWNER;
    }
}