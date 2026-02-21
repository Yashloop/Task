/**
 * =============================================================================
 * DASHBOARD.JSX - Main Dashboard Page
 * =============================================================================
 * 
 * This is the main page of the Task Manager application.
 * Features:
 * - Task list display with pagination
 * - Add new tasks
 * - Edit existing tasks
 * - Delete tasks
 * - Update task status (TODO → IN_PROGRESS → DONE)
 * - Filter tasks by status
 * - Search tasks by title
 * - Statistics overview
 * 
 * Connected to:
 * - taskService for API calls
 * - TaskModal for add/edit operations
 * - DeleteConfirmModal for delete confirmation
 */

import { useState, useEffect, useCallback } from "react";
import { taskService, TaskStatus } from "../services/taskService";
import toast from "react-hot-toast";
import { 
  Plus, 
  Search, 
  Filter, 
  Edit2, 
  Trash2, 
  CheckCircle, 
  Clock, 
  AlertCircle,
  ChevronLeft,
  ChevronRight,
  RefreshCw,
  ListTodo
} from "lucide-react";

// Import modal components
import TaskModal from "../components/TaskModal";
import DeleteConfirmModal from "../components/DeleteConfirmModal";

/**
 * Dashboard Component
 * Main page displaying all tasks with management functionality
 * 
 * @returns {JSX.Element} Dashboard page
 */
