import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  ArrowLeftIcon,
  TrashIcon,
  PlusIcon,
  MagnifyingGlassIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';
import questionService from '../../services/questionService';
import subjectService from '../../services/subjectService';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

const TestEdit = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [subjects, setSubjects] = useState([]);
  const [availableQuestions, setAvailableQuestions] = useState([]);
  const [showQuestionPicker, setShowQuestionPicker] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');

  const [formData, setFormData] = useState({
    title: '',
    description: '',
    duration: 45,
    totalPoints: 100,
    subjectId: '',
    questions: [],
  });

  useEffect(() => {
    fetchData();
  }, [id]);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [testRes, subjectsRes] = await Promise.all([
        api.get(`/teacher/tests/${id}`),
        subjectService.getAllSubjects(),
      ]);

      if (testRes.data.success) {
        const test = testRes.data.data;
        setFormData({
          title: test.title || '',
          description: test.description || '',
          duration: test.duration || 45,
          totalPoints: test.totalPoints || 100,
          subjectId: test.subject?.id || '',
          questions: test.questions || [],
        });
      }
      setSubjects(subjectsRes.data || []);
    } catch (error) {
      console.error('Error fetching data:', error);
      toast.error('Không thể tải thông tin bài kiểm tra');
      navigate('/teacher/tests');
    } finally {
      setLoading(false);
    }
  };

  const fetchAvailableQuestions = async () => {
    try {
      const params = { page: 0, size: 100 };
      if (formData.subjectId) params.subjectId = formData.subjectId;
      if (searchQuery) params.search = searchQuery;

      const response = await questionService.getQuestions(params);
      const questions = response.data?.content || response.data || [];
      // Filter out already selected questions
      const selectedIds = formData.questions.map(q => q.id);
      setAvailableQuestions(questions.filter(q => !selectedIds.includes(q.id)));
    } catch (error) {
      console.error('Error fetching questions:', error);
    }
  };

  useEffect(() => {
    if (showQuestionPicker) {
      fetchAvailableQuestions();
    }
  }, [showQuestionPicker, formData.subjectId, searchQuery]);

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleRemoveQuestion = (questionId) => {
    setFormData(prev => ({
      ...prev,
      questions: prev.questions.filter(q => q.id !== questionId),
    }));
  };

  const handleAddQuestion = (question) => {
    setFormData(prev => ({
      ...prev,
      questions: [...prev.questions, question],
    }));
    setShowQuestionPicker(false);
  };

  const handleSave = async () => {
    if (!formData.title.trim()) {
      toast.error('Vui lòng nhập tiêu đề bài kiểm tra');
      return;
    }
    if (formData.questions.length === 0) {
      toast.error('Vui lòng chọn ít nhất một câu hỏi');
      return;
    }

    try {
      setSaving(true);
      const payload = {
        title: formData.title,
        description: formData.description,
        duration: parseInt(formData.duration),
        totalPoints: parseInt(formData.totalPoints),
        subjectId: formData.subjectId ? parseInt(formData.subjectId) : null,
        questionIds: formData.questions.map(q => q.id),
      };

      await api.put(`/teacher/tests/${id}`, payload);
      toast.success('Cập nhật bài kiểm tra thành công');
      navigate(`/teacher/tests/${id}`);
    } catch (error) {
      console.error('Error saving test:', error);
      toast.error('Không thể cập nhật bài kiểm tra');
    } finally {
      setSaving(false);
    }
  };

  const difficultyLabels = {
    EASY: 'Dễ',
    MEDIUM: 'Trung bình',
    HARD: 'Khó',
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={() => navigate(`/teacher/tests/${id}`)}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <ArrowLeftIcon className="w-5 h-5 text-gray-600" />
          </button>
          <h1 className="text-2xl font-bold text-gray-900">Chỉnh sửa bài kiểm tra</h1>
        </div>
        <button
          onClick={handleSave}
          disabled={saving}
          className="px-6 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50"
        >
          {saving ? 'Đang lưu...' : 'Lưu thay đổi'}
        </button>
      </div>

      {/* Form */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left: Test Info */}
        <div className="lg:col-span-1 space-y-4">
          <div className="bg-white rounded-lg border border-gray-200 p-4 space-y-4">
            <h2 className="font-semibold text-gray-900">Thông tin bài kiểm tra</h2>
            
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Tiêu đề *</label>
              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={handleInputChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                placeholder="Nhập tiêu đề bài kiểm tra"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Mô tả</label>
              <textarea
                name="description"
                value={formData.description}
                onChange={handleInputChange}
                rows={3}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                placeholder="Mô tả bài kiểm tra"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Môn học</label>
              <select
                name="subjectId"
                value={formData.subjectId}
                onChange={handleInputChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
              >
                <option value="">-- Chọn môn học --</option>
                {subjects.map(subject => (
                  <option key={subject.id} value={subject.id}>{subject.name}</option>
                ))}
              </select>
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Thời gian (phút)</label>
                <input
                  type="number"
                  name="duration"
                  value={formData.duration}
                  onChange={handleInputChange}
                  min={1}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Tổng điểm</label>
                <input
                  type="number"
                  name="totalPoints"
                  value={formData.totalPoints}
                  onChange={handleInputChange}
                  min={1}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
            </div>
          </div>
        </div>

        {/* Right: Questions */}
        <div className="lg:col-span-2">
          <div className="bg-white rounded-lg border border-gray-200">
            <div className="p-4 border-b border-gray-200 flex items-center justify-between">
              <h2 className="font-semibold text-gray-900">
                Câu hỏi ({formData.questions.length})
              </h2>
              <button
                onClick={() => setShowQuestionPicker(true)}
                className="px-3 py-1.5 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 transition-colors flex items-center gap-1"
              >
                <PlusIcon className="w-4 h-4" />
                Thêm câu hỏi
              </button>
            </div>
            
            <div className="divide-y divide-gray-200 max-h-[500px] overflow-y-auto">
              {formData.questions.length > 0 ? (
                formData.questions.map((question, index) => (
                  <div key={question.id} className="p-4 flex items-start gap-3">
                    <span className="flex-shrink-0 w-7 h-7 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center font-semibold text-sm">
                      {index + 1}
                    </span>
                    <div className="flex-1 min-w-0">
                      <p className="text-gray-900 text-sm" dangerouslySetInnerHTML={{ __html: decodeHtmlEntities(question.content || question.contentPreview || '') }} />
                      <div className="flex items-center gap-2 mt-1">
                        <span className="text-xs bg-gray-100 text-gray-600 px-2 py-0.5 rounded">
                          {question.type === 'MULTIPLE_CHOICE' ? 'Trắc nghiệm' : 'Tự luận'}
                        </span>
                        <span className="text-xs bg-blue-100 text-blue-700 px-2 py-0.5 rounded">
                          {difficultyLabels[question.difficulty] || question.difficulty}
                        </span>
                      </div>
                    </div>
                    <button
                      onClick={() => handleRemoveQuestion(question.id)}
                      className="p-1.5 text-red-500 hover:bg-red-50 rounded transition-colors"
                      title="Xóa câu hỏi"
                    >
                      <TrashIcon className="w-4 h-4" />
                    </button>
                  </div>
                ))
              ) : (
                <div className="p-8 text-center text-gray-500">
                  Chưa có câu hỏi nào. Nhấn "Thêm câu hỏi" để bắt đầu.
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Question Picker Modal */}
      {showQuestionPicker && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg w-full max-w-2xl max-h-[80vh] overflow-hidden">
            <div className="p-4 border-b border-gray-200">
              <div className="flex items-center justify-between mb-3">
                <h3 className="font-semibold text-gray-900">Chọn câu hỏi</h3>
                <button
                  onClick={() => setShowQuestionPicker(false)}
                  className="text-gray-500 hover:text-gray-700"
                >
                  ✕
                </button>
              </div>
              <div className="relative">
                <MagnifyingGlassIcon className="w-5 h-5 absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Tìm kiếm câu hỏi..."
                  className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
            </div>
            <div className="max-h-[400px] overflow-y-auto divide-y divide-gray-200">
              {availableQuestions.length > 0 ? (
                availableQuestions.map(question => (
                  <div
                    key={question.id}
                    className="p-4 hover:bg-gray-50 cursor-pointer"
                    onClick={() => handleAddQuestion(question)}
                  >
                    <p className="text-sm text-gray-900" dangerouslySetInnerHTML={{ __html: decodeHtmlEntities(question.contentPreview || question.content || '') }} />
                    <div className="flex items-center gap-2 mt-1">
                      <span className="text-xs bg-gray-100 text-gray-600 px-2 py-0.5 rounded">
                        {question.type === 'MULTIPLE_CHOICE' ? 'Trắc nghiệm' : 'Tự luận'}
                      </span>
                      <span className="text-xs bg-blue-100 text-blue-700 px-2 py-0.5 rounded">
                        {difficultyLabels[question.difficulty] || question.difficulty}
                      </span>
                    </div>
                  </div>
                ))
              ) : (
                <div className="p-8 text-center text-gray-500">
                  Không tìm thấy câu hỏi phù hợp
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TestEdit;
