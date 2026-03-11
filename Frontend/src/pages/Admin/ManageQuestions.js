import { useState, useEffect } from 'react';
import { 
  PlusIcon, 
  MagnifyingGlassIcon,
  FunnelIcon,
  PencilIcon,
  TrashIcon,
  EyeIcon
} from '@heroicons/react/24/outline';
import questionService from '../../services/questionService';
import adminService from '../../services/adminService';
import toast from 'react-hot-toast';
import QuestionForm from '../../components/Question/QuestionForm';
import QuestionDetailModal from '../../components/Question/QuestionDetailModal';
import QuestionFilters from '../../components/Question/QuestionFilters';

const ManageQuestions = () => {
  const [questions, setQuestions] = useState([]);
  const [filteredQuestions, setFilteredQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showDetailModal, setShowDetailModal] = useState(false);
  const [selectedQuestion, setSelectedQuestion] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [showFilters, setShowFilters] = useState(false);
  const [filters, setFilters] = useState({
    subjectId: '',
    topicId: '',
    difficulty: '',
    questionType: '',
    cognitiveLevel: ''
  });

  useEffect(() => {
    fetchQuestions();
  }, []);

  useEffect(() => {
    applyFilters();
  }, [questions, searchTerm, filters]);

  const fetchQuestions = async () => {
    try {
      setLoading(true);
      // Admin gets ALL questions from all teachers
      const response = await adminService.getAllQuestions();
      setQuestions(response.data || []);
    } catch (error) {
      console.error('Error fetching questions:', error);
      toast.error('Không thể tải danh sách câu hỏi');
    } finally {
      setLoading(false);
    }
  };

  const applyFilters = () => {
    let filtered = questions;

    // Search filter
    if (searchTerm) {
      filtered = filtered.filter(q =>
        q.contentPreview?.toLowerCase().includes(searchTerm.toLowerCase()) ||
        q.subjectName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
        q.topicName?.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    // Subject filter - need to match by name since we don't have subjectId
    if (filters.subjectId) {
      filtered = filtered.filter(q => q.subjectName === filters.subjectId);
    }

    // Topic filter - need to match by name since we don't have topicId
    if (filters.topicId) {
      filtered = filtered.filter(q => q.topicName === filters.topicId);
    }

    // Difficulty filter
    if (filters.difficulty) {
      filtered = filtered.filter(q => q.difficulty === filters.difficulty);
    }

    // Question type filter
    if (filters.questionType) {
      filtered = filtered.filter(q => q.type === filters.questionType);
    }

    // Cognitive level filter
    if (filters.cognitiveLevel) {
      filtered = filtered.filter(q => q.cognitiveLevel === filters.cognitiveLevel);
    }

    setFilteredQuestions(filtered);
  };

  const handleCreateQuestion = async (questionData) => {
    try {
      await questionService.createQuestion(questionData);
      toast.success('Tạo câu hỏi thành công!');
      setShowCreateModal(false);
      fetchQuestions();
    } catch (error) {
      console.error('Error creating question:', error);
      toast.error('Không thể tạo câu hỏi');
    }
  };

  const handleUpdateQuestion = async (questionData) => {
    try {
      await questionService.updateQuestion(selectedQuestion.id, questionData);
      toast.success('Cập nhật câu hỏi thành công!');
      setShowEditModal(false);
      setSelectedQuestion(null);
      fetchQuestions();
    } catch (error) {
      console.error('Error updating question:', error);
      toast.error('Không thể cập nhật câu hỏi');
    }
  };

  const handleDeleteQuestion = async (questionId) => {
    if (!window.confirm('Bạn có chắc muốn xóa câu hỏi này?')) return;

    try {
      await questionService.deleteQuestion(questionId);
      toast.success('Xóa câu hỏi thành công!');
      fetchQuestions();
    } catch (error) {
      console.error('Error deleting question:', error);
      toast.error('Không thể xóa câu hỏi');
    }
  };

  const handleViewDetail = (question) => {
    setSelectedQuestion(question);
    setShowDetailModal(true);
  };

  const handleEditQuestion = (question) => {
    setSelectedQuestion(question);
    setShowEditModal(true);
  };

  const getDifficultyBadge = (difficulty) => {
    const badges = {
      EASY: 'badge badge-success',
      MEDIUM: 'badge badge-warning',
      HARD: 'badge badge-danger',
    };
    const texts = {
      EASY: 'Dễ',
      MEDIUM: 'Trung bình',
      HARD: 'Khó',
    };
    return { class: badges[difficulty] || 'badge', text: texts[difficulty] || difficulty };
  };

  const getQuestionTypeBadge = (type) => {
    const badges = {
      MULTIPLE_CHOICE: 'badge badge-info',
      SHORT_ANSWER: 'badge badge-primary',
    };
    const texts = {
      MULTIPLE_CHOICE: 'Trắc nghiệm',
      SHORT_ANSWER: 'Tự luận',
    };
    return { class: badges[type] || 'badge', text: texts[type] || type };
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Quản lý câu hỏi</h1>
          <p className="text-gray-600 mt-1">Quản lý tất cả câu hỏi trong hệ thống</p>
        </div>
        <button
          onClick={() => setShowCreateModal(true)}
          className="btn-primary flex items-center space-x-2"
        >
          <PlusIcon className="w-5 h-5" />
          <span>Thêm câu hỏi</span>
        </button>
      </div>

      {/* Search and Filters */}
      <div className="card">
        <div className="flex items-center space-x-4">
          <div className="flex-1 relative">
            <MagnifyingGlassIcon className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
            <input
              type="text"
              placeholder="Tìm kiếm câu hỏi, môn học, chủ đề..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="input-field pl-10"
            />
          </div>
          <button
            onClick={() => setShowFilters(!showFilters)}
            className={`btn-secondary flex items-center space-x-2 ${showFilters ? 'bg-primary-50 text-primary-700' : ''}`}
          >
            <FunnelIcon className="w-5 h-5" />
            <span>Bộ lọc</span>
          </button>
        </div>

        {showFilters && (
          <div className="mt-4 pt-4 border-t border-gray-200">
            <QuestionFilters filters={filters} setFilters={setFilters} />
          </div>
        )}
      </div>

      {/* Statistics */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <div className="card">
          <div className="text-sm text-gray-600">Tổng câu hỏi</div>
          <div className="text-2xl font-bold text-gray-900 mt-1">{questions.length}</div>
        </div>
        <div className="card">
          <div className="text-sm text-gray-600">Trắc nghiệm</div>
          <div className="text-2xl font-bold text-primary-600 mt-1">
            {questions.filter(q => q.type === 'MULTIPLE_CHOICE').length}
          </div>
        </div>
        <div className="card">
          <div className="text-sm text-gray-600">Tự luận</div>
          <div className="text-2xl font-bold text-secondary-600 mt-1">
            {questions.filter(q => q.type === 'SHORT_ANSWER').length}
          </div>
        </div>
        <div className="card">
          <div className="text-sm text-gray-600">Kết quả lọc</div>
          <div className="text-2xl font-bold text-gray-900 mt-1">{filteredQuestions.length}</div>
        </div>
      </div>

      {/* Questions Table */}
      <div className="card overflow-hidden">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Câu hỏi
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Môn học / Chủ đề
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Loại
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Độ khó
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Giáo viên
                </th>
                <th className="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Thao tác
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {filteredQuestions.map((question) => {
                const difficultyBadge = getDifficultyBadge(question.difficulty);
                const typeBadge = getQuestionTypeBadge(question.type);
                
                return (
                  <tr key={question.id} className="hover:bg-gray-50">
                    <td className="px-6 py-4">
                      <div className="text-sm font-medium text-gray-900 line-clamp-2">
                        {question.contentPreview}
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-gray-900">{question.subjectName}</div>
                      <div className="text-sm text-gray-500">{question.topicName}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={typeBadge.class}>{typeBadge.text}</span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className={difficultyBadge.class}>{difficultyBadge.text}</span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="text-sm text-gray-900">{question.createdByName || 'N/A'}</div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                      <button
                        onClick={() => handleViewDetail(question)}
                        className="text-blue-600 hover:text-blue-900 mr-3"
                        title="Xem chi tiết"
                      >
                        <EyeIcon className="w-5 h-5" />
                      </button>
                      <button
                        onClick={() => handleEditQuestion(question)}
                        className="text-primary-600 hover:text-primary-900 mr-3"
                        title="Sửa"
                      >
                        <PencilIcon className="w-5 h-5" />
                      </button>
                      <button
                        onClick={() => handleDeleteQuestion(question.id)}
                        className="text-red-600 hover:text-red-900"
                        title="Xóa"
                      >
                        <TrashIcon className="w-5 h-5" />
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>

        {filteredQuestions.length === 0 && (
          <div className="text-center py-12 text-gray-500">
            Không tìm thấy câu hỏi nào
          </div>
        )}
      </div>

      {/* Create Question Modal */}
      {showCreateModal && (
        <QuestionForm
          isOpen={showCreateModal}
          onClose={() => setShowCreateModal(false)}
          onSubmit={handleCreateQuestion}
          isLoading={loading}
        />
      )}

      {/* Edit Question Modal */}
      {showEditModal && selectedQuestion && (
        <QuestionForm
          isOpen={showEditModal}
          onClose={() => {
            setShowEditModal(false);
            setSelectedQuestion(null);
          }}
          onSubmit={handleUpdateQuestion}
          initialData={selectedQuestion}
          isLoading={loading}
        />
      )}

      {/* Question Detail Modal */}
      {showDetailModal && selectedQuestion && (
        <QuestionDetailModal
          question={selectedQuestion}
          onClose={() => {
            setShowDetailModal(false);
            setSelectedQuestion(null);
          }}
        />
      )}
    </div>
  );
};

export default ManageQuestions;
