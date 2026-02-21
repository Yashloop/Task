/**
 * =============================================================================
 * MESSAGERESPONSE.JAVA - Generic Message Response DTO
 * =============================================================================
 * 
 * This DTO is used for simple API responses that only need to return a message.
 * Common use cases:
 * - Successful registration: {"message": "User registered successfully!"}
 * - Successful deletion: {"message": "Task deleted successfully!"}
 * - Error responses: {"message": "Something went wrong"}
 * 
 * This provides a consistent response format across the API.
 */
package com.taskmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for simple message responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {

    /**
     * The message to return to the client
     * Can be a success message, error message, or any informational text
     */
    private String message;

    /**
     * Static factory method for creating success messages
     * 
     * @param message The success message
     * @return MessageResponse with the message
     */
    public static MessageResponse success(String message) {
        return new MessageResponse(message);
    }

    /**
     * Static factory method for creating error messages
     * 
     * @param message The error message
     * @return MessageResponse with the message
     */
    public static MessageResponse error(String message) {
        return new MessageResponse(message);
    }
}
