/**
 * =============================================================================
 * DELETECONFIRMMODAL.JSX - Delete Confirmation Modal Component
 * =============================================================================
 * 
 * This modal component displays a confirmation dialog before deleting a task.
 * Features:
 * - Warning message with task title
 * - Confirm and cancel buttons
 * - Accessible modal with keyboard support
 * - Prevents accidental deletions
 * 
 * Props:
 * - isOpen: Boolean to control modal visibility
 * - onClose: Function to close the modal
 * - onConfirm: Function to execute deletion
 * - taskTitle: Title of the task being deleted
 */

import { useEffect, useState } from "react";
import { X, Trash2, AlertTriangle } from "lucide-react";

/**
 * DeleteConfirmModal Component
 * Confirmation dialog for task deletion
 * 
 * @param {Object} props - Component props
 * @param {boolean} props.isOpen - Controls modal visibility
 * @param {Function} props.onClose - Handler for closing modal
 * @param {Function} props.onConfirm - Handler for confirming deletion
 * @param {string} props.taskTitle - Title of task being deleted
 * @returns {JSX.Element|null} Modal component or null if closed
 */
const DeleteConfirmModal = ({ isOpen, onClose, onConfirm, taskTitle }) => {
  // Loading state for delete operation
  const [isDeleting, setIsDeleting] = useState(false);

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
   * Handle delete confirmation
   */
  const handleConfirm = async () => {
    setIsDeleting(true);
    try {
      await onConfirm();
    } finally {
      setIsDeleting(false);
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
            className="relative bg-white rounded-2xl shadow-xl max-w-md w-full transform transition-all"
            onClick={(e) => e.stopPropagation()}
          >
            {/* =================================================================
                CLOSE BUTTON
                ================================================================= */}
            <button
              onClick={onClose}
              className="absolute top-4 right-4 p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-100 rounded-lg transition-colors"
              aria-label="Close modal"
            >
              <X className="w-5 h-5" />
            </button>

            {/* =================================================================
                MODAL CONTENT
                ================================================================= */}
            <div className="p-6 text-center">
              {/* Warning Icon */}
              <div className="mx-auto w-16 h-16 bg-red-100 rounded-full flex items-center justify-center mb-4">
                <AlertTriangle className="w-8 h-8 text-red-600" />
              </div>

              {/* Title */}
              <h2 className="text-xl font-semibold text-gray-900 mb-2">
                Delete Task
              </h2>

              {/* Warning Message */}
              <p className="text-gray-500 mb-2">
                Are you sure you want to delete this task?
              </p>
              
              {/* Task Title */}
              {taskTitle && (
                <p className="text-gray-900 font-medium bg-gray-100 px-4 py-2 rounded-lg inline-block mb-4">
                  "{taskTitle}"
                </p>
              )}

              {/* Additional Warning */}
              <p className="text-sm text-red-600 mb-6">
                This action cannot be undone.
              </p>

              {/* =================================================================
                  ACTION BUTTONS
                  ================================================================= */}
              <div className="flex justify-center gap-3">
                <button
                  type="button"
                  onClick={onClose}
                  disabled={isDeleting}
                  className="px-6 py-2.5 border border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-100 transition-colors disabled:opacity-50"
                >
                  Cancel
                </button>
                <button
                  type="button"
                  onClick={handleConfirm}
                  disabled={isDeleting}
                  className="flex items-center gap-2 px-6 py-2.5 bg-red-600 text-white rounded-lg font-medium hover:bg-red-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {isDeleting ? (
                    <>
                      <div className="w-4 h-4 border-2 border-white border-t-transparent rounded-full animate-spin" />
                      Deleting...
                    </>
                  ) : (
                    <>
                      <Trash2 className="w-4 h-4" />
                      Delete Task
                    </>
                  )}
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  );
};

export default DeleteConfirmModal;
