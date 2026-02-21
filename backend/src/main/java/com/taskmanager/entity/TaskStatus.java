/**
 * =============================================================================
 * TASKSTATUS.JAVA - Task Status Enumeration
 * =============================================================================
 * 
 * This enum defines the possible states a task can be in.
 * The status follows a workflow:
 * TODO -> IN_PROGRESS -> DONE
 * 
 * Usage in Task entity:
 * @Enumerated(EnumType.STRING)
 * private TaskStatus status;
 * 
 * This ensures the status is stored as a string in the database
 * (e.g., "TODO" instead of 0) for better readability.
 */
package com.taskmanager.entity;

/**
 * Enumeration of possible task statuses
 */
public enum TaskStatus {
    /**
     * TODO - Task has been created but not started
     * This is the default status for new tasks
     */
    TODO,
    
    /**
     * IN_PROGRESS - Task is currently being worked on
     * Indicates active work on the task
     */
    IN_PROGRESS,
    
    /**
     * DONE - Task has been completed
     * Final state indicating task completion
     */
    DONE
}
