/**
 * =============================================================================
 * TASKCONTROLLER.JAVA - Task Management REST Controller
 * =============================================================================
 * 
 * This controller handles all task-related HTTP endpoints:
 * - GET    /api/tasks       - Get all tasks (paginated, filtered)
 * - GET    /api/tasks/{id}  - Get single task by ID
 * - POST   /api/tasks       - Create new task
 * - PUT    /api/tasks/{id}  - Update existing task
 * - PATCH  /api/tasks/{id}/status - Update task status only
 * - DELETE /api/tasks/{id}  - Delete task
 * 
 * All endpoints in this controller are PROTECTED (require JWT authentication).
 * The JWT token must be included in the Authorization header:
 * Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
 * 
 * Request/Response Examples:
 * 
 * Get All Tasks:
 * GET /api/tasks?page=0&size=10&status=TODO&search=project
 * Response: {content: [...], totalPages: 5, totalElements: 50, ...}
 * 
 * Create Task:
 * POST /api/tasks
 * Request: {"title": "New task", "description": "Details", "status": "TODO"}
 * Response: {"id": 1, "title": "New task", ...}
 */
package com.taskmanager.controller;

import com.taskmanager.dto.MessageResponse;
import com.taskmanager.dto.StatusUpdateRequest;
import com.taskmanager.dto.TaskRequest;
import com.taskmanager.dto.TaskResponse;
import com.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for task management endpoints
 * Base path: /api/tasks
 */
@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TaskController {

    // Logger for tracking requests
    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);

    @Autowired
    private TaskService taskService;

    // =========================================================================
    // GET ENDPOINTS (Read Operations)
    // =========================================================================

    /**
     * Get all tasks with pagination, filtering, and searching
     * 
     * @param page Page number (0-indexed, default: 0)
     * @param size Items per page (default: 10)
     * @param status Filter by status: TODO, IN_PROGRESS, DONE, ALL (default: ALL)
     * @param search Search by title (optional)
     * @param sortBy Sort field (default: createdAt)
     * @param sortDir Sort direction: asc, desc (default: desc)
     * @return Paginated list of tasks
     * 
     * HTTP Method: GET
     * URL: /api/tasks
     * Query Params: page, size, status, search, sortBy, sortDir
     * 
     * Response Format:
     * {
     *   "content": [...],        // Array of tasks
     *   "currentPage": 0,        // Current page number
     *   "totalPages": 5,         // Total number of pages
     *   "totalElements": 50,     // Total number of tasks
     *   "size": 10              // Page size
     * }
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        logger.debug("GET /api/tasks - page: {}, size: {}, status: {}, search: {}", 
                     page, size, status, search);

        // Get paginated tasks from service
        Page<TaskResponse> tasksPage = taskService.getAllTasks(
                page, size, status, search, sortBy, sortDir);

        // Build response with pagination info
        Map<String, Object> response = new HashMap<>();
        response.put("content", tasksPage.getContent());
        response.put("currentPage", tasksPage.getNumber());
        response.put("totalPages", tasksPage.getTotalPages());
        response.put("totalElements", tasksPage.getTotalElements());
        response.put("size", tasksPage.getSize());

        return ResponseEntity.ok(response);
    }

    /**
     * Get a single task by ID
     * 
     * @param id Task ID
     * @return Task details
     * 
     * HTTP Method: GET
     * URL: /api/tasks/{id}
     * 
     * Success: 200 OK with task details
     * Failure: 404 Not Found if task doesn't exist
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        logger.debug("GET /api/tasks/{}", id);

        TaskResponse task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    // =========================================================================
    // POST ENDPOINTS (Create Operations)
    // =========================================================================

    /**
     * Create a new task
     * 
     * @param request Task data (title, description, status)
     * @return Created task
     * 
     * HTTP Method: POST
     * URL: /api/tasks
     * Request Body: TaskRequest JSON
     * 
     * Success: 201 Created with task details
     * Failure: 400 Bad Request if validation fails
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request) {
        
        logger.info("POST /api/tasks - Creating task: {}", request.getTitle());

        TaskResponse createdTask = taskService.createTask(request);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    // =========================================================================
    // PUT ENDPOINTS (Full Update Operations)
    // =========================================================================

    /**
     * Update an existing task (full update)
     * 
     * @param id Task ID to update
     * @param request Updated task data
     * @return Updated task
     * 
     * HTTP Method: PUT
     * URL: /api/tasks/{id}
     * Request Body: TaskRequest JSON
     * 
     * Success: 200 OK with updated task
     * Failure: 404 Not Found if task doesn't exist
     * Failure: 400 Bad Request if validation fails
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        
        logger.info("PUT /api/tasks/{} - Updating task", id);

        TaskResponse updatedTask = taskService.updateTask(id, request);
        return ResponseEntity.ok(updatedTask);
    }

    // =========================================================================
    // PATCH ENDPOINTS (Partial Update Operations)
    // =========================================================================

    /**
     * Update only the status of a task
     * 
     * @param id Task ID
     * @param request Status update request
     * @return Updated task
     * 
     * HTTP Method: PATCH
     * URL: /api/tasks/{id}/status
     * Request Body: {"status": "IN_PROGRESS"}
     * 
     * Success: 200 OK with updated task
     * Failure: 404 Not Found if task doesn't exist
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        
        logger.info("PATCH /api/tasks/{}/status - New status: {}", id, request.getStatus());

        TaskResponse updatedTask = taskService.updateTaskStatus(id, request.getStatus());
        return ResponseEntity.ok(updatedTask);
    }

    // =========================================================================
    // DELETE ENDPOINTS (Delete Operations)
    // =========================================================================

    /**
     * Delete a task by ID
     * 
     * @param id Task ID to delete
     * @return Success message
     * 
     * HTTP Method: DELETE
     * URL: /api/tasks/{id}
     * 
     * Success: 200 OK with success message
     * Failure: 404 Not Found if task doesn't exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteTask(@PathVariable Long id) {
        logger.info("DELETE /api/tasks/{}", id);

        taskService.deleteTask(id);
        return ResponseEntity.ok(MessageResponse.success("Task deleted successfully!"));
    }
}
