/**
 * =============================================================================
 * STATUSUPDATEREQUEST.JAVA - Status Update Request DTO
 * =============================================================================
 * 
 * This DTO is used for the PATCH endpoint that only updates task status.
 * It's a lightweight DTO containing only the status field.
 * 
 * This allows for quick status updates without sending the entire task data.
 * Useful for:
 * - Dropdown status changes
 * - Quick status toggles
 * - Drag-and-drop Kanban-style updates
 * 
 * JSON Request Example:
 * {
 *   "status": "IN_PROGRESS"
 * }
 * 
 * Endpoint: PATCH /api/tasks/{id}/status
 */
package com.taskmanager.dto;

import com.taskmanager.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for status-only update requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusUpdateRequest {

    /**
     * New status value
     * Must be one of: TODO, IN_PROGRESS, DONE
     * Cannot be null
     */
    @NotNull(message = "Status is required")
    private TaskStatus status;
}
