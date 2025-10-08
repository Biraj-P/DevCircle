package com.devcircle.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Team entity representing a collaborative team in the DevCircle platform.
 * 
 * Teams allow users to organize into groups for better collaboration and
 * project management. Each team has an owner and multiple members with
 * different roles and permissions.
 * 
 * Features:
 * - Hierarchical role-based access control
 * - Project sharing within teams
 * - Member management capabilities
 * - Activity tracking
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Entity
@Table(name = "teams", indexes = {
    @Index(name = "idx_team_name", columnList = "name"),
    @Index(name = "idx_team_owner", columnList = "owner_id"),
    @Index(name = "idx_team_created_at", columnList = "createdAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Team name is required")
    @Size(min = 2, max = 100, message = "Team name must be between 2 and 100 characters")
    private String name;

    @Column(length = 500)
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<TeamMember> members = new HashSet<>();

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Project> projects = new HashSet<>();

    /**
     * Adds a new member to the team with the specified role.
     * 
     * @param user The user to add as a team member
     * @param role The role to assign to the member
     * @return The created TeamMember entity
     * @throws IllegalArgumentException if the user is already a member
     */
    public TeamMember addMember(User user, TeamRole role) {
        if (isMember(user)) {
            throw new IllegalArgumentException("User is already a member of this team");
        }

        TeamMember teamMember = TeamMember.builder()
                .user(user)
                .team(this)
                .role(role)
                .isActive(true)
                .build();

        this.members.add(teamMember);
        return teamMember;
    }

    /**
     * Removes a member from the team.
     * 
     * @param user The user to remove from the team
     * @return true if the member was removed, false if they weren't a member
     * @throws IllegalArgumentException if trying to remove the team owner
     */
    public boolean removeMember(User user) {
        if (user.equals(this.owner)) {
            throw new IllegalArgumentException("Cannot remove the team owner");
        }

        return this.members.removeIf(member -> 
            member.getUser().equals(user) && member.deactivate());
    }

    /**
     * Updates the role of an existing team member.
     * 
     * @param user The user whose role should be updated
     * @param newRole The new role to assign
     * @return true if the role was updated, false if the user is not a member
     * @throws IllegalArgumentException if trying to change the owner's role
     */
    public boolean updateMemberRole(User user, TeamRole newRole) {
        if (user.equals(this.owner)) {
            throw new IllegalArgumentException("Cannot change the role of the team owner");
        }

        return this.members.stream()
                .filter(member -> member.getUser().equals(user) && member.isActive())
                .findFirst()
                .map(member -> {
                    member.updateRole(newRole);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Gets all active members of the team.
     * 
     * @return Set of active team members
     */
    public Set<TeamMember> getActiveMembers() {
        return this.members.stream()
                .filter(TeamMember::isActive)
                .collect(Collectors.toSet());
    }

    /**
     * Gets all members with a specific role.
     * 
     * @param role The role to filter by
     * @return Set of team members with the specified role
     */
    public Set<TeamMember> getMembersByRole(TeamRole role) {
        return getActiveMembers().stream()
                .filter(member -> member.getRole() == role)
                .collect(Collectors.toSet());
    }

    /**
     * Checks if a user is a member of this team.
     * 
     * @param user The user to check
     * @return true if the user is an active member
     */
    public boolean isMember(User user) {
        return getActiveMembers().stream()
                .anyMatch(member -> member.getUser().equals(user));
    }

    /**
     * Checks if a user is the owner of this team.
     * 
     * @param user The user to check
     * @return true if the user is the team owner
     */
    public boolean isOwner(User user) {
        return this.owner.equals(user);
    }

    /**
     * Checks if a user has a specific role or higher in this team.
     * 
     * @param user The user to check
     * @param requiredRole The minimum required role
     * @return true if the user has the required role or higher
     */
    public boolean hasRole(User user, TeamRole requiredRole) {
        if (isOwner(user)) {
            return true; // Owner has all permissions
        }

        return getActiveMembers().stream()
                .filter(member -> member.getUser().equals(user))
                .findFirst()
                .map(member -> member.getRole().hasPrivilegesOf(requiredRole))
                .orElse(false);
    }

    /**
     * Gets the total number of active members including the owner.
     * 
     * @return The count of active members
     */
    public int getMemberCount() {
        return getActiveMembers().size() + 1; // +1 for the owner
    }

    /**
     * Gets the total number of projects owned by this team.
     * 
     * @return The count of team projects
     */
    public int getProjectCount() {
        return this.projects.size();
    }

    /**
     * Deactivates the team.
     * This is a soft delete operation.
     */
    public void deactivate() {
        this.isActive = false;
        // Deactivate all members
        this.members.forEach(TeamMember::deactivate);
    }

    /**
     * Activates the team.
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Updates the team information.
     * 
     * @param name The new team name
     * @param description The new team description
     */
    public void updateInfo(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Transfers ownership of the team to another member.
     * 
     * @param newOwner The new owner (must be an existing member)
     * @throws IllegalArgumentException if the new owner is not a member
     */
    public void transferOwnership(User newOwner) {
        if (!isMember(newOwner)) {
            throw new IllegalArgumentException("New owner must be an existing team member");
        }

        // Remove the new owner from regular members
        this.members.removeIf(member -> member.getUser().equals(newOwner));
        
        // Add the current owner as a regular admin member
        if (!this.owner.equals(newOwner)) {
            addMember(this.owner, TeamRole.ADMIN);
        }

        this.owner = newOwner;
    }
}