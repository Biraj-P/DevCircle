package com.devcircle.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * ProjectCollaborator entity representing the relationship between a user and a project.
 * 
 * This entity manages the many-to-many relationship between users and projects,
 * including access level permissions and collaboration status. It implements
 * soft deletion to maintain audit trails and supports access level modifications.
 * 
 * Features:
 * - Access level-based permissions
 * - Soft deletion for audit trails
 * - Collaboration activity tracking
 * - Permission validation and updates
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Entity
@Table(name = "project_collaborators", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "user_id"}),
       indexes = {
           @Index(name = "idx_collaborator_project", columnList = "project_id"),
           @Index(name = "idx_collaborator_user", columnList = "user_id"),
           @Index(name = "idx_collaborator_access", columnList = "access_level"),
           @Index(name = "idx_collaborator_added", columnList = "addedAt")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectCollaborator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false)
    private AccessLevel accessLevel;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime addedAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    private LocalDateTime deactivatedAt;

    /**
     * Convenience method for isActive check.
     * 
     * @return true if the collaborator is active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "added_by")
    private User addedBy;

    /**
     * Checks if the collaborator has read access to the project.
     * 
     * @return true if the collaborator can read project content
     */
    public boolean hasReadAccess() {
        return isActive && accessLevel.canRead();
    }

    /**
     * Checks if the collaborator has write access to the project.
     * 
     * @return true if the collaborator can modify project content
     */
    public boolean hasWriteAccess() {
        return isActive && accessLevel.canWrite();
    }

    /**
     * Checks if the collaborator has administrative access to the project.
     * 
     * @return true if the collaborator can administer the project
     */
    public boolean hasAdminAccess() {
        return isActive && accessLevel.canAdminister();
    }

    /**
     * Checks if the collaborator can perform a specific action.
     * 
     * @param requiredLevel The minimum access level required for the action
     * @return true if the collaborator has sufficient access
     */
    public boolean canPerform(AccessLevel requiredLevel) {
        return isActive && accessLevel.hasPrivilegesOf(requiredLevel);
    }

    /**
     * Checks if the collaborator can manage other collaborators.
     * 
     * @return true if the collaborator can manage others
     */
    public boolean canManageCollaborators() {
        return isActive && accessLevel.canManageCollaborators();
    }

    /**
     * Checks if the collaborator can modify project settings.
     * 
     * @return true if the collaborator can modify settings
     */
    public boolean canModifySettings() {
        return isActive && accessLevel.canModifySettings();
    }

    /**
     * Checks if the collaborator can participate in real-time collaboration.
     * 
     * @return true if the collaborator can collaborate in real-time
     */
    public boolean canCollaborate() {
        return isActive && accessLevel.canCollaborate();
    }

    /**
     * Updates the collaborator's access level.
     * 
     * @param newAccessLevel The new access level to assign
     */
    public void updateAccessLevel(AccessLevel newAccessLevel) {
        this.accessLevel = newAccessLevel;
    }

    /**
     * Deactivates the collaboration (soft delete).
     * This preserves the audit trail while removing active access.
     * 
     * @return true if the collaborator was successfully deactivated
     */
    public boolean deactivate() {
        if (this.isActive) {
            this.isActive = false;
            this.deactivatedAt = LocalDateTime.now();
            return true;
        }
        return false;
    }

    /**
     * Reactivates the collaboration.
     * 
     * @return true if the collaborator was successfully reactivated
     */
    public boolean reactivate() {
        if (!this.isActive) {
            this.isActive = true;
            this.deactivatedAt = null;
            return true;
        }
        return false;
    }

    /**
     * Gets the duration of the collaboration.
     * 
     * @return The duration from addition to now (or deactivation)
     */
    public java.time.Duration getCollaborationDuration() {
        LocalDateTime endTime = isActive ? LocalDateTime.now() : deactivatedAt;
        return java.time.Duration.between(addedAt, endTime);
    }

    /**
     * Gets the collaboration duration in days.
     * 
     * @return The number of days as a collaborator
     */
    public long getCollaborationDurationDays() {
        return getCollaborationDuration().toDays();
    }

    /**
     * Checks if this collaborator can perform an action on another collaborator.
     * 
     * @param targetCollaborator The collaborator to perform action on
     * @param action The action to perform
     * @return true if the action is allowed
     */
    public boolean canPerformActionOn(ProjectCollaborator targetCollaborator, CollaboratorAction action) {
        if (!this.isActive || !targetCollaborator.isActive) {
            return false;
        }

        // Can't perform actions on yourself (except view)
        if (this.equals(targetCollaborator) && action != CollaboratorAction.VIEW_PROFILE) {
            return false;
        }

        switch (action) {
            case VIEW_PROFILE:
                return true; // All collaborators can view each other
                
            case MODIFY_ACCESS:
                // Can only modify access if you're admin and target has lower access
                return this.hasAdminAccess() && 
                       this.accessLevel.ordinal() > targetCollaborator.accessLevel.ordinal();
                
            case REMOVE_COLLABORATOR:
                // Can only remove if you're admin and target is not admin
                return this.hasAdminAccess() && 
                       !targetCollaborator.hasAdminAccess();
                
            default:
                return false;
        }
    }

    /**
     * Gets a human-readable representation of the collaboration duration.
     * 
     * @return Formatted duration string
     */
    public String getFormattedDuration() {
        long days = getCollaborationDurationDays();
        
        if (days == 0) {
            return "Today";
        } else if (days == 1) {
            return "1 day";
        } else if (days < 30) {
            return days + " days";
        } else if (days < 365) {
            long months = days / 30;
            return months + " month" + (months != 1 ? "s" : "");
        } else {
            long years = days / 365;
            return years + " year" + (years != 1 ? "s" : "");
        }
    }

    /**
     * Checks if the collaboration is recent (within the last 7 days).
     * 
     * @return true if the collaboration started recently
     */
    public boolean isRecentCollaboration() {
        return getCollaborationDurationDays() <= 7;
    }

    /**
     * Checks if this is a long-term collaboration (more than 30 days).
     * 
     * @return true if the collaboration is long-term
     */
    public boolean isLongTermCollaboration() {
        return getCollaborationDurationDays() > 30;
    }

    /**
     * Enumeration of possible actions that can be performed on collaborators.
     */
    public enum CollaboratorAction {
        VIEW_PROFILE,
        MODIFY_ACCESS,
        REMOVE_COLLABORATOR
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectCollaborator)) return false;
        ProjectCollaborator that = (ProjectCollaborator) o;
        return project != null && user != null && 
               project.equals(that.project) && user.equals(that.user);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ProjectCollaborator{" +
                "id=" + id +
                ", accessLevel=" + accessLevel +
                ", isActive=" + isActive +
                ", addedAt=" + addedAt +
                ", duration=" + getFormattedDuration() +
                "}";
    }
}