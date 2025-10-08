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
 * Project entity representing a coding project in the DevCircle platform.
 * 
 * This entity manages coding projects with features including:
 * - File management and organization
 * - Collaboration and access control
 * - Team integration
 * - Version tracking
 * - Real-time editing capabilities
 * 
 * The entity follows SOLID principles with clear separation of concerns
 * and dependency inversion through service layer interactions.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Entity
@Table(name = "projects", indexes = {
    @Index(name = "idx_project_name", columnList = "name"),
    @Index(name = "idx_project_owner", columnList = "owner_id"),
    @Index(name = "idx_project_team", columnList = "team_id"),
    @Index(name = "idx_project_visibility", columnList = "visibility"),
    @Index(name = "idx_project_language", columnList = "language"),
    @Index(name = "idx_project_created_at", columnList = "createdAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Project name is required")
    @Size(min = 1, max = 100, message = "Project name must be between 1 and 100 characters")
    private String name;

    @Column(length = 1000)
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProjectVisibility visibility = ProjectVisibility.PRIVATE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ProgrammingLanguage language = ProgrammingLanguage.JAVASCRIPT;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime lastModifiedAt;

    // Relationships
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<ProjectFile> files = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<ProjectCollaborator> collaborators = new HashSet<>();

    /**
     * Creates a new file in the project.
     * 
     * @param fileName The name of the file
     * @param filePath The path of the file within the project
     * @param content The initial content of the file
     * @param creator The user creating the file
     * @return The created ProjectFile entity
     * @throws IllegalArgumentException if a file already exists at the path
     */
    public ProjectFile createFile(String fileName, String filePath, String content, User creator) {
        // Check if file already exists
        if (getFileByPath(filePath).isPresent()) {
            throw new IllegalArgumentException("File already exists at path: " + filePath);
        }

        ProjectFile file = ProjectFile.builder()
                .fileName(fileName)
                .filePath(filePath)
                .content(content)
                .project(this)
                .createdBy(creator)
                .lastModifiedBy(creator)
                .mimeType(language.getMimeType())
                .fileSize((long) content.length())
                .build();

        this.files.add(file);
        return file;
    }

    /**
     * Deletes a file from the project.
     * 
     * @param filePath The path of the file to delete
     * @return true if the file was deleted, false if it didn't exist
     */
    public boolean deleteFile(String filePath) {
        return this.files.removeIf(file -> file.getFilePath().equals(filePath));
    }

    /**
     * Gets a file by its path.
     * 
     * @param filePath The path of the file
     * @return Optional containing the file if found
     */
    public java.util.Optional<ProjectFile> getFileByPath(String filePath) {
        return this.files.stream()
                .filter(file -> file.getFilePath().equals(filePath))
                .findFirst();
    }

    /**
     * Shares the project with a user at the specified access level.
     * 
     * @param user The user to share with
     * @param accessLevel The access level to grant
     * @return The created ProjectCollaborator entity
     * @throws IllegalArgumentException if the user is already a collaborator
     */
    public ProjectCollaborator shareWithUser(User user, AccessLevel accessLevel) {
        // Check if user is already a collaborator
        if (isCollaborator(user)) {
            throw new IllegalArgumentException("User is already a collaborator on this project");
        }

        // Owner doesn't need to be added as collaborator
        if (user.equals(this.owner)) {
            throw new IllegalArgumentException("Project owner doesn't need to be added as collaborator");
        }

        ProjectCollaborator collaborator = ProjectCollaborator.builder()
                .project(this)
                .user(user)
                .accessLevel(accessLevel)
                .isActive(true)
                .build();

        this.collaborators.add(collaborator);
        return collaborator;
    }

    /**
     * Removes a collaborator from the project.
     * 
     * @param user The user to remove
     * @return true if the collaborator was removed
     */
    public boolean removeCollaborator(User user) {
        return this.collaborators.removeIf(collaborator -> 
            collaborator.getUser().equals(user) && collaborator.deactivate());
    }

    /**
     * Updates a collaborator's access level.
     * 
     * @param user The user whose access to update
     * @param newAccessLevel The new access level
     * @return true if the access level was updated
     */
    public boolean updateCollaboratorAccess(User user, AccessLevel newAccessLevel) {
        return this.collaborators.stream()
                .filter(collaborator -> collaborator.getUser().equals(user) && collaborator.isActive())
                .findFirst()
                .map(collaborator -> {
                    collaborator.updateAccessLevel(newAccessLevel);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Checks if a user is a collaborator on this project.
     * 
     * @param user The user to check
     * @return true if the user is an active collaborator
     */
    public boolean isCollaborator(User user) {
        return getActiveCollaborators().stream()
                .anyMatch(collaborator -> collaborator.getUser().equals(user));
    }

    /**
     * Checks if a user is the owner of this project.
     * 
     * @param user The user to check
     * @return true if the user is the project owner
     */
    public boolean isOwner(User user) {
        return this.owner.equals(user);
    }

    /**
     * Checks if a user has access to this project.
     * 
     * @param user The user to check
     * @return true if the user has access (owner, collaborator, or public project)
     */
    public boolean hasAccess(User user) {
        if (isOwner(user) || isCollaborator(user)) {
            return true;
        }

        // Check team access for team-only projects
        if (visibility == ProjectVisibility.TEAM_ONLY && team != null) {
            return team.isMember(user) || team.isOwner(user);
        }

        // Public projects are accessible to all
        return visibility == ProjectVisibility.PUBLIC;
    }

    /**
     * Gets the access level for a specific user.
     * 
     * @param user The user to check
     * @return The user's access level, or null if no access
     */
    public AccessLevel getUserAccessLevel(User user) {
        if (isOwner(user)) {
            return AccessLevel.ADMIN; // Owner has admin access
        }

        return getActiveCollaborators().stream()
                .filter(collaborator -> collaborator.getUser().equals(user))
                .findFirst()
                .map(ProjectCollaborator::getAccessLevel)
                .orElse(visibility == ProjectVisibility.PUBLIC ? AccessLevel.READ_ONLY : null);
    }

    /**
     * Checks if a user has the required access level for this project.
     * 
     * @param user The user to check
     * @param requiredLevel The required access level
     * @return true if the user has the required access level or higher
     */
    public boolean hasAccessLevel(User user, AccessLevel requiredLevel) {
        AccessLevel userLevel = getUserAccessLevel(user);
        return userLevel != null && userLevel.hasPrivilegesOf(requiredLevel);
    }

    /**
     * Gets all active collaborators.
     * 
     * @return Set of active project collaborators
     */
    public Set<ProjectCollaborator> getActiveCollaborators() {
        return this.collaborators.stream()
                .filter(ProjectCollaborator::isActive)
                .collect(Collectors.toSet());
    }

    /**
     * Gets the total number of collaborators including the owner.
     * 
     * @return The count of collaborators
     */
    public int getCollaboratorCount() {
        return getActiveCollaborators().size() + 1; // +1 for the owner
    }

    /**
     * Gets the total number of files in the project.
     * 
     * @return The count of files
     */
    public int getFileCount() {
        return this.files.size();
    }

    /**
     * Deactivates the project.
     * This is a soft delete operation.
     */
    public void deactivate() {
        this.isActive = false;
        // Deactivate all collaborators
        this.collaborators.forEach(ProjectCollaborator::deactivate);
    }

    /**
     * Activates the project.
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Updates the project information.
     * 
     * @param name The new project name
     * @param description The new project description
     * @param visibility The new visibility setting
     * @param language The new primary language
     */
    public void updateInfo(String name, String description, ProjectVisibility visibility, 
                          ProgrammingLanguage language) {
        this.name = name;
        this.description = description;
        this.visibility = visibility;
        this.language = language;
    }

    /**
     * Transfers ownership of the project to another user.
     * 
     * @param newOwner The new owner
     * @throws IllegalArgumentException if the new owner is not a collaborator
     */
    public void transferOwnership(User newOwner) {
        if (!isCollaborator(newOwner)) {
            throw new IllegalArgumentException("New owner must be an existing collaborator");
        }

        // Remove the new owner from collaborators
        removeCollaborator(newOwner);
        
        // Add the current owner as an admin collaborator
        shareWithUser(this.owner, AccessLevel.ADMIN);

        this.owner = newOwner;
    }

    /**
     * Gets the project's file structure as a tree representation.
     * This method would typically be implemented in a service layer
     * to build a hierarchical structure of files and folders.
     * 
     * @return A file tree node representing the project structure
     */
    public FileTreeNode getFileStructure() {
        // This would be implemented in the service layer
        // to build a proper tree structure from flat file paths
        throw new UnsupportedOperationException("File structure building should be done in service layer");
    }

    /**
     * Simple representation of a file tree node.
     * This would be expanded in a proper implementation.
     */
    public static class FileTreeNode {
        private String name;
        private String type; // "file" or "directory"
        private Set<FileTreeNode> children;
        
        // Constructor, getters, setters would be implemented
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Project)) return false;
        Project project = (Project) o;
        return id != null && id.equals(project.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Project{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", visibility=" + visibility +
                ", language=" + language +
                ", isActive=" + isActive +
                "}";
    }
}