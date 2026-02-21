/**
 * =============================================================================
 * TASKMODAL.JSX - Task Add/Edit Modal Component
 * =============================================================================
 * 
 * This modal component handles both creating new tasks and editing existing ones.
 * Features:
 * - Dynamic title based on mode (Add/Edit)
 * - Form validation
 * - Status dropdown
 * - Accessible modal with keyboard support
 * - Smooth animations
 * 
 * Props:
 * - isOpen: Boolean to control modal visibility
 * - onClose: Function to close the modal
 * - onSave: Function to handle form submission
 * - task: Existing task object for edit mode (null for create mode)
 */

import { useState, useEffect } from "react";
import { X, Save, Plus } from "lucide-react";
import { TaskStatus } from "../services/taskService";

/**
 * TaskModal Component
 * Modal dialog for adding/editing tasks
 * 
 * @param {Object} props - Component props
 * @param {boolean} props.isOpen - Controls modal visibility
 * @param {Function} props.onClose - Handler for closing modal
 * @param {Function} props.onSave - Handler for saving task
 * @param {Object|null} props.task - Task to edit (null for new task)
 * @returns {JSX.Element|null} Modal component or null if closed
 */
const TaskModal = ({ isOpen, onClose, onSave, task }) => {
  // Form state
  const [formData, setFormData] = useState({
    title: "",
    description: "",
    status: TaskStatus.TODO,
  });

  // Validation errors
  const [errors, setErrors] = useState({});
  
  // Loading state for save operation
  const [isSaving, setIsSaving] = useState(false);

  // Determine if we're in edit mode
  const isEditMode = !!task;

  /**
   * Effect: Populate form with task data when editing
   * Resets form when opening in create mode
   */
  useEffect(() => {
    if (isOpen) {
      if (task) {
        // Edit mode - populate form with existing data
        setFormData({
          title: task.title || "",
          description: task.description || "",
          status: task.status || TaskStatus.TODO,
        });
      } else {
        // Create mode - reset form
        setFormData({
          title: "",
          description: "",
          status: TaskStatus.TODO,
        });
      }
      // Clear any previous errors
      setErrors({});
    }
  }, [isOpen, task]);

  /**
   * Effect: Handle escape key to close modal
   */
  useEffect(() => {
    const handleEscape = (e) => {
      if (e.key === "Escape" && isOpen) {
        onClose();
      }
    };

    document.addEventListener("keydown", handleEscape);
    return () => document.removeEventListener("keydown", handleEscape);
  }, [isOpen, onClose]);

  /**
   * Effect: Prevent body scroll when modal is open
   */
  useEffect(() => {
    if (isOpen) {
      document.body.style.overflow = "hidden";
    } else {
      document.body.style.overflow = "unset";
    }
    return () => {
      document.body.style.overflow = "unset";
    };
  }, [isOpen]);

  /**
   * Handle input changes
   * @param {React.ChangeEvent} e - Input change event
   */
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
    // Clear error for this field
    if (errors[name]) {
      setErrors((prev) => ({
        ...prev,
        [name]: "",
      }));
    }
  };

  /**
   * Validate form fields
   * @returns {Object} Validation errors
   */
  const validateForm = () => {
    const newErrors = {};

    if (!formData.title.trim()) {
      newErrors.title = "Title is required";
    } else if (formData.title.length > 100) {
      newErrors.title = "Title must be less than 100 characters";
    }

    if (formData.description && formData.description.length > 500) {
      newErrors.description = "Description must be less than 500 characters";
    }

    return newErrors;
  };

  /**
   * Handle form submission
   * @param {React.FormEvent} e - Form submit event
   */
  const handleSubmit = async (e) => {
    e.preventDefault();

    // Validate form
    const validationErrors = validateForm();
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setIsSaving(true);
    try {
      await onSave(formData);
    } finally {
      setIsSaving(false);
    }
  };

  // Don't render if modal is closed
  if (!isOpen) return null;

  return (
    <>
      {/* =====================================================================
          MODAL BACKDROP
          ===================================================================== */}
      <div 
        className="fixed inset-0 bg-black/50 z-40 transition-opacity"
        onClick={onClose}
        aria-hidden="true"
      />

      {/* =====================================================================
          MODAL DIALOG
          ===================================================================== */}
      <div className="fixed inset-0 z-50 overflow-y-auto">
        <div className="flex min-h-full items-center justify-center p-4">
          <div 
            className="relative bg-white rounded-2xl shadow-xl max-w-lg w-full transform transition-all"
            onClick={(e) => e.stopPropagation()}
          >
            {/* =================================================================
                MODAL HEADER
                ================================================================= */}
            <div className="flex items-center justify-between p-6 border-b border-gray-200">
              <h2 className="text-xl font-semibold text-gray-900">
                {isEditMode ? "Edit Task" : "Add New Task"}
              </h2>
              <button
                onClick={onClose}
                className="p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-100 rounded-lg transition-colors"
                aria-label="Close modal"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* =================================================================
                MODAL BODY - FORM
                ================================================================= */}
            <form onSubmit={handleSubmit}>
              <div className="p-6 space-y-5">
                {/* Title Field */}
                <div>
                  <label 
                    htmlFor="title" 
                    className="block text-sm font-medium text-gray-700 mb-1"
                  >
                    Title <span className="text-red-500">*</span>
                  </label>
                  <input
                    id="title"
                    name="title"
                    type="text"
                    value={formData.title}
                    onChange={handleChange}
                    className={`w-full px-4 py-2.5 border ${
                      errors.title ? "border-red-300" : "border-gray-300"
                    } rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors`}
                    placeholder="Enter task title"
                    maxLength={100}
                  />
                  <div className="flex justify-between mt-1">
                    {errors.title ? (
                      <p className="text-sm text-red-600">{errors.title}</p>
                    ) : (
                      <span />
                    )}
                    <p className="text-xs text-gray-400">
                      {formData.title.length}/100
                    </p>
                  </div>
                </div>

                {/* Description Field */}
                <div>
                  <label 
                    htmlFor="description" 
                    className="block text-sm font-medium text-gray-700 mb-1"
                  >
                    Description
                  </label>
                  <textarea
                    id="description"
                    name="description"
                    value={formData.description}
                    onChange={handleChange}
                    rows={4}
                    className={`w-full px-4 py-2.5 border ${
                      errors.description ? "border-red-300" : "border-gray-300"
                    } rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 transition-colors resize-none`}
                    placeholder="Enter task description (optional)"
                    maxLength={500}
                  />
                  <div className="flex justify-between mt-1">
                    {errors.description ? (
                      <p className="text-sm text-red-600">{errors.description}</p>
                    ) : (
                      <span />
                    )}
                    <p className="text-xs text-gray-400">
                      {formData.description.length}/500
                    </p>
                  </div>
                </div>

                {/* Status Field */}
                <div>
                  <label 
                    htmlFor="status" 
                    className="block text-sm font-medium text-gray-700 mb-1"
                  >
                    Status
                  </label>
                  <select
                    id="status"
                    name="status"
                    value={formData.status}
                    onChange={handleChange}
                    className="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500 bg-white transition-colors"
                  >
                    <option value={TaskStatus.TODO}>To Do</option>
                    <option value={TaskStatus.IN_PROGRESS}>In Progress</option>
                    <option value={TaskStatus.DONE}>Done</option>
                  </select>
                </div>
              </div>

              {/* =================================================================
                  MODAL FOOTER - ACTIONS
                  ================================================================= */}
              <div className="flex justify-end gap-3 px-6 py-4 border-t border-gray-200 bg-gray-50 rounded-b-2xl">
                <button
                  type="button"
                  onClick={onClose}
                  className="px-4 py-2.5 border border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-100 transition-colors"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={isSaving}
                  className="flex items-center gap-2 px-4 py-2.5 bg-indigo-600 text-white rounded-lg font-medium hover:bg-indigo-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {isSaving ? (
                    <>
                      <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                      Saving...
                    </>
                  ) : isEditMode ? (
                    <>
                      <Save className="w-4 h-4" />
                      Update Task
                    </>
                  ) : (
                    <>
                      <Plus className="w-4 h-4" />
                      Create Task
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </>
  );
};

export default TaskModal;
