/**
 * =============================================================================
 * AUTHSERVICE.JS - Authentication API Service
 * =============================================================================
 * 
 * This service handles all authentication-related API calls.
 * It communicates with the Spring Boot backend for:
 * - User login (POST /api/auth/login)
 * - User registration (POST /api/auth/register)
 * - Token validation (if needed)
 * 
 * All methods return promises that resolve to the response data
 * or reject with an error message.
 * 
 * Backend Endpoints Expected:
 * - POST /api/auth/login - Returns JWT token + user info
 * - POST /api/auth/register - Creates new user account
 */

import api from "./api";

/**
 * Authentication Service Object
 * Contains all authentication-related API methods
 */
export const authService = {
  /**
   * Login user with username and password
   * 
   * @param {string} username - User's username
   * @param {string} password - User's password
   * @returns {Promise<Object>} Response containing:
   *   - token: JWT access token
   *   - username: User's username
   *   - email: User's email
   *   - roles: Array of user roles
   * @throws {Error} If authentication fails
   * 
   * Example Response:
   * {
   *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
   *   "username": "john_doe",
   *   "email": "john@example.com",
   *   "roles": ["ROLE_USER"]
   * }
   */
  login: async (username, password) => {
    try {
      const response = await api.post("/auth/login", {
        username,
        password,
      });
      return response.data;
    } catch (error) {
      // Extract error message from response or use default
      const errorMessage = error.response?.data?.message || "Login failed. Please check your credentials.";
      throw new Error(errorMessage);
    }
  },

  /**
   * Register a new user account
   * 
   * @param {string} username - Desired username (must be unique)
   * @param {string} email - User's email address (must be unique)
   * @param {string} password - User's password (min 6 characters)
   * @returns {Promise<Object>} Response containing success message
   * @throws {Error} If registration fails (e.g., username exists)
   * 
   * Example Response:
   * {
   *   "message": "User registered successfully!"
   * }
   */
  register: async (username, email, password) => {
    try {
      const response = await api.post("/auth/register", {
        username,
        email,
        password,
      });
      return response.data;
    } catch (error) {
      // Extract error message from response
      const errorMessage = error.response?.data?.message || "Registration failed. Please try again.";
      throw new Error(errorMessage);
    }
  },

  /**
   * Validate current JWT token
   * Can be used to check if user session is still valid
   * 
   * @returns {Promise<boolean>} True if token is valid
   */
  validateToken: async () => {
    try {
      await api.get("/auth/validate");
      return true;
    } catch (error) {
      return false;
    }
  },
};

export default authService;
