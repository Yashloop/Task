/**
 * =============================================================================
 * API.JS - Axios Instance Configuration
 * =============================================================================
 * 
 * This file configures the Axios HTTP client for all API communications.
 * It sets up:
 * - Base URL for the Spring Boot backend
 * - Request interceptor to attach JWT token to all requests
 * - Response interceptor to handle errors globally (401, 403, etc.)
 * 
 * The backend is expected to run on http://localhost:8080
 * All API endpoints are prefixed with /api
 * 
 * Security:
 * - JWT token is automatically attached to Authorization header
 * - 401 responses trigger automatic logout
 * - All errors are logged for debugging
 */

import axios from "axios";

// =============================================================================
// CONFIGURATION
// =============================================================================

/**
 * Base URL for the Spring Boot backend API
 * Change this to match your backend server address
 */
const API_BASE_URL = "http://localhost:8080/api";

/**
 * Create Axios instance with default configuration
 * This instance will be used for all API calls
 */
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
  // Timeout after 30 seconds
  timeout: 30000,
});

// =============================================================================
// REQUEST INTERCEPTOR
// =============================================================================

/**
 * Request Interceptor
 * Runs before every HTTP request is sent
 * 
 * Purpose:
 * - Attach JWT token to Authorization header
 * - Log outgoing requests (development)
 */
api.interceptors.request.use(
  (config) => {
    // Retrieve JWT token from localStorage
    const token = localStorage.getItem("token");
    
    // If token exists, add it to the Authorization header
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    
    // Log request in development mode
    console.log(`[API Request] ${config.method?.toUpperCase()} ${config.url}`);
    
    return config;
  },
  (error) => {
    // Handle request configuration errors
    console.error("[API Request Error]", error);
    return Promise.reject(error);
  }
);

// =============================================================================
// RESPONSE INTERCEPTOR
// =============================================================================

/**
 * Response Interceptor
 * Runs after every HTTP response is received
 * 
 * Purpose:
 * - Handle successful responses
 * - Handle errors globally (401, 403, 500, etc.)
 * - Trigger logout on authentication failures
 */
api.interceptors.response.use(
  (response) => {
    // Successful response (2xx status codes)
    console.log(`[API Response] ${response.status} ${response.config.url}`);
    return response;
  },
  (error) => {
    // Extract error details
    const status = error.response?.status;
    const message = error.response?.data?.message || error.message;
    
    console.error(`[API Error] ${status}: ${message}`);
    
    // Handle specific HTTP status codes
    switch (status) {
      case 401:
        // Unauthorized - Token expired or invalid
        console.warn("Authentication failed. Redirecting to login...");
        // Clear stored authentication data
        localStorage.removeItem("token");
        localStorage.removeItem("user");
        // Redirect to login page (only if not already on login page)
        if (!window.location.pathname.includes("/login")) {
          window.location.href = "/login";
        }
        break;
        
      case 403:
        // Forbidden - User doesn't have permission
        console.warn("Access forbidden. Insufficient permissions.");
        break;
        
      case 404:
        // Not Found - Resource doesn't exist
        console.warn("Resource not found.");
        break;
        
      case 500:
        // Internal Server Error
        console.error("Server error. Please try again later.");
        break;
        
      default:
        // Other errors
        console.error("An unexpected error occurred.");
    }
    
    return Promise.reject(error);
  }
);

// Export the configured Axios instance
export default api;
