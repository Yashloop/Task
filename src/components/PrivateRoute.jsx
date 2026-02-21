/**
 * =============================================================================
 * PRIVATEROUTE.JSX - Protected Route Component
 * =============================================================================
 * 
 * This component acts as a route guard for protected pages.
 * It checks if the user is authenticated before allowing access.
 * 
 * How it works:
 * 1. Checks authentication status from AuthContext
 * 2. If loading, shows a loading spinner
 * 3. If not authenticated, redirects to login page
 * 4. If authenticated, renders the protected content
 * 
 * Usage in Routes:
 * <Route element={<PrivateRoute />}>
 *   <Route path="/dashboard" element={<Dashboard />} />
 * </Route>
 */

import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

/**
 * PrivateRoute Component
 * Protects routes that require authentication
 * 
 * @returns {JSX.Element} Protected content or redirect to login
 */
const PrivateRoute = () => {
  // Get authentication state from context
  const { isAuthenticated, isLoading } = useAuth();
  
  // Get current location for redirect after login
  const location = useLocation();

  // Show loading spinner while checking authentication
  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-100">
        {/* Loading Spinner */}
        <div className="flex flex-col items-center gap-4">
          <div className="w-12 h-12 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin"></div>
          <p className="text-gray-600 font-medium">Loading...</p>
        </div>
      </div>
    );
  }

  // If not authenticated, redirect to login page
  // Save the current location so we can redirect back after login
  if (!isAuthenticated) {
    return (
      <Navigate 
        to="/login" 
        state={{ from: location }} 
        replace 
      />
    );
  }

  // User is authenticated, render the protected content
  // Outlet renders the child routes defined in App.jsx
  return <Outlet />;
};

export default PrivateRoute;
