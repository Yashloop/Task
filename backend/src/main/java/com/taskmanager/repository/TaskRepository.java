/**
 * =============================================================================
 * TASKREPOSITORY.JAVA - Task Data Access Layer
 * =============================================================================
 * 
 * This interface provides database operations for Task entities.
 * Extends JpaRepository for standard CRUD and JpaSpecificationExecutor for
 * dynamic queries.
 * 
 * Features:
 * - Standard CRUD operations (inherited from JpaRepository)
 * - Pagination support (Pageable parameter)
 * - Custom query methods for filtering and searching
 * - User-specific task queries (tasks belong to users)
 * 
 * Spring Data JPA automatically implements these methods based on:
 * 1. Method naming conventions
 * 2. @Query annotations for custom queries
 * 
 * Pagination Example:
 * PageRequest.of(0, 10, Sort.by("createdAt").descending())
 * - Page 0 (first page)
 * - 10 items per page
 * - Sorted by createdAt descending
 */
package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Task entity database operations
 * Supports pagination and filtering
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // =========================================================================
    // FIND BY USER METHODS
    // Tasks are always filtered by user for security
    // =========================================================================

    /**
     * Find all tasks belonging to a specific user with pagination
     * 
     * @param user The user whose tasks to retrieve
     * @param pageable Pagination configuration
     * @return Page of tasks belonging to the user
     * 
     * SQL: SELECT * FROM tasks WHERE user_id = ? ORDER BY ... LIMIT ? OFFSET ?
     */
    Page<Task> findByUser(User user, Pageable pageable);

    /**
     * Find a task by ID that belongs to a specific user
     * Ensures users can only access their own tasks
     * 
     * @param id Task ID
     * @param user Task owner
     * @return Optional containing the Task if found and owned by user
     * 
     * SQL: SELECT * FROM tasks WHERE id = ? AND user_id = ?
     */
    Optional<Task> findByIdAndUser(Long id, User user);

    // =========================================================================
    // FILTER BY STATUS METHODS
    // =========================================================================

    /**
     * Find tasks by user and status with pagination
     * Used for filtering tasks (e.g., show only TODO tasks)
     * 
     * @param user Task owner
     * @param status Status to filter by
     * @param pageable Pagination configuration
     * @return Page of tasks matching the criteria
     * 
     * SQL: SELECT * FROM tasks WHERE user_id = ? AND status = ? ORDER BY ... LIMIT ? OFFSET ?
     */
    Page<Task> findByUserAndStatus(User user, TaskStatus status, Pageable pageable);

    // =========================================================================
    // SEARCH METHODS
    // =========================================================================

    /**
     * Search tasks by title (case-insensitive) with pagination
     * Uses LIKE query for partial matching
     * 
     * @param user Task owner
     * @param title Search string
     * @param pageable Pagination configuration
     * @return Page of tasks matching the search
     * 
     * SQL: SELECT * FROM tasks WHERE user_id = ? AND LOWER(title) LIKE LOWER('%search%')
     */
    Page<Task> findByUserAndTitleContainingIgnoreCase(User user, String title, Pageable pageable);

    /**
     * Search tasks by title AND filter by status
     * Combines search and filter functionality
     * 
     * @param user Task owner
     * @param title Search string
     * @param status Status to filter by
     * @param pageable Pagination configuration
     * @return Page of tasks matching all criteria
     */
    Page<Task> findByUserAndTitleContainingIgnoreCaseAndStatus(
            User user, String title, TaskStatus status, Pageable pageable);

    // =========================================================================
    // CUSTOM QUERY METHODS
    // Using @Query for more complex queries
    // =========================================================================

    /**
     * Combined search and filter method using JPQL
     * This provides more flexibility than method naming
     * 
     * @param user Task owner
     * @param search Optional search string (null = no search filter)
     * @param status Optional status filter (null = all statuses)
     * @param pageable Pagination configuration
     * @return Page of tasks matching the criteria
     */
    @Query("SELECT t FROM Task t WHERE t.user = :user " +
           "AND (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:status IS NULL OR t.status = :status)")
    Page<Task> findTasksWithFilters(
            @Param("user") User user,
            @Param("search") String search,
            @Param("status") TaskStatus status,
            Pageable pageable);

    // =========================================================================
    // COUNT METHODS
    // For statistics and dashboard
    // =========================================================================

    /**
     * Count tasks by user and status
     * Used for dashboard statistics
     * 
     * @param user Task owner
     * @param status Status to count
     * @return Number of tasks with the given status
     */
    long countByUserAndStatus(User user, TaskStatus status);

    /**
     * Count all tasks belonging to a user
     * 
     * @param user Task owner
     * @return Total number of tasks
     */
    long countByUser(User user);

    // =========================================================================
    // LIST METHODS (WITHOUT PAGINATION)
    // =========================================================================

    /**
     * Get all tasks for a user without pagination
     * Useful for exports or small datasets
     * 
     * @param user Task owner
     * @return List of all tasks belonging to the user
     */
    List<Task> findByUserOrderByCreatedAtDesc(User user);
}
