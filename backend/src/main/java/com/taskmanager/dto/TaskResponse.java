/**
 * =============================================================================
 * TASKRESPONSE.JAVA - Task Response DTO
 * =============================================================================
 * 
 * This DTO represents task data returned to the frontend.
 * It transforms the Task entity into a format suitable for API responses.
 * 
 * Why use a separate DTO instead of returning the entity directly?
 * 1. Avoid exposing internal entity structure
 * 2. Exclude sensitive/unnecessary fields (like User reference)
 * 3. Custom field formatting (e.g., date formatting)
 * 4. Prevent lazy loading issues with JPA
 * 5. Decouple API contract from database schema
 * 
 * JSON Response Example:
 * {
 *   "id": 1,
 *   "title": "Complete project documentation",
 *   "description": "Write comprehensive API documentation",
 *   "status": "IN_PROGRESS",
 *   "createdAt": "2024-01-15T10:30:00"
 * }
 */
package com.taskmanager.dto;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for task response data sent to frontend
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    /**
     * Unique task identifier
     */
    private Long id;

    /**
     * Task title
     */
    private String title;

    /**
     * Task description
     * May be null or empty
     */
    private String description;

    /**
     * Current task status
     * Values: TODO, IN_PROGRESS, DONE
     */
    private TaskStatus status;

    /**
     * Task creation timestamp
     * Format: ISO 8601 (YYYY-MM-DDTHH:MM:SS)
     */
    private LocalDateTime createdAt;

    /**
     * Static factory method to convert Task entity to TaskResponse DTO
     * This is a common pattern for creating DTOs from entities
     * 
     * @param task The Task entity to convert
     * @return TaskResponse DTO with data from the entity
     * 
     * Usage:
     * Task task = taskRepository.findById(1L).get();
     * TaskResponse response = TaskResponse.fromEntity(task);
     */
    public static TaskResponse fromEntity(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .createdAt(task.getCreatedAt())
                .build();
    }
}
