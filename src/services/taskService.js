/**
 * =============================================================================
 * TASKSERVICE.JS - Task Management API Service
 * =============================================================================
 * 
 * This service handles all task-related API calls.
 * It communicates with the Spring Boot backend for CRUD operations:
 * - GET /api/tasks - Get all tasks (with pagination, filtering, searching)
 * - GET /api/tasks/:id - Get single task by ID
 * - POST /api/tasks - Create new task
 * - PUT /api/tasks/:id - Update existing task
 * - PATCH /api/tasks/:id/status - Update task status only
 * - DELETE /api/tasks/:id - Delete task
 * 
 * Task Status Flow: TODO -> IN_PROGRESS -> DONE
 * 
 * All methods return promises that resolve to the response data
 * or reject with an error message.
 */

import api from "./api";

/**
 * Task Status Enum
 * Defines the possible states a task can be in
 */
export const TaskStatus = {
  TODO: "TODO",
  IN_PROGRESS: "IN_PROGRESS",
  DONE: "DONE",
};

/**
 * Task Service Object
 * Contains all task-related API methods
 */
export const taskService = {
  /**
   * Get all tasks with pagination, filtering, and searching
   * 
   * @param {Object} params - Query parameters
   * @param {number} params.page - Page number (0-indexed)
   * @param {number} params.size - Number of items per page
   * @param {string} params.status - Filter by status (optional)
   * @param {string} params.search - Search by title (optional)
   * @param {string} params.sortBy - Sort field (default: "createdAt")
   * @param {string} params.sortDir - Sort direction ("asc" or "desc")
   * @returns {Promise<Object>} Paginated response containing:
   *   - content: Array of tasks
   *   - totalPages: Total number of pages
   *   - totalElements: Total number of tasks
   *   - currentPage: Current page number
   *   - size: Page size
   * 
   * Example Response:
   * {
   *   "content": [
   *     { "id": 1, "title": "Task 1", "status": "TODO", ... },
   *     { "id": 2, "title": "Task 2", "status": "IN_PROGRESS", ... }
   *   ],
   *   "totalPages": 5,
   *   "totalElements": 50,
   *   "currentPage": 0,
   *   "size": 10
   * }
   */
  getAllTasks: async (params = {}) => {
    try {
      // Build query parameters
      const queryParams = new URLSearchParams();
      
      // Add pagination parameters
      queryParams.append("page", params.page || 0);
      queryParams.append("size", params.size || 10);
      
      // Add sorting parameters
      if (params.sortBy) {
        queryParams.append("sortBy", params.sortBy);
      }
      if (params.sortDir) {
        queryParams.append("sortDir", params.sortDir);
      }
      
      // Add filter by status if provided
      if (params.status && params.status !== "ALL") {
        queryParams.append("status", params.status);
      }
      
      // Add search by title if provided
      if (params.search && params.search.trim() !== "") {
        queryParams.append("search", params.search.trim());
      }
      
      const response = await api.get(`/tasks?${queryParams.toString()}`);
      return response.data;
    } catch (error) {
      const errorMessage = error.response?.data?.message || "Failed to fetch tasks.";
      throw new Error(errorMessage);
    }
  },

  /**
   * Get a single task by ID
   * 
   * @param {number} id - Task ID
   * @returns {Promise<Object>} Task object
   * @throws {Error} If task not found or fetch fails
   */
  getTaskById: async (id) => {
    try {
      const response = await api.get(`/tasks/${id}`);
      return response.data;
    } catch (error) {
      const errorMessage = error.response?.data?.message || "Failed to fetch task.";
      throw new Error(errorMessage);
    }
  },

  /**
   * Create a new task
   * 
   * @param {Object} taskData - Task data
   * @param {string} taskData.title - Task title (required, non-blank)
   * @param {string} taskData.description - Task description (optional)
   * @param {string} taskData.status - Task status (defaults to TODO)
   * @returns {Promise<Object>} Created task object
   * @throws {Error} If validation fails or create fails
   * 
   * Example Request:
   * {
   *   "title": "Complete project documentation",
   *   "description": "Write comprehensive docs for the API",
   *   "status": "TODO"
   * }
   */
  createTask: async (taskData) => {
    try {
      const response = await api.post("/tasks", {
        title: taskData.title,
        description: taskData.description || "",
        status: taskData.status || TaskStatus.TODO,
      });
      return response.data;
    } catch (error) {
      const errorMessage = error.response?.data?.message || "Failed to create task.";
      throw new Error(errorMessage);
    }
  },

  /**
   * Update an existing task
   * 
   * @param {number} id - Task ID to update
   * @param {Object} taskData - Updated task data
   * @param {string} taskData.title - Task title
   * @param {string} taskData.description - Task description
   * @param {string} taskData.status - Task status
   * @returns {Promise<Object>} Updated task object
   * @throws {Error} If task not found or update fails
   */
  updateTask: async (id, taskData) => {
    try {
      const response = await api.put(`/tasks/${id}`, {
        title: taskData.title,
        description: taskData.description,
        status: taskData.status,
      });
      return response.data;
    } catch (error) {
      const errorMessage = error.response?.data?.message || "Failed to update task.";
      throw new Error(errorMessage);
    }
  },

  /**
   * Update only the status of a task
   * Useful for quick status changes (e.g., drag-and-drop)
   * 
   * @param {number} id - Task ID
   * @param {string} status - New status (TODO, IN_PROGRESS, DONE)
   * @returns {Promise<Object>} Updated task object
   * @throws {Error} If task not found or update fails
   */
  updateTaskStatus: async (id, status) => {
    try {
      const response = await api.patch(`/tasks/${id}/status`, { status });
      return response.data;
    } catch (error) {
      const errorMessage = error.response?.data?.message || "Failed to update task status.";
      throw new Error(errorMessage);
    }
  },

  /**
   * Delete a task by ID
   * 
   * @param {number} id - Task ID to delete
   * @returns {Promise<void>}
   * @throws {Error} If task not found or delete fails
   */
  deleteTask: async (id) => {
    try {
      await api.delete(`/tasks/${id}`);
    } catch (error) {
      const errorMessage = error.response?.data?.message || "Failed to delete task.";
      throw new Error(errorMessage);
    }
  },
};

export default taskService;
