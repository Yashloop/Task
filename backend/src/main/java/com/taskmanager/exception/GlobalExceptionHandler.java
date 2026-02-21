/**
 * =============================================================================
 * GLOBALEXCEPTIONHANDLER.JAVA - Centralized Exception Handling
 * =============================================================================
 * 
 * This class provides centralized exception handling for the entire application.
 * It catches exceptions thrown by controllers and returns appropriate HTTP responses.
 * 
 * Benefits:
 * - Consistent error response format across all endpoints
 * - Clean controllers without try-catch blocks
 * - Custom error messages for different exception types
 * - Proper HTTP status codes
 * 
 * Exception Types Handled:
 * - ResourceNotFoundException → 404 Not Found
 * - MethodArgumentNotValidException → 400 Bad Request (validation errors)
 * - AuthenticationException → 401 Unauthorized
 * - AccessDeniedException → 403 Forbidden
 * - RuntimeException → 500 Internal Server Error
 * - General Exception → 500 Internal Server Error
 * 
 * Response Format:
 * {
 *   "timestamp": "2024-01-15T10:30:00",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Task not found with id: 123",
 *   "path": "/api/tasks/123"
 * }
 */
package com.taskmanager.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for REST controllers
 * @RestControllerAdvice combines @ControllerAdvice and @ResponseBody
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Logger for tracking exceptions
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // =========================================================================
    // RESOURCE NOT FOUND (404)
    // =========================================================================

    /**
     * Handle ResourceNotFoundException
     * Returns 404 Not Found with error details
     * 
     * @param ex The exception
     * @param request Web request for path info
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {
        
        logger.warn("Resource not found: {}", ex.getMessage());
        
        Map<String, Object> errorResponse = buildErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    // =========================================================================
    // VALIDATION ERRORS (400)
    // =========================================================================

    /**
     * Handle validation errors from @Valid annotations
     * Returns 400 Bad Request with field-specific errors
     * 
     * @param ex The validation exception
     * @param request Web request for path info
     * @return ResponseEntity with validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        logger.warn("Validation error: {}", ex.getMessage());
        
        // Collect all field errors
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });

        Map<String, Object> errorResponse = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request
        );
        errorResponse.put("fieldErrors", fieldErrors);

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    // =========================================================================
    // AUTHENTICATION ERRORS (401)
    // =========================================================================

    /**
     * Handle authentication exceptions
     * Returns 401 Unauthorized
     * 
     * @param ex The authentication exception
     * @param request Web request for path info
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthenticationException(
            AuthenticationException ex, WebRequest request) {
        
        logger.warn("Authentication failed: {}", ex.getMessage());
        
        Map<String, Object> errorResponse = buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Authentication failed: " + ex.getMessage(),
                request
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    /**
     * Handle bad credentials exception
     * Returns 401 Unauthorized with friendly message
     * 
     * @param ex The bad credentials exception
     * @param request Web request for path info
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentialsException(
            BadCredentialsException ex, WebRequest request) {
        
        logger.warn("Bad credentials: {}", ex.getMessage());
        
        Map<String, Object> errorResponse = buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid username or password",
                request
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    // =========================================================================
    // ACCESS DENIED (403)
    // =========================================================================

    /**
     * Handle access denied exceptions
     * Returns 403 Forbidden
     * 
     * @param ex The access denied exception
     * @param request Web request for path info
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
        
        logger.warn("Access denied: {}", ex.getMessage());
        
        Map<String, Object> errorResponse = buildErrorResponse(
                HttpStatus.FORBIDDEN,
                "Access denied: You don't have permission to access this resource",
                request
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    // =========================================================================
    // RUNTIME EXCEPTIONS (500)
    // =========================================================================

    /**
     * Handle runtime exceptions
     * Returns 500 Internal Server Error or 400 if it's a business logic error
     * 
     * @param ex The runtime exception
     * @param request Web request for path info
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(
            RuntimeException ex, WebRequest request) {
        
        logger.error("Runtime exception: {}", ex.getMessage(), ex);
        
        // Check if it's a business logic error (should return 400)
        if (ex.getMessage() != null && 
            (ex.getMessage().contains("already taken") || 
             ex.getMessage().contains("already in use") ||
             ex.getMessage().contains("already exists"))) {
            
            Map<String, Object> errorResponse = buildErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    ex.getMessage(),
                    request
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }

        // Otherwise, it's a server error
        Map<String, Object> errorResponse = buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                request
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // =========================================================================
    // GENERAL EXCEPTIONS (500)
    // =========================================================================

    /**
     * Handle all other exceptions
     * Returns 500 Internal Server Error
     * 
     * @param ex The exception
     * @param request Web request for path info
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(
            Exception ex, WebRequest request) {
        
        logger.error("Unexpected error: {}", ex.getMessage(), ex);
        
        Map<String, Object> errorResponse = buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.",
                request
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================

    /**
     * Build a standardized error response
     * 
     * @param status HTTP status
     * @param message Error message
     * @param request Web request for path info
     * @return Map containing error details
     */
    private Map<String, Object> buildErrorResponse(HttpStatus status, String message, 
                                                   WebRequest request) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("status", status.value());
        errorResponse.put("error", status.getReasonPhrase());
        errorResponse.put("message", message);
        errorResponse.put("path", request.getDescription(false).replace("uri=", ""));
        return errorResponse;
    }
}
