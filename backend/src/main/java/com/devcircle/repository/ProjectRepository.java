package com.devcircle.repository;

import com.devcircle.entity.Project;
import com.devcircle.entity.ProjectVisibility;
import com.devcircle.entity.ProgrammingLanguage;
import com.devcircle.entity.Team;
import com.devcircle.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Project entity operations.
 * 
 * This repository provides comprehensive data access methods for project management,
 * including project search, collaboration queries, and statistics. It supports
 * complex queries for project discovery and access control validation.
 * 
 * Features:
 * - Project ownership and collaboration queries
 * - Visibility-based access control
 * - Advanced search and filtering
 * - Statistical and analytical queries
 * - Team-based project management
 * 
 * @author DevCircle Team
 * @version 1.0.0
 * @since 2025-10-08
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Finds all projects owned by a specific user.
     * 
     * @param owner The project owner
     * @return List of projects owned by the user
     */
    List<Project> findByOwnerAndIsActiveTrue(User owner);

    /**
     * Finds projects owned by a user with pagination.
     * 
     * @param owner The project owner
     * @param pageable Pagination parameters
     * @return Page of projects owned by the user
     */
    Page<Project> findByOwnerAndIsActiveTrue(User owner, Pageable pageable);

    /**
     * Finds all projects associated with a specific team.
     * 
     * @param team The team
     * @return List of team projects
     */
    List<Project> findByTeamAndIsActiveTrue(Team team);

    /**
     * Finds all public projects.
     * 
     * @return List of public projects
     */
    @Query("SELECT p FROM Project p WHERE p.visibility = 'PUBLIC' AND p.isActive = true ORDER BY p.createdAt DESC")
    List<Project> findPublicProjects();

    /**
     * Finds public projects with pagination.
     * 
     * @param pageable Pagination parameters
     * @return Page of public projects
     */
    @Query("SELECT p FROM Project p WHERE p.visibility = 'PUBLIC' AND p.isActive = true")
    Page<Project> findPublicProjects(Pageable pageable);

    /**
     * Finds projects where a user is a collaborator.
     * 
     * @param user The collaborator user
     * @return List of projects where the user collaborates
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.collaborators pc " +
           "WHERE pc.user = :user AND pc.isActive = true AND p.isActive = true")
    List<Project> findByCollaborator(@Param("user") User user);

    /**
     * Finds projects accessible to a user (owned, collaborated, or public).
     * 
     * @param user The user
     * @param pageable Pagination parameters
     * @return Page of accessible projects
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.collaborators pc " +
           "WHERE p.isActive = true AND (" +
           "p.owner = :user OR " +
           "(pc.user = :user AND pc.isActive = true) OR " +
           "p.visibility = 'PUBLIC') " +
           "ORDER BY p.lastModifiedAt DESC")
    Page<Project> findAccessibleProjects(@Param("user") User user, Pageable pageable);

    /**
     * Searches projects by name containing the search term.
     * 
     * @param searchTerm The search term
     * @param pageable Pagination parameters
     * @return Page of matching projects
     */
    @Query("SELECT p FROM Project p WHERE p.isActive = true AND " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Project> findByNameContaining(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Searches projects accessible to a user by name.
     * 
     * @param user The user
     * @param searchTerm The search term
     * @param pageable Pagination parameters
     * @return Page of matching accessible projects
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.collaborators pc " +
           "WHERE p.isActive = true AND " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND (" +
           "p.owner = :user OR " +
           "(pc.user = :user AND pc.isActive = true) OR " +
           "p.visibility = 'PUBLIC')")
    Page<Project> searchAccessibleProjects(@Param("user") User user, 
                                          @Param("searchTerm") String searchTerm, 
                                          Pageable pageable);

    /**
     * Finds projects by programming language.
     * 
     * @param language The programming language
     * @param pageable Pagination parameters
     * @return Page of projects using the specified language
     */
    Page<Project> findByLanguageAndIsActiveTrue(ProgrammingLanguage language, Pageable pageable);

    /**
     * Finds projects by visibility level.
     * 
     * @param visibility The visibility level
     * @param pageable Pagination parameters
     * @return Page of projects with the specified visibility
     */
    Page<Project> findByVisibilityAndIsActiveTrue(ProjectVisibility visibility, Pageable pageable);

    /**
     * Counts projects owned by a user.
     * 
     * @param owner The project owner
     * @return Number of projects owned by the user
     */
    long countByOwnerAndIsActiveTrue(User owner);

    /**
     * Counts projects in a team.
     * 
     * @param team The team
     * @return Number of projects in the team
     */
    long countByTeamAndIsActiveTrue(Team team);

    /**
     * Finds projects created within a specific date range.
     * 
     * @param startDate The start date
     * @param endDate The end date
     * @return List of projects created in the date range
     */
    @Query("SELECT p FROM Project p WHERE p.isActive = true AND " +
           "p.createdAt BETWEEN :startDate AND :endDate ORDER BY p.createdAt DESC")
    List<Project> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                        @Param("endDate") LocalDateTime endDate);

    /**
     * Finds recently modified projects.
     * 
     * @param since The cutoff date
     * @param pageable Pagination parameters
     * @return Page of recently modified projects
     */
    @Query("SELECT p FROM Project p WHERE p.isActive = true AND " +
           "p.lastModifiedAt >= :since ORDER BY p.lastModifiedAt DESC")
    Page<Project> findRecentlyModified(@Param("since") LocalDateTime since, Pageable pageable);

    /**
     * Finds most popular projects based on collaborator count.
     * 
     * @param pageable Pagination parameters
     * @return Page of popular projects
     */
    @Query("SELECT p FROM Project p WHERE p.isActive = true AND p.visibility = 'PUBLIC' " +
           "ORDER BY SIZE(p.collaborators) DESC")
    Page<Project> findMostPopular(Pageable pageable);

    /**
     * Finds projects that haven't been modified recently.
     * 
     * @param cutoffDate The cutoff date
     * @return List of stale projects
     */
    @Query("SELECT p FROM Project p WHERE p.isActive = true AND " +
           "p.lastModifiedAt < :cutoffDate")
    List<Project> findStaleProjects(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Gets project statistics by language.
     * 
     * @return List of objects containing language and project count
     */
    @Query("SELECT p.language as language, COUNT(p) as count FROM Project p " +
           "WHERE p.isActive = true GROUP BY p.language ORDER BY COUNT(p) DESC")
    List<Object[]> getProjectStatsByLanguage();

    /**
     * Gets project statistics by visibility.
     * 
     * @return List of objects containing visibility and project count
     */
    @Query("SELECT p.visibility as visibility, COUNT(p) as count FROM Project p " +
           "WHERE p.isActive = true GROUP BY p.visibility")
    List<Object[]> getProjectStatsByVisibility();

    /**
     * Finds team projects accessible to a user.
     * 
     * @param user The user
     * @return List of team projects the user can access
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.team t JOIN t.members tm " +
           "WHERE p.isActive = true AND t.isActive = true AND " +
           "(tm.user = :user AND tm.isActive = true OR t.owner = :user)")
    List<Project> findTeamProjectsForUser(@Param("user") User user);

    /**
     * Checks if a user has access to a specific project.
     * 
     * @param projectId The project ID
     * @param userId The user ID
     * @return true if the user has access
     */
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Project p " +
           "LEFT JOIN p.collaborators pc " +
           "LEFT JOIN p.team t " +
           "LEFT JOIN t.members tm " +
           "WHERE p.id = :projectId AND p.isActive = true AND (" +
           "p.owner.id = :userId OR " +
           "(pc.user.id = :userId AND pc.isActive = true) OR " +
           "p.visibility = 'PUBLIC' OR " +
           "(p.visibility = 'TEAM_ONLY' AND (tm.user.id = :userId AND tm.isActive = true OR t.owner.id = :userId)))")
    boolean hasUserAccess(@Param("projectId") Long projectId, @Param("userId") Long userId);

    /**
     * Finds projects with specific access level for a user.
     * 
     * @param user The user
     * @param accessLevel The required access level
     * @return List of projects with the specified access level
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.collaborators pc " +
           "WHERE pc.user = :user AND pc.isActive = true AND pc.accessLevel = :accessLevel AND p.isActive = true")
    List<Project> findByUserAndAccessLevel(@Param("user") User user, 
                                          @Param("accessLevel") com.devcircle.entity.AccessLevel accessLevel);

    /**
     * Finds projects owned or administered by a user.
     * 
     * @param user The user
     * @return List of projects where the user has admin access
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.collaborators pc " +
           "WHERE p.isActive = true AND (" +
           "p.owner = :user OR " +
           "(pc.user = :user AND pc.isActive = true AND pc.accessLevel = 'ADMIN'))")
    List<Project> findAdministeredProjects(@Param("user") User user);

    /**
     * Gets detailed project statistics for a user.
     * 
     * @param userId The user ID
     * @return Object array containing detailed statistics
     */
    @Query("SELECT " +
           "COUNT(CASE WHEN p.owner.id = :userId THEN 1 END) as ownedCount, " +
           "COUNT(CASE WHEN pc.user.id = :userId AND pc.isActive = true THEN 1 END) as collaboratedCount, " +
           "COUNT(CASE WHEN p.visibility = 'PUBLIC' THEN 1 END) as publicCount, " +
           "COUNT(CASE WHEN p.visibility = 'PRIVATE' THEN 1 END) as privateCount " +
           "FROM Project p LEFT JOIN p.collaborators pc " +
           "WHERE p.isActive = true AND (p.owner.id = :userId OR (pc.user.id = :userId AND pc.isActive = true))")
    Object[] getDetailedUserProjectStats(@Param("userId") Long userId);

    /**
     * Finds projects by multiple criteria.
     * 
     * @param language The programming language (optional)
     * @param visibility The visibility level (optional)
     * @param teamId The team ID (optional)
     * @param pageable Pagination parameters
     * @return Page of projects matching the criteria
     */
    @Query("SELECT p FROM Project p WHERE p.isActive = true " +
           "AND (:language IS NULL OR p.language = :language) " +
           "AND (:visibility IS NULL OR p.visibility = :visibility) " +
           "AND (:teamId IS NULL OR p.team.id = :teamId)")
    Page<Project> findByCriteria(@Param("language") ProgrammingLanguage language,
                                 @Param("visibility") ProjectVisibility visibility,
                                 @Param("teamId") Long teamId,
                                 Pageable pageable);
}