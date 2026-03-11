import { useState, useEffect, useCallback } from 'react';
import { 
  PlusIcon, 
  ChevronLeftIcon, 
  ChevronRightIcon,
  ExclamationCircleIcon
} from '@heroicons/react/24/outline';
import QuestionFilters from './QuestionFilters';
import QuestionCard from './QuestionCard';
import QuestionDetailModal from './QuestionDetailModal';
import QuestionForm from './QuestionForm';
import ConfirmDialog from '../Common/ConfirmDialog';
import SkeletonLoader from '../Common/SkeletonLoader';
import questionService from '../../services/questionService';

/**
 * QuestionList - Danh sách câu hỏi với pagination và filters
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5
 * Validates:
 *   - Property 20: Cấu trúc danh sách câu hỏi
 *   - Property 21: Lọc theo môn học
 *   - Property 22: Lọc theo độ khó
 *   - Property 23: Tìm kiếm theo nội dung
 *   - Property 24: Hiển thị chi tiết câu hỏi đầy đủ
 */
const QuestionList = ({ 
  onCreateQuestion,
  showCreateButton = true,
  initialFilters = {},
  pageSize = 10
}) => {
  // State
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  // Pagination state
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  
  // Filter state
  const [filters, setFilters] = useState({
    search: '',
    subjectId: '',
    topicId: '',
    difficulty: '',
    cognitiveLevel: '',
    type: '',
    ...initialFilters
  });

  // Modal states
  const [selectedQuestion, setSelectedQuestion] = useState(null);
  const [showDetailModal, setShowDetailModal] = useState(false);
  const [showFormModal, setShowFormModal] = useState(false);
  const [editingQuestion, setEditingQuestion] = useState(null);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [questionToDelete, setQuestionToDelete] = useState(null);
  
  // Action states
  const [actionLoading, setActionLoading] = useState(false);
  const [successMessage, setSuccessMessage] = useState('');

  // Load questions
  const loadQuestions = useCallback(async () => {
    setLoading(true);
    setError(null);
    
    try {
      const params = {
        ...filters,
        page: currentPage,
        size: pageSize,
        sortBy: 'createdAt',
        sortDir: 'desc'
      };
      
      // Remove empty filter values
      Object.keys(params).forEach(key => {
        if (params[key] === '' || params[key] === null || params[key] === undefined) {
          delete params[key];
        }
      });
      
      const response = await questionService.getQuestions(params);
      const data = response.data || response;
      
      // Handle paginated response
      if (data.content) {
        setQuestions(data.content);
        setTotalPages(data.totalPages || 0);
        setTotalElements(data.totalElements || 0);
      } else if (Array.isArray(data)) {
        setQuestions(data);
        setTotalPages(1);
        setTotalElements(data.length);
      } else {
        setQuestions([]);
        setTotalPages(0);
        setTotalElements(0);
      }
    } catch (err) {
      console.error('Error loading questions:', err);
      setError(err.userMessage || 'Không thể tải danh sách câu hỏi');
      setQuestions([]);
    } finally {
      setLoading(false);
    }
  }, [filters, currentPage, pageSize]);

  // Load questions on mount and when filters/page change
  useEffect(() => {
    loadQuestions();
  }, [loadQuestions]);

  // Clear success message after 3 seconds
  useEffect(() => {
    if (successMessage) {
      const timer = setTimeout(() => setSuccessMessage(''), 3000);
      return () => clearTimeout(timer);
    }
  }, [successMessage]);

  // Handlers
  const handleFilterChange = (newFilters) => {
    setFilters(newFilters);
    setCurrentPage(0); // Reset to first page when filters change
  };

  const handleSearch = (searchText) => {
    setFilters(prev => ({ ...prev, search: searchText }));
    setCurrentPage(0);
  };

  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < totalPages) {
      setCurrentPage(newPage);
    }
  };

  const handleView = (question) => {
    setSelectedQuestion(question);
    setShowDetailModal(true);
  };

  const handleEdit = (question) => {
    setEditingQuestion(question);
    setShowFormModal(true);
  };

  const handleCreate = () => {
    setEditingQuestion(null);
    setShowFormModal(true);
  };

  const handleDeleteClick = (question) => {
    setQuestionToDelete(question);
    setShowDeleteConfirm(true);
  };

  const handleDeleteConfirm = async () => {
    if (!questionToDelete) return;
    
    setActionLoading(true);
    try {
      await questionService.deleteQuestion(questionToDelete.id);
      setSuccessMessage('Đã xóa câu hỏi thành công');
      loadQuestions();
    } catch (err) {
      setError(err.userMessage || 'Không thể xóa câu hỏi');
    } finally {
      setActionLoading(false);
      setQuestionToDelete(null);
    }
  };

  const handleDuplicate = async (question) => {
    setActionLoading(true);
    try {
      await questionService.duplicateQuestion(question.id);
      setSuccessMessage('Đã nhân bản câu hỏi thành công');
      loadQuestions();
    } catch (err) {
      setError(err.userMessage || 'Không thể nhân bản câu hỏi');
    } finally {
      setActionLoading(false);
    }
  };

  const handleFormSubmit = async (formData) => {
    setActionLoading(true);
    try {
      if (editingQuestion) {
        await questionService.updateQuestion(editingQuestion.id, formData);
        setSuccessMessage('Đã cập nhật câu hỏi thành công');
      } else {
        await questionService.createQuestion(formData);
        setSuccessMessage('Đã tạo câu hỏi thành công');
      }
      setShowFormModal(false);
      setEditingQuestion(null);
      loadQuestions();
    } catch (err) {
      setError(err.userMessage || 'Không thể lưu câu hỏi');
    } finally {
      setActionLoading(false);
    }
  };

  // Render pagination
  const renderPagination = () => {
    if (totalPages <= 1) return null;

    const pages = [];
    const maxVisiblePages = 5;
    let startPage = Math.max(0, currentPage - Math.floor(maxVisiblePages / 2));
    let endPage = Math.min(totalPages - 1, startPage + maxVisiblePages - 1);
    
    if (endPage - startPage < maxVisiblePages - 1) {
      startPage = Math.max(0, endPage - maxVisiblePages + 1);
    }

    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }

    return (
      <div className="flex items-center justify-between mt-6 pt-6 border-t border-gray-200">
        <div className="text-sm text-gray-500">
          Hiển thị {questions.length} / {totalElements} câu hỏi
        </div>
        
        <div className="flex items-center gap-2">
          <button
            onClick={() => handlePageChange(currentPage - 1)}
            disabled={currentPage === 0}
            className={`
              p-2 rounded-lg transition-colors
              ${currentPage === 0 
                ? 'text-gray-300 cursor-not-allowed' 
                : 'text-gray-600 hover:bg-gray-100'
              }
            `}
          >
            <ChevronLeftIcon className="w-5 h-5" />
          </button>
          
          {startPage > 0 && (
            <>
              <button
                onClick={() => handlePageChange(0)}
                className="px-3 py-1 text-sm rounded-lg text-gray-600 hover:bg-gray-100"
              >
                1
              </button>
              {startPage > 1 && <span className="text-gray-400">...</span>}
            </>
          )}
          
          {pages.map(page => (
            <button
              key={page}
              onClick={() => handlePageChange(page)}
              className={`
                px-3 py-1 text-sm rounded-lg transition-colors
                ${page === currentPage 
                  ? 'bg-primary-600 text-white' 
                  : 'text-gray-600 hover:bg-gray-100'
                }
              `}
            >
              {page + 1}
            </button>
          ))}
          
          {endPage < totalPages - 1 && (
            <>
              {endPage < totalPages - 2 && <span className="text-gray-400">...</span>}
              <button
                onClick={() => handlePageChange(totalPages - 1)}
                className="px-3 py-1 text-sm rounded-lg text-gray-600 hover:bg-gray-100"
              >
                {totalPages}
              </button>
            </>
          )}
          
          <button
            onClick={() => handlePageChange(currentPage + 1)}
            disabled={currentPage >= totalPages - 1}
            className={`
              p-2 rounded-lg transition-colors
              ${currentPage >= totalPages - 1 
                ? 'text-gray-300 cursor-not-allowed' 
                : 'text-gray-600 hover:bg-gray-100'
              }
            `}
          >
            <ChevronRightIcon className="w-5 h-5" />
          </button>
        </div>
      </div>
    );
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Ngân hàng câu hỏi</h2>
          <p className="text-gray-500 mt-1">
            Quản lý và tìm kiếm câu hỏi trong ngân hàng
          </p>
        </div>
        
        {showCreateButton && (
          <button
            onClick={onCreateQuestion || handleCreate}
            className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors font-medium"
          >
            <PlusIcon className="w-5 h-5" />
            Tạo câu hỏi
          </button>
        )}
      </div>

      {/* Success Message */}
      {successMessage && (
        <div className="bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded-lg">
          {successMessage}
        </div>
      )}

      {/* Error Message */}
      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center gap-2">
          <ExclamationCircleIcon className="w-5 h-5" />
          {error}
          <button 
            onClick={() => setError(null)}
            className="ml-auto text-red-500 hover:text-red-700"
          >
            ×
          </button>
        </div>
      )}

      {/* Filters */}
      <QuestionFilters
        filters={filters}
        onFilterChange={handleFilterChange}
        onSearch={handleSearch}
        disabled={loading}
      />

      {/* Question List */}
      {loading ? (
        <div className="grid grid-cols-1 gap-4">
          <SkeletonLoader type="card" count={5} />
        </div>
      ) : questions.length === 0 ? (
        <div className="text-center py-12 bg-gray-50 rounded-lg">
          <ExclamationCircleIcon className="w-12 h-12 mx-auto text-gray-300 mb-3" />
          <h3 className="text-lg font-medium text-gray-900 mb-1">
            Không tìm thấy câu hỏi
          </h3>
          <p className="text-gray-500">
            {filters.search || filters.subjectId || filters.difficulty 
              ? 'Thử thay đổi bộ lọc hoặc từ khóa tìm kiếm'
              : 'Bắt đầu bằng cách tạo câu hỏi mới'
            }
          </p>
          {showCreateButton && !filters.search && !filters.subjectId && (
            <button
              onClick={onCreateQuestion || handleCreate}
              className="mt-4 inline-flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
            >
              <PlusIcon className="w-5 h-5" />
              Tạo câu hỏi đầu tiên
            </button>
          )}
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 gap-4">
            {questions.map((question) => (
              <QuestionCard
                key={question.id}
                question={question}
                onView={handleView}
                onEdit={handleEdit}
                onDelete={handleDeleteClick}
                onDuplicate={handleDuplicate}
                disabled={actionLoading}
              />
            ))}
          </div>
          
          {renderPagination()}
        </>
      )}

      {/* Detail Modal */}
      <QuestionDetailModal
        isOpen={showDetailModal}
        onClose={() => {
          setShowDetailModal(false);
          setSelectedQuestion(null);
        }}
        question={selectedQuestion}
        onEdit={handleEdit}
        onDuplicate={handleDuplicate}
      />

      {/* Form Modal */}
      <QuestionForm
        isOpen={showFormModal}
        onClose={() => {
          setShowFormModal(false);
          setEditingQuestion(null);
        }}
        onSubmit={handleFormSubmit}
        initialData={editingQuestion}
        isLoading={actionLoading}
      />

      {/* Delete Confirmation */}
      <ConfirmDialog
        isOpen={showDeleteConfirm}
        onClose={() => {
          setShowDeleteConfirm(false);
          setQuestionToDelete(null);
        }}
        onConfirm={handleDeleteConfirm}
        title="Xóa câu hỏi"
        message={`Bạn có chắc chắn muốn xóa câu hỏi #${questionToDelete?.id}? Hành động này không thể hoàn tác.`}
        confirmText="Xóa"
        cancelText="Hủy"
        variant="danger"
      />
    </div>
  );
};

export default QuestionList;
