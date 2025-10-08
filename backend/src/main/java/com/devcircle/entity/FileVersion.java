package com.devcircle.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * FileVersion entity representing a version snapshot of a project file.
 * 
 * This entity implements version control for project files, storing
 * historical snapshots of file content and metadata. It supports:
 * - Content versioning with hash-based change detection
 * - Author tracking for each version
 * - Commit messages for version context
 * - File size tracking per version
 * - Temporal ordering of versions
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Entity
@Table(name = "file_versions", indexes = {
    @Index(name = "idx_version_file", columnList = "file_id"),
    @Index(name = "idx_version_hash", columnList = "version_hash"),
    @Index(name = "idx_version_author", columnList = "author_id"),
    @Index(name = "idx_version_created", columnList = "createdAt")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private ProjectFile file;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "version_hash", nullable = false, length = 64)
    private String versionHash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(length = 500)
    private String commitMessage;

    @Column(nullable = false)
    @Builder.Default
    private Long fileSize = 0L;

    /**
     * Compares this version with another version to identify differences.
     * 
     * @param other The other version to compare with
     * @return A FileDiff object representing the differences
     */
    public FileDiff compareWith(FileVersion other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot compare with null version");
        }

        return FileDiff.builder()
                .fromVersion(other)
                .toVersion(this)
                .fromContent(other.content)
                .toContent(this.content)
                .sizeDifference(this.fileSize - other.fileSize)
                .build();
    }

    /**
     * Checks if this version has the same content as another version.
     * 
     * @param other The other version to compare
     * @return true if the content is identical
     */
    public boolean hasSameContentAs(FileVersion other) {
        return other != null && this.versionHash.equals(other.versionHash);
    }

    /**
     * Gets the version number based on creation order within the file.
     * Note: This is a computed property and would typically be calculated
     * in the service layer or via a database query.
     * 
     * @return The version number (1-based)
     */
    public int getVersionNumber() {
        // This would be calculated by counting versions created before this one
        // Implementation would be in the service layer
        throw new UnsupportedOperationException("Version number calculation should be done in service layer");
    }

    /**
     * Checks if this is the latest version of the file.
     * Note: This would typically be determined in the service layer.
     * 
     * @return true if this is the latest version
     */
    public boolean isLatestVersion() {
        // This would be determined by comparing with other versions
        // Implementation would be in the service layer
        throw new UnsupportedOperationException("Latest version check should be done in service layer");
    }

    /**
     * Gets the time elapsed since this version was created.
     * 
     * @return Duration since creation
     */
    public java.time.Duration getAgeFromNow() {
        return java.time.Duration.between(createdAt, LocalDateTime.now());
    }

    /**
     * Gets a human-readable representation of the version age.
     * 
     * @return Formatted age string
     */
    public String getFormattedAge() {
        java.time.Duration age = getAgeFromNow();
        long days = age.toDays();
        long hours = age.toHours() % 24;
        long minutes = age.toMinutes() % 60;

        if (days > 0) {
            return days + " day" + (days != 1 ? "s" : "") + " ago";
        } else if (hours > 0) {
            return hours + " hour" + (hours != 1 ? "s" : "") + " ago";
        } else if (minutes > 0) {
            return minutes + " minute" + (minutes != 1 ? "s" : "") + " ago";
        } else {
            return "Just now";
        }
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
     * Gets a short version of the commit message for display purposes.
     * 
     * @param maxLength The maximum length of the short message
     * @return Truncated commit message
     */
    public String getShortCommitMessage(int maxLength) {
        if (commitMessage == null || commitMessage.length() <= maxLength) {
            return commitMessage;
        }
        return commitMessage.substring(0, maxLength - 3) + "...";
    }

    /**
     * Gets a short version of the version hash for display.
     * 
     * @return First 8 characters of the hash
     */
    public String getShortHash() {
        return versionHash.length() >= 8 ? versionHash.substring(0, 8) : versionHash;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FileVersion)) return false;
        FileVersion that = (FileVersion) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "FileVersion{" +
                "id=" + id +
                ", versionHash='" + getShortHash() + '\'' +
                ", fileSize=" + fileSize +
                ", createdAt=" + createdAt +
                ", commitMessage='" + getShortCommitMessage(30) + '\'' +
                "}";
    }

    /**
     * Inner class representing differences between two file versions.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileDiff {
        private FileVersion fromVersion;
        private FileVersion toVersion;
        private String fromContent;
        private String toContent;
        private Long sizeDifference;
        private java.util.List<LineChange> lineChanges;

        /**
         * Calculates the percentage of content that changed.
         * 
         * @return Change percentage (0-100)
         */
        public double getChangePercentage() {
            if (fromContent == null || fromContent.isEmpty()) {
                return toContent != null && !toContent.isEmpty() ? 100.0 : 0.0;
            }

            int fromLength = fromContent.length();
            int toLength = toContent != null ? toContent.length() : 0;
            int maxLength = Math.max(fromLength, toLength);

            if (maxLength == 0) return 0.0;

            // Simple change calculation based on length difference
            // A more sophisticated diff algorithm could be implemented
            return Math.abs(sizeDifference.doubleValue()) / maxLength * 100.0;
        }

        /**
         * Inner class representing a line change in the diff.
         */
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class LineChange {
            private int lineNumber;
            private String oldContent;
            private String newContent;
            private ChangeType changeType;

            public enum ChangeType {
                ADDED, DELETED, MODIFIED
            }
        }
    }
}