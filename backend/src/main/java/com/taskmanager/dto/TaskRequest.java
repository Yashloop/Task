/**
 * =============================================================================
 * TASKREQUEST.JAVA - Task Create/Update Request DTO
 * =============================================================================
 * 
 * This DTO captures task data for create and update operations.
 * Used for both POST (create) and PUT (update) requests.
 * 
 * Validation Rules:
 * - Title: Required, max 100 characters
 * - Description: Optional, max 500 characters
 * - Status: Optional (defaults to TODO for new tasks)
 * 
 * JSON Request Examples:
 * 
 * Create Task:
 * {
 *   "title": "Complete project documentation",
 *   "description": "Write comprehensive API documentation",
 *   "status": "TODO"
 * }
 * 
 * Update Task:
 * {
 *   "title": "Updated task title",
 *   "description": "Updated description",
 *   "status": "IN_PROGRESS"
 * }
 */
package com.taskmanager.dto;

import com.taskmanager.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for task create/update request payload
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequest {

    /**
     * Task title
     * Required field, maximum 100 characters
     */
    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be less than 100 characters")
    private String title;

    /**
     * Task description
     * Optional field, maximum 500 characters
     * Can be null or empty
     */
    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;

    /**
     * Task status
     * Possible values: TODO, IN_PROGRESS, DONE
     * If null during creation, defaults to TODO
     * For updates, specifies the new status
     */
    private TaskStatus status;
}
