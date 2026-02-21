/**
 * =============================================================================
 * TASKSERVICE.JAVA - Task Business Logic Service
 * =============================================================================
 * 
 * This service handles all task-related business logic:
 * - Create, Read, Update, Delete (CRUD) operations
 * - Pagination
 * - Filtering by status
 * - Searching by title
 * - User-specific task access (users can only access their own tasks)
 * 
 * Security:
 * - All operations are scoped to the authenticated user
 * - Users cannot access other users' tasks
 * - Authorization is enforced at the service level
 * 
 * Transaction Management:
 * - Read operations use @Transactional(readOnly = true)
 * - Write operations use @Transactional
 */
package com.taskmanager.service;

import com.taskmanager.dto.TaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for task operations
 */
@Service
public class TaskService {

    // Logger for debugging
    private static final Logger logger = LoggerFactory.getLogger(TaskService.class);

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private AuthService authService;

    // =========================================================================
    // READ OPERATIONS
    // =========================================================================

    /**
     * Get all tasks for the current user with pagination, filtering, and searching
     * 
     * @param page Page number (0-indexed)
     * @param size Number of items per page
     * @param status Filter by status (optional, null for all)
     * @param search Search by title (optional, null for no search)
     * @param sortBy Field to sort by (default: createdAt)
     * @param sortDir Sort direction: "asc" or "desc" (default: desc)
     * @return Page of TaskResponse DTOs
     */
    @Transactional(readOnly = true)
    public Page<TaskResponse> getAllTasks(int page, int size, String status, 
                                          String search, String sortBy, String sortDir) {
        // Get current authenticated user
        User currentUser = authService.getCurrentUser();
        logger.debug("Fetching tasks for user: {}", currentUser.getUsername());

        // Build sort configuration
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();

        // Create pageable object
        Pageable pageable = PageRequest.of(page, size, sort);

        // Parse status filter
        TaskStatus taskStatus = null;
        if (status != null && !status.equalsIgnoreCase("ALL") && !status.isEmpty()) {
            try {
                taskStatus = TaskStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.warn("Invalid status filter: {}", status);
            }
        }

        // Prepare search term
        String searchTerm = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        // Fetch tasks with filters
        Page<Task> tasksPage = taskRepository.findTasksWithFilters(
                currentUser, searchTerm, taskStatus, pageable);

        // Convert to DTOs
        return tasksPage.map(TaskResponse::fromEntity);
    }

    /**
     * Get a single task by ID
     * 
     * @param id Task ID
     * @return TaskResponse DTO
     * @throws ResourceNotFoundException if task not found or doesn't belong to user
     */
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        User currentUser = authService.getCurrentUser();
        
        Task task = taskRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        return TaskResponse.fromEntity(task);
    }

    // =========================================================================
    // CREATE OPERATIONS
    // =========================================================================

    /**
     * Create a new task
     * 
     * @param request Task data from request
     * @return Created task as TaskResponse DTO
     */
    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        User currentUser = authService.getCurrentUser();
        logger.info("Creating task for user: {}", currentUser.getUsername());

        // Build task entity
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .user(currentUser)
                .build();

        // Save to database
        Task savedTask = taskRepository.save(task);
        logger.info("Task created with ID: {}", savedTask.getId());

        return TaskResponse.fromEntity(savedTask);
    }

    // =========================================================================
    // UPDATE OPERATIONS
    // =========================================================================

    /**
     * Update an existing task
     * 
     * @param id Task ID to update
     * @param request Updated task data
     * @return Updated task as TaskResponse DTO
     * @throws ResourceNotFoundException if task not found
     */
    @Transactional
    public TaskResponse updateTask(Long id, TaskRequest request) {
        User currentUser = authService.getCurrentUser();
        
        // Find existing task
        Task task = taskRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        // Update fields
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        // Save changes
        Task updatedTask = taskRepository.save(task);
        logger.info("Task updated: {}", updatedTask.getId());

        return TaskResponse.fromEntity(updatedTask);
    }

    /**
     * Update only the status of a task
     * 
     * @param id Task ID
     * @param status New status
     * @return Updated task as TaskResponse DTO
     * @throws ResourceNotFoundException if task not found
     */
    @Transactional
    public TaskResponse updateTaskStatus(Long id, TaskStatus status) {
        User currentUser = authService.getCurrentUser();
        
        Task task = taskRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        task.setStatus(status);
        Task updatedTask = taskRepository.save(task);
        
        logger.info("Task {} status updated to: {}", id, status);
        return TaskResponse.fromEntity(updatedTask);
    }

    // =========================================================================
    // DELETE OPERATIONS
    // =========================================================================

    /**
     * Delete a task by ID
     * 
     * @param id Task ID to delete
     * @throws ResourceNotFoundException if task not found
     */
    @Transactional
    public void deleteTask(Long id) {
        User currentUser = authService.getCurrentUser();
        
        Task task = taskRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        taskRepository.delete(task);
        logger.info("Task deleted: {}", id);
    }

    // =========================================================================
    // STATISTICS OPERATIONS
    // =========================================================================

    /**
     * Get task count by status for current user
     * 
     * @param status Task status
     * @return Count of tasks with that status
     */
    @Transactional(readOnly = true)
    public long getTaskCountByStatus(TaskStatus status) {
        User currentUser = authService.getCurrentUser();
        return taskRepository.countByUserAndStatus(currentUser, status);
    }

    /**
     * Get total task count for current user
     * 
     * @return Total number of tasks
     */
    @Transactional(readOnly = true)
    public long getTotalTaskCount() {
        User currentUser = authService.getCurrentUser();
        return taskRepository.countByUser(currentUser);
    }
}
