/**
 * =============================================================================
 * LAYOUT.JSX - Application Layout Component
 * =============================================================================
 * 
 * This component provides the main layout structure for authenticated pages.
 * It includes:
 * - Header with navigation and user info
 * - Logout button
 * - Main content area
 * - Consistent styling across all pages
 * 
 * The Outlet component from React Router renders the child routes
 * defined in App.jsx within this layout.
 */

import { Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { 
  ClipboardList, 
  LogOut, 
  User,
  LayoutDashboard 
} from "lucide-react";

/**
 * Layout Component
 * Wraps all authenticated pages with header and navigation
 * 
 * @returns {JSX.Element} Layout with header and content area
 */
const Layout = () => {
  // Get user info and logout function from auth context
  const { user, logout } = useAuth();
  
  // Navigation hook for redirects
  const navigate = useNavigate();

  /**
   * Handle user logout
   * Clears authentication and redirects to login
   */
  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {/* =====================================================================
          HEADER - Navigation Bar
          ===================================================================== */}
      <header className="bg-white shadow-sm border-b border-gray-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            {/* Logo and Brand Name */}
            <div className="flex items-center gap-3">
              <div className="bg-indigo-600 p-2 rounded-lg">
                <ClipboardList className="w-6 h-6 text-white" />
              </div>
              <div>
                <h1 className="text-xl font-bold text-gray-900">
                  Task Manager
                </h1>
                <p className="text-xs text-gray-500">
                  Project Management System
                </p>
              </div>
            </div>

            {/* Navigation Links */}
            <nav className="hidden md:flex items-center gap-6">
              <a 
                href="/dashboard" 
                className="flex items-center gap-2 text-gray-600 hover:text-indigo-600 transition-colors"
              >
                <LayoutDashboard className="w-4 h-4" />
                Dashboard
              </a>
            </nav>

            {/* User Info and Logout */}
            <div className="flex items-center gap-4">
              {/* User Badge */}
              <div className="flex items-center gap-2 bg-gray-100 px-3 py-2 rounded-lg">
                <div className="bg-indigo-600 p-1.5 rounded-full">
                  <User className="w-4 h-4 text-white" />
                </div>
                <div className="hidden sm:block">
                  <p className="text-sm font-medium text-gray-900">
                    {user?.username || "User"}
                  </p>
                  <p className="text-xs text-gray-500">
                    {user?.email || "user@example.com"}
                  </p>
                </div>
              </div>

              {/* Logout Button */}
              <button
                onClick={handleLogout}
                className="flex items-center gap-2 px-4 py-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                title="Logout"
              >
                <LogOut className="w-5 h-5" />
                <span className="hidden sm:inline font-medium">Logout</span>
              </button>
            </div>
          </div>
        </div>
      </header>

      {/* =====================================================================
          MAIN CONTENT AREA
          ===================================================================== */}
      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Outlet renders the child routes (Dashboard, etc.) */}
        <Outlet />
      </main>

      {/* =====================================================================
          FOOTER
          ===================================================================== */}
      <footer className="bg-white border-t border-gray-200 mt-auto">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <p className="text-center text-sm text-gray-500">
            © {new Date().getFullYear()} Task Manager - Project Management System
          </p>
        </div>
      </footer>
    </div>
  );
};

export default Layout;
