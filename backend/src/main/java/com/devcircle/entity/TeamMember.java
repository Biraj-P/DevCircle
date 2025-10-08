package com.devcircle.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * TeamMember entity representing the relationship between a user and a team.
 * 
 * This entity manages the many-to-many relationship between users and teams,
 * including role-based permissions and membership status. It implements
 * soft deletion to maintain audit trails.
 * 
 * Features:
 * - Role-based access control
 * - Soft deletion for audit trails
 * - Membership activity tracking
 * - Permission validation
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Entity
@Table(name = "team_members", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"team_id", "user_id"}),
       indexes = {
           @Index(name = "idx_team_member_team", columnList = "team_id"),
           @Index(name = "idx_team_member_user", columnList = "user_id"),
           @Index(name = "idx_team_member_role", columnList = "role")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeamRole role;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    private LocalDateTime deactivatedAt;

    /**
     * Convenience method for isActive check.
     * 
     * @return true if the member is active
     */
    public boolean isActive() {
        return Boolean.TRUE.equals(isActive);
    }

    /**
     * Checks if the member has the specified permission level.
     * 
     * @param requiredRole The minimum required role
     * @return true if the member has the required role or higher
     */
    public boolean hasPermission(TeamRole requiredRole) {
        return isActive && role.hasPrivilegesOf(requiredRole);
    }

    /**
     * Checks if the member can edit content in the team.
     * 
     * @return true if the member can edit content
     */
    public boolean canEditContent() {
        return isActive && role.canEditContent();
    }

    /**
     * Checks if the member can manage other team members.
     * 
     * @return true if the member can manage members
     */
    public boolean canManageMembers() {
        return isActive && role.canManageMembers();
    }

    /**
     * Checks if the member has administrative privileges.
     * 
     * @return true if the member is an admin
     */
    public boolean isAdmin() {
        return isActive && role.isAdministrative();
    }

    /**
     * Updates the member's role.
     * 
     * @param newRole The new role to assign
     * @throws IllegalArgumentException if trying to assign OWNER role
     */
    public void updateRole(TeamRole newRole) {
        if (newRole == TeamRole.OWNER) {
            throw new IllegalArgumentException("Cannot assign OWNER role to team member");
        }
        this.role = newRole;
    }

    /**
     * Deactivates the team membership.
     * This is a soft delete operation that preserves audit trails.
     * 
     * @return true if the member was successfully deactivated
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
     * Reactivates the team membership.
     * 
     * @return true if the member was successfully reactivated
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
     * Gets the duration of the membership.
     * 
     * @return The duration from joining to now (or deactivation)
     */
    public long getMembershipDurationDays() {
        LocalDateTime endTime = isActive ? LocalDateTime.now() : deactivatedAt;
        return java.time.Duration.between(joinedAt, endTime).toDays();
    }

    /**
     * Checks if this member can perform an action on another member.
     * 
     * @param targetMember The member to perform action on
     * @param action The action to perform
     * @return true if the action is allowed
     */
    public boolean canPerformActionOn(TeamMember targetMember, MemberAction action) {
        if (!this.isActive || !targetMember.isActive) {
            return false;
        }

        switch (action) {
            case VIEW_PROFILE:
                return true; // All active members can view each other
                
            case MODIFY_ROLE:
                // Can only modify role if you're admin and target is not admin, or you're owner
                return this.canManageMembers() && 
                       (this.role.ordinal() > targetMember.role.ordinal());
                
            case REMOVE_MEMBER:
                // Can only remove if you're admin and target is not admin/owner
                return this.canManageMembers() && 
                       targetMember.role != TeamRole.ADMIN &&
                       targetMember.role != TeamRole.OWNER;
                
            default:
                return false;
        }
    }

    /**
     * Enumeration of possible actions that can be performed on team members.
     */
    public enum MemberAction {
        VIEW_PROFILE,
        MODIFY_ROLE,
        REMOVE_MEMBER
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TeamMember)) return false;
        TeamMember that = (TeamMember) o;
        return user != null && team != null && 
               user.equals(that.user) && team.equals(that.team);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "TeamMember{" +
                "id=" + id +
                ", role=" + role +
                ", isActive=" + isActive +
                ", joinedAt=" + joinedAt +
                "}";
    }
}