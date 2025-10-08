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

/**
 * ProjectFile entity representing a file within a project.
 * 
 * This entity manages individual files in projects with features including:
 * - File content and metadata storage
 * - Version tracking and history
 * - MIME type detection and handling
 * - File size tracking
 * - Modification history
 * 
 * The entity supports both binary and text files with appropriate
 * encoding and storage mechanisms.
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Entity
@Table(name = "project_files", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "file_path"}),
       indexes = {
           @Index(name = "idx_file_project", columnList = "project_id"),
           @Index(name = "idx_file_path", columnList = "file_path"),
           @Index(name = "idx_file_name", columnList = "file_name"),
           @Index(name = "idx_file_modified", columnList = "lastModifiedAt")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name", nullable = false, length = 255)
    @NotBlank(message = "File name is required")
    @Size(max = 255, message = "File name cannot exceed 255 characters")
    private String fileName;

    @Column(name = "file_path", nullable = false, length = 1000)
    @NotBlank(message = "File path is required")
    @Size(max = 1000, message = "File path cannot exceed 1000 characters")
    private String filePath;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 100)
    private String mimeType;

    @Column(nullable = false)
    @Builder.Default
    private Long fileSize = 0L;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_modified_by", nullable = false)
    private User lastModifiedBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime lastModifiedAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // Relationships
    @OneToMany(mappedBy = "file", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<FileVersion> versions = new HashSet<>();

    /**
     * Updates the file content and creates a new version.
     * 
     * @param newContent The new file content
     * @param modifier The user making the modification
     * @param commitMessage Optional commit message for the version
     */
    public void updateContent(String newContent, User modifier, String commitMessage) {
        // Create a version of the current content before updating
        if (this.content != null && !this.content.equals(newContent)) {
            createVersion(commitMessage);
        }

        this.content = newContent;
        this.fileSize = (long) newContent.length();
        this.lastModifiedBy = modifier;
        
        // Update MIME type if it changed
        updateMimeType();
    }

    /**
     * Creates a version snapshot of the current file state.
     * 
     * @param commitMessage The commit message for this version
     * @return The created FileVersion entity
     */
    public FileVersion createVersion(String commitMessage) {
        FileVersion version = FileVersion.builder()
                .file(this)
                .content(this.content)
                .versionHash(generateContentHash(this.content))
                .author(this.lastModifiedBy)
                .commitMessage(commitMessage != null ? commitMessage : "Auto-save")
                .fileSize(this.fileSize)
                .build();

        this.versions.add(version);
        return version;
    }

    /**
     * Gets the file version history ordered by creation date.
     * 
     * @return List of file versions, newest first
     */
    public java.util.List<FileVersion> getHistory() {
        return this.versions.stream()
                .sorted((v1, v2) -> v2.getCreatedAt().compareTo(v1.getCreatedAt()))
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Restores the file to a specific version.
     * 
     * @param version The version to restore to
     * @param modifier The user performing the restoration
     */
    public void restoreToVersion(FileVersion version, User modifier) {
        if (!this.versions.contains(version)) {
            throw new IllegalArgumentException("Version does not belong to this file");
        }

        // Create a version of current state before restoration
        createVersion("Before restoration to version " + version.getId());

        this.content = version.getContent();
        this.fileSize = version.getFileSize();
        this.lastModifiedBy = modifier;
        updateMimeType();
    }

    /**
     * Gets the file extension from the file name.
     * 
     * @return The file extension including the dot, or empty string if no extension
     */
    public String getFileExtension() {
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex) : "";
    }

    /**
     * Updates the MIME type based on the file extension.
     */
    private void updateMimeType() {
        String extension = getFileExtension();
        if (!extension.isEmpty()) {
            ProgrammingLanguage language = ProgrammingLanguage.getByExtension(extension);
            this.mimeType = language.getMimeType();
        } else {
            this.mimeType = "text/plain";
        }
    }

    /**
     * Generates a hash for the file content to detect changes.
     * 
     * @param content The content to hash
     * @return A hash string representing the content
     */
    private String generateContentHash(String content) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(content.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            // Fallback to simple hash code if SHA-256 fails
            return String.valueOf(content.hashCode());
        }
    }

    /**
     * Checks if the file is a text file based on MIME type.
     * 
     * @return true if the file is a text file
     */
    public boolean isTextFile() {
        return mimeType != null && 
               (mimeType.startsWith("text/") || 
                mimeType.contains("json") || 
                mimeType.contains("xml") || 
                mimeType.contains("javascript") || 
                mimeType.contains("typescript"));
    }

    /**
     * Checks if the file is an image based on MIME type.
     * 
     * @return true if the file is an image
     */
    public boolean isImageFile() {
        return mimeType != null && mimeType.startsWith("image/");
    }

    /**
     * Gets the programming language of the file based on extension.
     * 
     * @return The detected programming language
     */
    public ProgrammingLanguage getProgrammingLanguage() {
        return ProgrammingLanguage.getByExtension(getFileExtension());
    }

    /**
     * Gets the file size in a human-readable format.
     * 
     * @return Formatted file size string
     */
    public String getFormattedFileSize() {
        if (fileSize < 1024) {
            return fileSize + " B";
        } else if (fileSize < 1024 * 1024) {
            return String.format("%.1f KB", fileSize / 1024.0);
        } else {
            return String.format("%.1f MB", fileSize / (1024.0 * 1024.0));
        }
    }

    /**
     * Moves the file to a new path within the project.
     * 
     * @param newPath The new file path
     * @param newName The new file name (optional, can be derived from path)
     */
    public void moveTo(String newPath, String newName) {
        this.filePath = newPath;
        if (newName != null && !newName.trim().isEmpty()) {
            this.fileName = newName;
            updateMimeType();
        }
    }

    /**
     * Renames the file.
     * 
     * @param newName The new file name
     */
    public void rename(String newName) {
        this.fileName = newName;
        updateMimeType();
    }

    /**
     * Marks the file as deleted (soft delete).
     */
    public void delete() {
        this.isActive = false;
    }

    /**
     * Restores a deleted file.
     */
    public void restore() {
        this.isActive = true;
    }

    /**
     * Gets the parent directory path.
     * 
     * @return The parent directory path, or "/" for root files
     */
    public String getParentDirectory() {
        int lastSlashIndex = filePath.lastIndexOf('/');
        return lastSlashIndex > 0 ? filePath.substring(0, lastSlashIndex) : "/";
    }

    /**
     * Checks if this file is in the root directory.
     * 
     * @return true if the file is in the root directory
     */
    public boolean isInRootDirectory() {
        return filePath.indexOf('/') == filePath.lastIndexOf('/');
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectFile)) return false;
        ProjectFile that = (ProjectFile) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ProjectFile{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", filePath='" + filePath + '\'' +
                ", fileSize=" + fileSize +
                ", mimeType='" + mimeType + '\'' +
                ", isActive=" + isActive +
                "}";
    }
}