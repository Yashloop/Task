/**
 * =============================================================================
 * RESOURCENOTFOUNDEXCEPTION.JAVA - Custom Exception for Not Found Resources
 * =============================================================================
 * 
 * This custom exception is thrown when a requested resource is not found.
 * Common scenarios:
 * - Task with given ID doesn't exist
 * - Task doesn't belong to the current user
 * - User not found
 * 
 * This exception is handled by GlobalExceptionHandler to return a proper
 * 404 HTTP response with a descriptive error message.
 * 
 * Usage:
 * throw new ResourceNotFoundException("Task", "id", taskId);
 * Result: "Task not found with id: 123"
 */
package com.taskmanager.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception for resource not found scenarios
 * @ResponseStatus automatically sets HTTP 404 status
 */
@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Name of the resource (e.g., "Task", "User")
     */
    private final String resourceName;

    /**
     * Name of the field used to search (e.g., "id", "username")
     */
    private final String fieldName;

    /**
     * Value of the field (e.g., 123, "john_doe")
     */
    private final Object fieldValue;

    /**
     * Constructor with resource details
     * 
     * @param resourceName Name of the resource (e.g., "Task")
     * @param fieldName Name of the search field (e.g., "id")
     * @param fieldValue Value searched for (e.g., 123)
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        // Create message: "Task not found with id: 123"
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Get the resource name
     * @return Resource name
     */
    public String getResourceName() {
        return resourceName;
    }

    /**
     * Get the field name
     * @return Field name
     */
    public String getFieldName() {
        return fieldName;
    }

    /**
     * Get the field value
     * @return Field value
     */
    public Object getFieldValue() {
        return fieldValue;
    }
}
