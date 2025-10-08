package com.devcircle.entity;

/**
 * Enumeration representing access levels for project collaborators.
 * 
 * This enum defines the different levels of access that users can have
 * when collaborating on projects, controlling what actions they can perform.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
public enum AccessLevel {
    
    /**
     * Read-only access to project resources.
     * 
     * Permissions:
     * - View project files and content
     * - Browse project structure
     * - View project metadata
     * - Access file history and versions
     * - Cannot modify any content
     */
    READ_ONLY("Read Only", "View project content without modification rights", false, false),
    
    /**
     * Read and write access to project content.
     * 
     * Permissions:
     * - All READ_ONLY permissions
     * - Edit and modify project files
     * - Create new files and folders
     * - Delete files (own creations)
     * - Participate in real-time collaboration
     * - Cannot modify project settings
     */
    READ_WRITE("Read Write", "Full content modification with collaboration capabilities", true, false),
    
    /**
     * Administrative access to the project.
     * 
     * Permissions:
     * - All READ_WRITE permissions
     * - Modify project settings and metadata
     * - Manage project collaborators
     * - Configure access levels for others
     * - Delete any project files
     * - Cannot delete the project itself (only owner can)
     */
    ADMIN("Administrator", "Project management with collaborator administration", true, true);

    private final String displayName;
    private final String description;
    private final boolean canWrite;
    private final boolean canAdminister;

    /**
     * Constructor for AccessLevel enum.
     * 
     * @param displayName The human-readable name for the access level
     * @param description The description of the access level's capabilities
     * @param canWrite Whether this access level allows content modification
     * @param canAdminister Whether this access level allows project administration
     */
    AccessLevel(String displayName, String description, boolean canWrite, boolean canAdminister) {
        this.displayName = displayName;
        this.description = description;
        this.canWrite = canWrite;
        this.canAdminister = canAdminister;
    }

    /**
     * Gets the display name of the access level.
     * 
     * @return The human-readable access level name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Gets the description of the access level.
     * 
     * @return The access level description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Checks if this access level allows content modification.
     * 
     * @return true if content can be modified
     */
    public boolean canWrite() {
        return canWrite;
    }

    /**
     * Checks if this access level allows project administration.
     * 
     * @return true if project can be administered
     */
    public boolean canAdminister() {
        return canAdminister;
    }

    /**
     * Checks if this access level allows reading content.
     * All access levels allow reading.
     * 
     * @return true (all levels can read)
     */
    public boolean canRead() {
        return true;
    }

    /**
     * Checks if this access level has higher or equal privileges than the specified level.
     * 
     * @param other The access level to compare against
     * @return true if this level has higher or equal privileges
     */
    public boolean hasPrivilegesOf(AccessLevel other) {
        return this.ordinal() >= other.ordinal();
    }

    /**
     * Checks if this access level can manage collaborators.
     * 
     * @return true if the level can manage collaborators
     */
    public boolean canManageCollaborators() {
        return canAdminister;
    }

    /**
     * Checks if this access level can modify project settings.
     * 
     * @return true if the level can modify settings
     */
    public boolean canModifySettings() {
        return canAdminister;
    }

    /**
     * Checks if this access level can participate in real-time collaboration.
     * 
     * @return true if the level allows real-time collaboration
     */
    public boolean canCollaborate() {
        return canWrite;
    }

    /**
     * Gets the default access level for new collaborators.
     * 
     * @return The default access level
     */
    public static AccessLevel getDefault() {
        return READ_ONLY;
    }

    /**
     * Gets the access level for project creators.
     * Note: Project owners have implicit admin access regardless of this setting.
     * 
     * @return The access level for creators
     */
    public static AccessLevel getCreatorLevel() {
        return ADMIN;
    }

    /**
     * Gets the minimum access level required for a specific action.
     * 
     * @param action The action to check
     * @return The minimum required access level
     */
    public static AccessLevel getRequiredLevelFor(ProjectAction action) {
        switch (action) {
            case READ:
                return READ_ONLY;
            case write:
            case collaborate:
                return READ_WRITE;
            case administer:
            case manage_collaborators:
            case modify_settings:
                return ADMIN;
            default:
                return ADMIN; // Default to highest level for unknown actions
        }
    }

    /**
     * Enumeration of possible project actions.
     */
    public enum ProjectAction {
        READ,
        write,
        collaborate,
        administer,
        manage_collaborators,
        modify_settings
    }
}