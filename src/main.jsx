/**
 * =============================================================================
 * MAIN.JSX - Application Entry Point
 * =============================================================================
 * 
 * This is the main entry point for the React application.
 * It sets up:
 * - React StrictMode for development warnings
 * - BrowserRouter for client-side routing
 * - AuthProvider for authentication context
 * - Toaster for notification messages
 * 
 * The application uses:
 * - React Router DOM for navigation
 * - Context API for state management (Auth)
 * - react-hot-toast for notifications
 */

import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import { Toaster } from "react-hot-toast";
import { AuthProvider } from "./context/AuthContext";
import App from "./App";
import "./index.css";

// Create root element and render the application
createRoot(document.getElementById("root")).render(
  <StrictMode>
    {/* BrowserRouter enables client-side routing */}
    <BrowserRouter>
      {/* AuthProvider wraps the app to provide authentication state globally */}
      <AuthProvider>
        {/* Main App component containing all routes */}
        <App />
        {/* Toaster component for displaying notifications */}
        <Toaster 
          position="top-right"
          toastOptions={{
            duration: 3000,
            style: {
              background: '#363636',
              color: '#fff',
            },
            success: {
              style: {
                background: '#10b981',
              },
            },
            error: {
              style: {
                background: '#ef4444',
              },
            },
          }}
        />
      </AuthProvider>
    </BrowserRouter>
  </StrictMode>
);
