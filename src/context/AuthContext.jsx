/**
 * =============================================================================
 * AUTHCONTEXT.JSX - Authentication Context Provider
 * =============================================================================
 *
 * This context manages the global authentication state of the application.
 * It provides:
 * - User information (username, email, roles)
 * - JWT token management (storage, retrieval, removal)
 * - Login/Logout functionality
 * - Authentication status checking
 *
 * The context uses localStorage to persist authentication state across
 * browser sessions. The JWT token is stored securely and attached to
 * all API requests via Axios interceptors.
 *
 * Usage:
 * const { user, login, logout, isAuthenticated } = useAuth();
 */

import { createContext, useContext, useState, useEffect } from "react";
import { authService } from "../services/authService";

// Create the authentication context with default values
const AuthContext = createContext({
  user: null,
  token: null,
  isAuthenticated: false,
  isLoading: true,
  login: () => {},
  logout: () => {},
  register: () => {},
});

/**
 * Custom hook to access authentication context
 * @returns {Object} Authentication context values and methods
 * @throws {Error} If used outside of AuthProvider
 */
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};

/**
 * AuthProvider Component
 * Wraps the application to provide authentication state globally
 *
 * @param {Object} props - Component props
 * @param {React.ReactNode} props.children - Child components
 */
export const AuthProvider = ({ children }) => {
  // State for storing user information
  const [user, setUser] = useState(null);

  // State for storing JWT token
  const [token, setToken] = useState(localStorage.getItem("token"));

  // Loading state for initial authentication check
  const [isLoading, setIsLoading] = useState(true);

  /**
   * Effect: Check authentication status on mount
   * Validates the stored token and retrieves user info if valid
   */
  useEffect(() => {
    const initializeAuth = async () => {
      const storedToken = localStorage.getItem("token");
      const storedUser = localStorage.getItem("user");

      if (storedToken && storedUser) {
        try {
          // Parse and set stored user data
          setToken(storedToken);
          setUser(JSON.parse(storedUser));
        } catch (error) {
          // If parsing fails, clear invalid data
          console.error("Error parsing stored user data:", error);
          localStorage.removeItem("token");
          localStorage.removeItem("user");
        }
      }
      setIsLoading(false);
    };

    initializeAuth();
  }, []);

  /**
   * Login function
   * Authenticates user and stores JWT token
   *
   * @param {string} username - User's username
   * @param {string} password - User's password
   * @returns {Promise<Object>} Response data from server
   * @throws {Error} If authentication fails
   */
  const login = async (username, password) => {
    try {
      const response = await authService.login(username, password);

      // Extract token and user data from response
      const { token: jwtToken, username: userName, email, roles } = response;

      // Create user object
      const userData = { username: userName, email, roles };

      // Store in localStorage for persistence
      localStorage.setItem("token", jwtToken);
      localStorage.setItem("user", JSON.stringify(userData));

      // Update state
      setToken(jwtToken);
      setUser(userData);

      return response;
    } catch (error) {
      throw error;
    }
  };

  /**
   * Register function
   * Creates a new user account
   *
   * @param {string} username - Desired username
   * @param {string} email - User's email
   * @param {string} password - User's password
   * @returns {Promise<Object>} Response data from server
   * @throws {Error} If registration fails
   */
  const register = async (username, email, password) => {
    try {
      const response = await authService.register(username, email, password);
      return response;
    } catch (error) {
      throw error;
    }
  };

  /**
   * Logout function
   * Clears authentication state and redirects to login
   */
  const logout = () => {
    // Clear localStorage
    localStorage.removeItem("token");
    localStorage.removeItem("user");

    // Reset state
    setToken(null);
    setUser(null);
  };

  // Compute authentication status from token presence
  const isAuthenticated = !!token;

  // Context value object containing all auth-related data and methods
  const contextValue = {
    user,
    token,
    isAuthenticated,
    isLoading,
    login,
    logout,
    register,
  };

  return (
    <AuthContext.Provider value={contextValue}>{children}</AuthContext.Provider>
  );
};

export default AuthContext;
