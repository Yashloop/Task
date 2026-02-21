/**
 * =============================================================================
 * APP.JSX - Main Application Component
 * =============================================================================
 * 
 * This component defines all the routes for the application.
 * It uses React Router for navigation and implements:
 * - Public routes (Login, Register)
 * - Protected routes (Dashboard, Tasks) - requires authentication
 * - Route guards using PrivateRoute component
 * 
 * Routes:
 * - /login - User login page
 * - /register - User registration page
 * - /dashboard - Main dashboard (protected)
 * - / - Redirects to dashboard
 */

import { Routes, Route, Navigate } from "react-router-dom";
import { useAuth } from "./context/AuthContext";

// Page Components
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";

// Layout Components
import Layout from "./components/Layout";
import PrivateRoute from "./components/PrivateRoute";

/**
 * Main App component that defines the routing structure
 * @returns {JSX.Element} The complete application with routing
 */
function App() {
  const { isAuthenticated } = useAuth();

  return (
    <Routes>
      {/* Public Routes - Accessible without authentication */}
      <Route 
        path="/login" 
        element={
          // Redirect to dashboard if already authenticated
          isAuthenticated ? <Navigate to="/dashboard" replace /> : <Login />
        } 
      />
      <Route 
        path="/register" 
        element={
          isAuthenticated ? <Navigate to="/dashboard" replace /> : <Register />
        } 
      />

      {/* Protected Routes - Require authentication */}
      <Route element={<PrivateRoute />}>
        {/* Layout wraps all authenticated pages with header and navigation */}
        <Route element={<Layout />}>
          <Route path="/dashboard" element={<Dashboard />} />
        </Route>
      </Route>

      {/* Default Route - Redirect to dashboard */}
      <Route path="/" element={<Navigate to="/dashboard" replace />} />
      
      {/* 404 - Catch all unknown routes */}
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}

export default App;