const Dashboard = () => {
  // =========================================================================
  // STATE MANAGEMENT
  // =========================================================================
  
  // Tasks data state
  const [tasks, setTasks] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  
  // Pagination state
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [pageSize] = useState(10);
  
  // Filter and search state
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [searchQuery, setSearchQuery] = useState("");
  const [debouncedSearch, setDebouncedSearch] = useState("");
  
  // Modal state
  const [isTaskModalOpen, setIsTaskModalOpen] = useState(false);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [selectedTask, setSelectedTask] = useState(null);
  const [taskToDelete, setTaskToDelete] = useState(null);

  // Statistics state
  const [stats, setStats] = useState({
    total: 0,
    todo: 0,
    inProgress: 0,
    done: 0,
  });

  // =========================================================================
  // DEBOUNCED SEARCH
  // =========================================================================
  
  /**
   * Debounce search query to prevent excessive API calls
   * Waits 500ms after user stops typing before searching
   */
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedSearch(searchQuery);
      setCurrentPage(0); // Reset to first page on search
    }, 500);

    return () => clearTimeout(timer);
  }, [searchQuery]);

  // =========================================================================
  // DATA FETCHING
  // =========================================================================
  
  /**
   * Fetch tasks from the API
   * Called on mount and when filters/pagination change
   */
  const fetchTasks = useCallback(async () => {
    setIsLoading(true);
    try {
      const response = await taskService.getAllTasks({
        page: currentPage,
        size: pageSize,
        status: statusFilter,
        search: debouncedSearch,
        sortBy: "createdAt",
        sortDir: "desc",
      });

      setTasks(response.content || []);
      setTotalPages(response.totalPages || 0);
      setTotalElements(response.totalElements || 0);
      
      // Calculate statistics from all tasks (not just current page)
      calculateStats(response.content || []);
    } catch (error) {
      toast.error("Failed to fetch tasks. Please try again.");
      console.error("Error fetching tasks:", error);
    } finally {
      setIsLoading(false);
    }
  }, [currentPage, pageSize, statusFilter, debouncedSearch]);

  /**
   * Calculate task statistics
   * @param {Array} taskList - List of tasks
   */
  const calculateStats = (taskList) => {
    const stats = taskList.reduce(
      (acc, task) => {
        acc.total++;
        if (task.status === TaskStatus.TODO) acc.todo++;
        if (task.status === TaskStatus.IN_PROGRESS) acc.inProgress++;
        if (task.status === TaskStatus.DONE) acc.done++;
        return acc;
      },
      { total: 0, todo: 0, inProgress: 0, done: 0 }
    );
    setStats(stats);
  };

  // Fetch tasks when dependencies change
  useEffect(() => {
    fetchTasks();
  }, [fetchTasks]);

  // =========================================================================
  // EVENT HANDLERS
  // =========================================================================
  
  /**
   * Open modal to add a new task
   */
  const handleAddTask = () => {
    setSelectedTask(null);
    setIsTaskModalOpen(true);
  };

  /**
   * Open modal to edit an existing task
   * @param {Object} task - Task to edit
   */
  const handleEditTask = (task) => {
    setSelectedTask(task);
    setIsTaskModalOpen(true);
  };

  /**
   * Open confirmation modal for task deletion
   * @param {Object} task - Task to delete
   */
  const handleDeleteClick = (task) => {
    setTaskToDelete(task);
    setIsDeleteModalOpen(true);
  };

  /**
   * Confirm and execute task deletion
   */
  const handleDeleteConfirm = async () => {
    if (!taskToDelete) return;

    try {
      await taskService.deleteTask(taskToDelete.id);
      toast.success("Task deleted successfully!");
      setIsDeleteModalOpen(false);
      setTaskToDelete(null);
      fetchTasks();
    } catch (error) {
      toast.error("Failed to delete task. Please try again.");
    }
  };

  /**
   * Handle task save from modal (create or update)
   * @param {Object} taskData - Task data from form
   */
  const handleTaskSave = async (taskData) => {
    try {
      if (selectedTask) {
        // Update existing task
        await taskService.updateTask(selectedTask.id, taskData);
        toast.success("Task updated successfully!");
      } else {
        // Create new task
        await taskService.createTask(taskData);
        toast.success("Task created successfully!");
      }
      setIsTaskModalOpen(false);
      setSelectedTask(null);
      fetchTasks();
    } catch (error) {
      toast.error(error.message || "Failed to save task. Please try again.");
    }
  };

  /**
   * Update task status
   * @param {Object} task - Task to update
   * @param {string} newStatus - New status value
   */
  const handleStatusChange = async (task, newStatus) => {
    try {
      await taskService.updateTaskStatus(task.id, newStatus);
      toast.success(`Task status updated to ${newStatus.replace("_", " ")}`);
      fetchTasks();
    } catch (error) {
      toast.error("Failed to update status. Please try again.");
    }
  };

  /**
   * Handle filter change
   * @param {string} status - Selected status filter
   */
  const handleFilterChange = (status) => {
    setStatusFilter(status);
    setCurrentPage(0); // Reset to first page
  };

  // =========================================================================
  // HELPER FUNCTIONS
  // =========================================================================
  
  /**
   * Get status badge styling based on status
   * @param {string} status - Task status
   * @returns {Object} Badge styling classes and icon
   */
  const getStatusBadge = (status) => {
    switch (status) {
      case TaskStatus.TODO:
        return {
          bg: "bg-yellow-100",
          text: "text-yellow-800",
          icon: <AlertCircle className="w-4 h-4" />,
          label: "To Do",
        };
      case TaskStatus.IN_PROGRESS:
        return {
          bg: "bg-blue-100",
          text: "text-blue-800",
          icon: <Clock className="w-4 h-4" />,
          label: "In Progress",
        };
      case TaskStatus.DONE:
        return {
          bg: "bg-green-100",
          text: "text-green-800",
          icon: <CheckCircle className="w-4 h-4" />,
          label: "Done",
        };
      default:
        return {
          bg: "bg-gray-100",
          text: "text-gray-800",
          icon: null,
          label: status,
        };
    }
  };

  /**
   * Format date for display
   * @param {string} dateString - ISO date string
   * @returns {string} Formatted date
   */
  const formatDate = (dateString) => {
    if (!dateString) return "N/A";
    return new Date(dateString).toLocaleDateString("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  // =========================================================================
  // RENDER
  // =========================================================================
  
  return (
    <div className="space-y-6">
      {/* ===================================================================
          STATISTICS CARDS
          =================================================================== */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Total Tasks */}
        <div className="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div className="flex items-center gap-4">
            <div className="bg-indigo-100 p-3 rounded-lg">
              <ListTodo className="w-6 h-6 text-indigo-600" />
            </div>
            <div>
              <p className="text-sm text-gray-500">Total Tasks</p>
              <p className="text-2xl font-bold text-gray-900">{totalElements}</p>
            </div>
          </div>
        </div>

        {/* To Do Tasks */}
        <div className="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div className="flex items-center gap-4">
            <div className="bg-yellow-100 p-3 rounded-lg">
              <AlertCircle className="w-6 h-6 text-yellow-600" />
            </div>
            <div>
              <p className="text-sm text-gray-500">To Do</p>
              <p className="text-2xl font-bold text-gray-900">{stats.todo}</p>
            </div>
          </div>
        </div>

        {/* In Progress Tasks */}
        <div className="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div className="flex items-center gap-4">
            <div className="bg-blue-100 p-3 rounded-lg">
              <Clock className="w-6 h-6 text-blue-600" />
            </div>
            <div>
              <p className="text-sm text-gray-500">In Progress</p>
              <p className="text-2xl font-bold text-gray-900">{stats.inProgress}</p>
            </div>
          </div>
        </div>

        {/* Done Tasks */}
        <div className="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div className="flex items-center gap-4">
            <div className="bg-green-100 p-3 rounded-lg">
              <CheckCircle className="w-6 h-6 text-green-600" />
            </div>
            <div>
              <p className="text-sm text-gray-500">Completed</p>
              <p className="text-2xl font-bold text-gray-900">{stats.done}</p>
            </div>
          </div>
        </div>
      </div>

      {/* ===================================================================
          CONTROLS - Search, Filter, Add Button
          =================================================================== */}
      <div className="bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col lg:flex-row gap-4 items-start lg:items-center justify-between">
          {/* Search Bar */}
          <div className="relative flex-1 w-full lg:max-w-md">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
            <input
              type="text"
              placeholder="Search tasks by title..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="w-full pl-10 pr-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors"
            />
          </div>

          {/* Filter and Actions */}
          <div className="flex flex-wrap gap-3 items-center">
            {/* Status Filter Dropdown */}
            <div className="flex items-center gap-2">
              <Filter className="w-5 h-5 text-gray-400" />
              <select
                value={statusFilter}
                onChange={(e) => handleFilterChange(e.target.value)}
                className="border border-gray-300 rounded-lg px-3 py-2.5 focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 bg-white"
              >
                <option value="ALL">All Status</option>
                <option value={TaskStatus.TODO}>To Do</option>
                <option value={TaskStatus.IN_PROGRESS}>In Progress</option>
                <option value={TaskStatus.DONE}>Done</option>
              </select>
            </div>

            {/* Refresh Button */}
            <button
              onClick={fetchTasks}
              className="p-2.5 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors"
              title="Refresh"
            >
              <RefreshCw className={`w-5 h-5 text-gray-600 ${isLoading ? "animate-spin" : ""}`} />
            </button>

            {/* Add Task Button */}
            <button
              onClick={handleAddTask}
              className="flex items-center gap-2 bg-indigo-600 text-white px-4 py-2.5 rounded-lg hover:bg-indigo-700 transition-colors font-medium"
            >
              <Plus className="w-5 h-5" />
              Add Task
            </button>
          </div>
        </div>
      </div>

      {/* ===================================================================
          TASKS TABLE
          =================================================================== */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          /* Loading State */
          <div className="flex items-center justify-center py-20">
            <div className="flex flex-col items-center gap-4">
              <div className="w-10 h-10 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin" />
              <p className="text-gray-500">Loading tasks...</p>
            </div>
          </div>
        ) : tasks.length === 0 ? (
          /* Empty State */
          <div className="flex flex-col items-center justify-center py-20">
            <ListTodo className="w-16 h-16 text-gray-300 mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No tasks found</h3>
            <p className="text-gray-500 mb-6">
              {searchQuery || statusFilter !== "ALL"
                ? "Try adjusting your filters or search query"
                : "Get started by creating your first task"}
            </p>
            <button
              onClick={handleAddTask}
              className="flex items-center gap-2 bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700 transition-colors"
            >
              <Plus className="w-5 h-5" />
              Add Task
            </button>
          </div>
        ) : (
          /* Tasks Table */
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-gray-50 border-b border-gray-200">
                <tr>
                  <th className="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">
                    Title
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">
                    Description
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">
                    Status
                  </th>
                  <th className="px-6 py-4 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">
                    Created At
                  </th>
                  <th className="px-6 py-4 text-right text-xs font-semibold text-gray-500 uppercase tracking-wider">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-200">
                {tasks.map((task) => {
                  const statusBadge = getStatusBadge(task.status);
                  return (
                    <tr key={task.id} className="hover:bg-gray-50 transition-colors">
                      {/* Title */}
                      <td className="px-6 py-4">
                        <p className="font-medium text-gray-900 truncate max-w-xs">
                          {task.title}
                        </p>
                      </td>
                      
                      {/* Description */}
                      <td className="px-6 py-4">
                        <p className="text-gray-500 truncate max-w-md">
                          {task.description || "—"}
                        </p>
                      </td>
                      
                      {/* Status with Dropdown */}
                      <td className="px-6 py-4">
                        <select
                          value={task.status}
                          onChange={(e) => handleStatusChange(task, e.target.value)}
                          className={`${statusBadge.bg} ${statusBadge.text} px-3 py-1.5 rounded-full text-sm font-medium border-0 cursor-pointer focus:ring-2 focus:ring-indigo-500`}
                        >
                          <option value={TaskStatus.TODO}>To Do</option>
                          <option value={TaskStatus.IN_PROGRESS}>In Progress</option>
                          <option value={TaskStatus.DONE}>Done</option>
                        </select>
                      </td>
                      
                      {/* Created At */}
                      <td className="px-6 py-4">
                        <p className="text-sm text-gray-500">
                          {formatDate(task.createdAt)}
                        </p>
                      </td>
                      
                      {/* Actions */}
                      <td className="px-6 py-4 text-right">
                        <div className="flex justify-end gap-2">
                          <button
                            onClick={() => handleEditTask(task)}
                            className="p-2 text-indigo-600 hover:bg-indigo-50 rounded-lg transition-colors"
                            title="Edit Task"
                          >
                            <Edit2 className="w-4 h-4" />
                          </button>
                          <button
                            onClick={() => handleDeleteClick(task)}
                            className="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                            title="Delete Task"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        {/* ===================================================================
            PAGINATION
            =================================================================== */}
        {!isLoading && tasks.length > 0 && (
          <div className="px-6 py-4 border-t border-gray-200 flex flex-col sm:flex-row items-center justify-between gap-4">
            {/* Page Info */}
            <p className="text-sm text-gray-500">
              Showing {currentPage * pageSize + 1} to{" "}
              {Math.min((currentPage + 1) * pageSize, totalElements)} of{" "}
              {totalElements} tasks
            </p>

            {/* Pagination Controls */}
            <div className="flex items-center gap-2">
              <button
                onClick={() => setCurrentPage((prev) => Math.max(0, prev - 1))}
                disabled={currentPage === 0}
                className="flex items-center gap-1 px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                <ChevronLeft className="w-4 h-4" />
                Previous
              </button>

              {/* Page Numbers */}
              <div className="flex items-center gap-1">
                {Array.from({ length: Math.min(5, totalPages) }, (_, i) => {
                  let pageNum;
                  if (totalPages <= 5) {
                    pageNum = i;
                  } else if (currentPage < 3) {
                    pageNum = i;
                  } else if (currentPage > totalPages - 4) {
                    pageNum = totalPages - 5 + i;
                  } else {
                    pageNum = currentPage - 2 + i;
                  }
                  return (
                    <button
                      key={pageNum}
                      onClick={() => setCurrentPage(pageNum)}
                      className={`w-10 h-10 rounded-lg text-sm font-medium transition-colors ${
                        currentPage === pageNum
                          ? "bg-indigo-600 text-white"
                          : "text-gray-700 hover:bg-gray-100"
                      }`}
                    >
                      {pageNum + 1}
                    </button>
                  );
                })}
              </div>

              <button
                onClick={() => setCurrentPage((prev) => Math.min(totalPages - 1, prev + 1))}
                disabled={currentPage >= totalPages - 1}
                className="flex items-center gap-1 px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                Next
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}
      </div>

      {/* ===================================================================
          MODALS
          =================================================================== */}
      
      {/* Task Add/Edit Modal */}
      <TaskModal
        isOpen={isTaskModalOpen}
        onClose={() => {
          setIsTaskModalOpen(false);
          setSelectedTask(null);
        }}
        onSave={handleTaskSave}
        task={selectedTask}
      />

      {/* Delete Confirmation Modal */}
      <DeleteConfirmModal
        isOpen={isDeleteModalOpen}
        onClose={() => {
          setIsDeleteModalOpen(false);
          setTaskToDelete(null);
        }}
        onConfirm={handleDeleteConfirm}
        taskTitle={taskToDelete?.title}
      />
    </div>
  );
};

export default Dashboard;
