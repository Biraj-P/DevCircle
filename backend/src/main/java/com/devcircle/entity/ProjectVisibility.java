package com.devcircle.entity;

/**
 * Enumeration representing project visibility levels in the DevCircle platform.
 * 
 * This enum defines who can access and view projects, providing different
 * levels of privacy and collaboration control.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
public enum ProjectVisibility {
    
    /**
     * Public projects are visible to all users.
     * 
     * Characteristics:
     * - Anyone can view the project
     * - Project appears in public listings
     * - Can be discovered through search
     * - Suitable for open-source projects
     */
    PUBLIC("Public", "Visible to all users", true),
    
    /**
     * Private projects are only visible to the owner and explicit collaborators.
     * 
     * Characteristics:
     * - Only owner and collaborators can access
     * - Does not appear in public listings
     * - Not discoverable through search by non-collaborators
     * - Default for new projects
     */
    PRIVATE("Private", "Visible only to owner and collaborators", false),
    
    /**
     * Team-only projects are visible to all team members.
     * 
     * Characteristics:
     * - Visible to all members of the associated team
     * - Does not appear in public listings
     * - Can be discovered by team members only
     * - Useful for team-internal projects
     */
    TEAM_ONLY("Team Only", "Visible to team members only", false);

    private final String displayName;
    private final String description;
    private final boolean isPublic;

    /**
     * Constructor for ProjectVisibility enum.
     * 
     * @param displayName The human-readable name for the visibility level
     * @param description The description of the visibility level
     * @param isPublic Whether this visibility level makes the project public
     */
    ProjectVisibility(String displayName, String description, boolean isPublic) {
        this.displayName = displayName;
        this.description = description;
        this.isPublic = isPublic;
    }

    /**
     * Gets the display name of the visibility level.
     * 
     * @return The human-readable visibility name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Gets the description of the visibility level.
     * 
     * @return The visibility description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Checks if this visibility level makes the project publicly accessible.
     * 
     * @return true if the project is public
     */
    public boolean isPublic() {
        return isPublic;
    }

    /**
     * Checks if this visibility level restricts access to specific users.
     * 
     * @return true if access is restricted
     */
    public boolean isRestricted() {
        return !isPublic;
    }

    /**
     * Gets the default visibility for new projects.
     * 
     * @return The default project visibility
     */
    public static ProjectVisibility getDefault() {
        return PRIVATE;
    }

    /**
     * Gets the most restrictive visibility level.
     * 
     * @return The most restrictive visibility
     */
    public static ProjectVisibility getMostRestrictive() {
        return PRIVATE;
    }

    /**
     * Gets the least restrictive visibility level.
     * 
     * @return The least restrictive visibility
     */
    public static ProjectVisibility getLeastRestrictive() {
        return PUBLIC;
    }
}