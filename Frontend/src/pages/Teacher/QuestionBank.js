import { useState, useEffect, useCallback } from 'react';
import { 
  PlusIcon, 
  ChevronLeftIcon, 
  ChevronRightIcon
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import { useAuth } from '../../context/AuthContext';
import QuestionFilters from '../../components/Question/QuestionFilters';
import QuestionCard from '../../components/Question/QuestionCard';
import QuestionDetailModal from '../../components/Question/QuestionDetailModal';
import QuestionForm from '../../components/Question/QuestionForm';
import { 
  ConfirmDialog, 
  SkeletonLoader, 
  Breadcrumb, 
  EmptyState, 
  ErrorAlert 
} from '../../components/Common';
import questionService from '../../services/questionService';

/**
 * QuestionBank - Trang quản lý ngân hàng câu hỏi
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5
 * Validates:
 *   - Property 15: Cập nhật câu hỏi
 *   - Property 16: Ngăn chặn sửa câu hỏi đã dùng trong test
 *   - Property 17: Xóa câu hỏi chưa dùng
 *   - Property 18: Ngăn chặn xóa câu hỏi đã dùng trong test
 *   - Property 19: Nhân bản câu hỏi
 *   - Property 20: Cấu trúc danh sách câu hỏi
 *   - Property 21: Lọc theo môn học
 *   - Property 22: Lọc theo độ khó
 *   - Property 23: Tìm kiếm theo nội dung
 *   - Property 24: Hiển thị chi tiết câu hỏi đầy đủ
 */
const QuestionBank = () => {
  const { user } = useAuth();
  const pageSize = 10;

  // State
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  // Pagination state
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  
  // Filter state - default to showing all questions (creatorId empty)
  const [filters, setFilters] = useState({
    search: '',
    subjectId: '',
    topicId: '',
    difficulty: '',
    cognitiveLevel: '',
    type: '',
    creatorId: '' // Empty = show all questions
  });

  // Modal states
  const [selectedQuestion, setSelectedQuestion] = useState(null);
  const [showDetailModal, setShowDetailModal] = useState(false);
  const [showFormModal, setShowFormModal] = useState(false);
  const [editingQuestion, setEditingQuestion] = useState(null);
  
  // Delete confirmation state
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [questionToDelete, setQuestionToDelete] = useState(null);
  
  // Duplicate confirmation state
  const [showDuplicateConfirm, setShowDuplicateConfirm] = useState(false);
  const [questionToDuplicate, setQuestionToDuplicate] = useState(null);
  
  // Action states
  const [actionLoading, setActionLoading] = useState(false);

  // Breadcrumb items
  const breadcrumbItems = [
    { label: 'Trang chủ', href: '/teacher' },
    { label: 'Ngân hàng câu hỏi' }
  ];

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
      toast.error(err.userMessage || 'Không thể tải danh sách câu hỏi');
    } finally {
      setLoading(false);
    }
  }, [filters, currentPage, pageSize]);

  // Load questions on mount and when filters/page change
  useEffect(() => {
    loadQuestions();
  }, [loadQuestions]);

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

  // View question detail
  const handleView = async (question) => {
    try {
      // Load full question details
      const fullQuestion = await questionService.getQuestionById(question.id);
      setSelectedQuestion(fullQuestion.data || fullQuestion);
      setShowDetailModal(true);
    } catch (err) {
      toast.error(err.userMessage || 'Không thể tải chi tiết câu hỏi');
    }
  };

  // Edit question - Requirements 4.1, 4.2
  const handleEdit = async (question) => {
    // Check if question is used in test (Property 16)
    if (question.isUsedInTest) {
      toast.error('Câu hỏi đã được sử dụng trong bài kiểm tra. Không thể chỉnh sửa.');
      return;
    }
    
    try {
      // Load full question details for editing
      const fullQuestion = await questionService.getQuestionById(question.id);
      setEditingQuestion(fullQuestion.data || fullQuestion);
      setShowFormModal(true);
    } catch (err) {
      toast.error(err.userMessage || 'Không thể tải thông tin câu hỏi');
    }
  };

  // Create new question
  const handleCreate = () => {
    setEditingQuestion(null);
    setShowFormModal(true);
  };

  // Delete question click - Requirements 4.3, 4.4
  const handleDeleteClick = (question) => {
    // Check if question is used in test (Property 18)
    if (question.isUsedInTest) {
      toast.error('Câu hỏi đã được sử dụng trong bài kiểm tra. Không thể xóa.');
      return;
    }
    
    setQuestionToDelete(question);
    setShowDeleteConfirm(true);
  };

  // Confirm delete - Property 17
  const handleDeleteConfirm = async () => {
    if (!questionToDelete) return;
    
    setActionLoading(true);
    try {
      await questionService.deleteQuestion(questionToDelete.id);
      toast.success('Đã xóa câu hỏi thành công');
      loadQuestions();
    } catch (err) {
      // Handle case where question is used in test (Property 18)
      if (err.response?.status === 409) {
        toast.error('Câu hỏi đã được sử dụng trong bài kiểm tra. Không thể xóa.');
      } else {
        toast.error(err.userMessage || 'Không thể xóa câu hỏi');
      }
    } finally {
      setActionLoading(false);
      setQuestionToDelete(null);
      setShowDeleteConfirm(false);
    }
  };

  // Duplicate question click - Requirements 4.5
  const handleDuplicateClick = (question) => {
    setQuestionToDuplicate(question);
    setShowDuplicateConfirm(true);
  };

  // Confirm duplicate - Property 19
  const handleDuplicateConfirm = async () => {
    if (!questionToDuplicate) return;
    
    setActionLoading(true);
    try {
      await questionService.duplicateQuestion(questionToDuplicate.id);
      toast.success('Đã nhân bản câu hỏi thành công');
      loadQuestions();
    } catch (err) {
      toast.error(err.userMessage || 'Không thể nhân bản câu hỏi');
    } finally {
      setActionLoading(false);
      setQuestionToDuplicate(null);
      setShowDuplicateConfirm(false);
    }
  };

  // Form submit handler
  const handleFormSubmit = async (formData) => {
    setActionLoading(true);
    try {
      if (editingQuestion) {
        // Update question - Property 15
        await questionService.updateQuestion(editingQuestion.id, formData);
        toast.success('Đã cập nhật câu hỏi thành công');
      } else {
        // Create new question
        await questionService.createQuestion(formData);
        toast.success('Đã tạo câu hỏi thành công');
      }
      setShowFormModal(false);
      setEditingQuestion(null);
      loadQuestions();
    } catch (err) {
      // Handle case where question is used in test (Property 16)
      if (err.response?.status === 409) {
        toast.error('Câu hỏi đã được sử dụng trong bài kiểm tra. Không thể chỉnh sửa.');
      } else {
        toast.error(err.userMessage || 'Không thể lưu câu hỏi');
      }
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
      {/* Breadcrumb */}
      <Breadcrumb items={breadcrumbItems} />

      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Ngân hàng câu hỏi</h1>
          <p className="text-gray-500 mt-1">
            Quản lý và tìm kiếm câu hỏi trong ngân hàng
          </p>
        </div>
        
        <button
          onClick={handleCreate}
          className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors font-medium"
        >
          <PlusIcon className="w-5 h-5" />
          Tạo câu hỏi
        </button>
      </div>

      {/* Error Message */}
      {error && (
        <ErrorAlert
          type="error"
          title="Lỗi tải dữ liệu"
          message={error}
          onClose={() => setError(null)}
          onRetry={loadQuestions}
          dismissible={true}
        />
      )}

      {/* Filters */}
      <QuestionFilters
        filters={filters}
        onFilterChange={handleFilterChange}
        onSearch={handleSearch}
        disabled={loading}
        currentUserId={user?.id}
      />

      {/* Question List */}
      {loading ? (
        <div className="grid grid-cols-1 gap-4">
          <SkeletonLoader type="question-card" count={5} />
        </div>
      ) : questions.length === 0 ? (
        <EmptyState
          iconType="document"
          title="Không tìm thấy câu hỏi"
          description={
            filters.search || filters.subjectId || filters.difficulty 
              ? 'Thử thay đổi bộ lọc hoặc từ khóa tìm kiếm để xem kết quả khác'
              : 'Bắt đầu xây dựng ngân hàng câu hỏi của bạn bằng cách tạo câu hỏi đầu tiên'
          }
          action={!filters.search && !filters.subjectId ? handleCreate : null}
          actionText="Tạo câu hỏi đầu tiên"
          className="bg-gray-50 rounded-lg"
        />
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
                onDuplicate={handleDuplicateClick}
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
        onDuplicate={handleDuplicateClick}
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

      {/* Delete Confirmation Dialog */}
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

      {/* Duplicate Confirmation Dialog */}
      <ConfirmDialog
        isOpen={showDuplicateConfirm}
        onClose={() => {
          setShowDuplicateConfirm(false);
          setQuestionToDuplicate(null);
        }}
        onConfirm={handleDuplicateConfirm}
        title="Nhân bản câu hỏi"
        message={`Bạn có muốn tạo bản sao của câu hỏi #${questionToDuplicate?.id}?`}
        confirmText="Nhân bản"
        cancelText="Hủy"
        variant="info"
      />
    </div>
  );
};

export default QuestionBank;
