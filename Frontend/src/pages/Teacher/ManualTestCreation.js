import { useState, useEffect, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  PencilSquareIcon,
  ArrowLeftIcon,
  MagnifyingGlassIcon,
  CheckCircleIcon,
  FunnelIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';
import teacherService from '../../services/teacherService';
import questionService from '../../services/questionService';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

/**
 * ManualTestCreation - Trang tạo đề thủ công
 * Cho phép giáo viên chọn môn học, số câu hỏi, chủ đề và tích chọn câu hỏi
 */
const ManualTestCreation = () => {
  const navigate = useNavigate();

  // Form state
  const [testInfo, setTestInfo] = useState({
    title: '',
    description: '',
    subjectId: '',
    topicIds: [],
    totalQuestions: 10,
    duration: 30,
  });

  // Data state
  const [subjects, setSubjects] = useState([]);
  const [topics, setTopics] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [selectedQuestionIds, setSelectedQuestionIds] = useState(new Set());

  // Filter state
  const [searchQuery, setSearchQuery] = useState('');
  const [difficultyFilter, setDifficultyFilter] = useState('');
  const [cognitiveLevelFilter, setCognitiveLevelFilter] = useState('');
  const [topicFilter, setTopicFilter] = useState('');
  const [gradeFilter, setGradeFilter] = useState('');

  // UI state
  const [questionsLoading, setQuestionsLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  // Load subjects on mount
  useEffect(() => {
    loadSubjects();
  }, []);

  // Load topics when subject changes
  useEffect(() => {
    if (testInfo.subjectId) {
      loadTopics(testInfo.subjectId);
      loadQuestions(testInfo.subjectId);
    } else {
      setTopics([]);
      setQuestions([]);
    }
    setSelectedQuestionIds(new Set());
    setTopicFilter('');
  }, [testInfo.subjectId]);


  const loadSubjects = async () => {
    try {
      const response = await api.get('/public/subjects');
      if (response.data.success) {
        setSubjects(response.data.data || []);
      }
    } catch (error) {
      console.error('Error loading subjects:', error);
      toast.error('Không thể tải danh sách môn học');
    }
  };

  const loadTopics = async (subjectId) => {
    try {
      const response = await api.get(`/public/subjects/${subjectId}/topics`);
      if (response.data.success) {
        setTopics(response.data.data || []);
      }
    } catch (error) {
      console.error('Error loading topics:', error);
    }
  };

  const loadQuestions = async (subjectId) => {
    setQuestionsLoading(true);
    try {
      // Load all questions for the subject (use large page size)
      const response = await questionService.getQuestions({ subjectId, size: 500 });
      // API returns paginated response with content array
      const questionsData = response.data?.content || response.data || [];
      setQuestions(Array.isArray(questionsData) ? questionsData : []);
    } catch (error) {
      console.error('Error loading questions:', error);
      toast.error('Không thể tải danh sách câu hỏi');
      setQuestions([]);
    } finally {
      setQuestionsLoading(false);
    }
  };

  // Filter questions based on search and filters
  const filteredQuestions = useMemo(() => {
    return questions.filter((q) => {
      // Search filter
      if (searchQuery) {
        const query = searchQuery.toLowerCase();
        const content = decodeHtmlEntities(q.contentPreview || q.content || '').toLowerCase();
        if (!content.includes(query)) return false;
      }

      // Difficulty filter
      if (difficultyFilter && q.difficulty !== difficultyFilter) return false;

      // Cognitive level filter
      if (cognitiveLevelFilter && q.cognitiveLevel !== cognitiveLevelFilter) return false;

      // Topic filter
      if (topicFilter && q.topicId !== parseInt(topicFilter)) return false;

      // Grade filter
      if (gradeFilter && q.grade !== gradeFilter) return false;

      return true;
    });
  }, [questions, searchQuery, difficultyFilter, cognitiveLevelFilter, topicFilter, gradeFilter]);

  // Toggle question selection
  const toggleQuestionSelection = (questionId) => {
    setSelectedQuestionIds((prev) => {
      const newSet = new Set(prev);
      if (newSet.has(questionId)) {
        newSet.delete(questionId);
      } else {
        if (newSet.size >= testInfo.totalQuestions) {
          toast.error(`Đã chọn đủ ${testInfo.totalQuestions} câu hỏi`);
          return prev;
        }
        newSet.add(questionId);
      }
      return newSet;
    });
  };

  // Select all visible questions
  const selectAllVisible = () => {
    const remaining = testInfo.totalQuestions - selectedQuestionIds.size;
    if (remaining <= 0) {
      toast.error(`Đã chọn đủ ${testInfo.totalQuestions} câu hỏi`);
      return;
    }

    const newSet = new Set(selectedQuestionIds);
    for (const q of filteredQuestions) {
      if (newSet.size >= testInfo.totalQuestions) break;
      newSet.add(q.id);
    }
    setSelectedQuestionIds(newSet);
  };

  // Clear all selections
  const clearSelection = () => {
    setSelectedQuestionIds(new Set());
  };


  // Handle form submission
  const handleSubmit = async () => {
    // Validation
    if (!testInfo.title.trim()) {
      toast.error('Vui lòng nhập tiêu đề bài kiểm tra');
      return;
    }
    if (!testInfo.subjectId) {
      toast.error('Vui lòng chọn môn học');
      return;
    }
    if (selectedQuestionIds.size === 0) {
      toast.error('Vui lòng chọn ít nhất 1 câu hỏi');
      return;
    }
    if (selectedQuestionIds.size !== testInfo.totalQuestions) {
      toast.error(`Vui lòng chọn đủ ${testInfo.totalQuestions} câu hỏi (đã chọn ${selectedQuestionIds.size})`);
      return;
    }

    setSaving(true);
    const loadingToast = toast.loading('Đang lưu bài kiểm tra...');

    try {
      const testData = {
        title: testInfo.title,
        description: testInfo.description,
        subjectId: parseInt(testInfo.subjectId),
        duration: testInfo.duration,
        totalPoints: selectedQuestionIds.size * 10,
        questionIds: Array.from(selectedQuestionIds),
        isAIGenerated: false,
        status: 'DRAFT',
      };

      await teacherService.createTest(testData);
      toast.success('Tạo bài kiểm tra thành công!', { id: loadingToast });
      navigate('/teacher/tests');
    } catch (error) {
      console.error('Error creating test:', error);
      toast.error(error.userMessage || 'Không thể tạo bài kiểm tra', { id: loadingToast });
    } finally {
      setSaving(false);
    }
  };

  const difficultyLabels = {
    EASY: 'Dễ',
    MEDIUM: 'Trung bình',
    HARD: 'Khó',
  };

  const cognitiveLevelLabels = {
    REMEMBER: 'Nhận biết',
    UNDERSTAND: 'Thông hiểu',
    APPLY: 'Vận dụng',
    ANALYZE: 'Vận dụng cao',
  };

  const difficultyColors = {
    EASY: 'bg-green-100 text-green-700',
    MEDIUM: 'bg-yellow-100 text-yellow-700',
    HARD: 'bg-red-100 text-red-700',
  };

  const cognitiveLevelColors = {
    REMEMBER: 'bg-blue-100 text-blue-700',
    UNDERSTAND: 'bg-green-100 text-green-700',
    APPLY: 'bg-yellow-100 text-yellow-700',
    ANALYZE: 'bg-purple-100 text-purple-700',
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={() => navigate('/teacher/tests')}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <ArrowLeftIcon className="w-5 h-5 text-gray-600" />
          </button>
          <div>
            <div className="flex items-center gap-3">
              <div className="p-2 bg-blue-100 rounded-lg">
                <PencilSquareIcon className="w-6 h-6 text-blue-600" />
              </div>
              <h1 className="text-3xl font-bold text-gray-900">Tạo đề thủ công</h1>
            </div>
            <p className="text-gray-600 mt-1">
              Chọn câu hỏi từ ngân hàng để tạo bài kiểm tra
            </p>
          </div>
        </div>
      </div>


      {/* Main Content */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left Column - Test Info & Filters */}
        <div className="space-y-6">
          {/* Test Info Card */}
          <div className="bg-white rounded-lg border border-gray-200 p-6">
            <h2 className="text-lg font-semibold text-gray-900 mb-4">Thông tin bài kiểm tra</h2>

            <div className="space-y-4">
              {/* Title */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Tiêu đề <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  value={testInfo.title}
                  onChange={(e) => setTestInfo({ ...testInfo, title: e.target.value })}
                  placeholder="Nhập tiêu đề bài kiểm tra"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
              </div>

              {/* Description */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Mô tả</label>
                <textarea
                  value={testInfo.description}
                  onChange={(e) => setTestInfo({ ...testInfo, description: e.target.value })}
                  placeholder="Mô tả bài kiểm tra (tùy chọn)"
                  rows={2}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
              </div>

              {/* Subject */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Môn học <span className="text-red-500">*</span>
                </label>
                <select
                  value={testInfo.subjectId}
                  onChange={(e) => setTestInfo({ ...testInfo, subjectId: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                >
                  <option value="">-- Chọn môn học --</option>
                  {subjects.map((subject) => (
                    <option key={subject.id} value={subject.id}>
                      {subject.name}
                    </option>
                  ))}
                </select>
              </div>

              {/* Total Questions */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Số câu hỏi <span className="text-red-500">*</span>
                </label>
                <input
                  type="number"
                  min={1}
                  max={100}
                  value={testInfo.totalQuestions}
                  onChange={(e) =>
                    setTestInfo({ ...testInfo, totalQuestions: parseInt(e.target.value) || 1 })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
              </div>

              {/* Duration */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Thời gian (phút)
                </label>
                <input
                  type="number"
                  min={5}
                  max={180}
                  value={testInfo.duration}
                  onChange={(e) =>
                    setTestInfo({ ...testInfo, duration: parseInt(e.target.value) || 30 })
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
              </div>
            </div>
          </div>


          {/* Filters Card */}
          <div className="bg-white rounded-lg border border-gray-200 p-6">
            <div className="flex items-center gap-2 mb-4">
              <FunnelIcon className="w-5 h-5 text-gray-500" />
              <h2 className="text-lg font-semibold text-gray-900">Bộ lọc câu hỏi</h2>
            </div>

            <div className="space-y-4">
              {/* Search */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Tìm kiếm</label>
                <div className="relative">
                  <MagnifyingGlassIcon className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
                  <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    placeholder="Tìm theo nội dung..."
                    className="w-full pl-9 pr-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                  />
                </div>
              </div>

              {/* Topic Filter */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Chủ đề</label>
                <select
                  value={topicFilter}
                  onChange={(e) => setTopicFilter(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                  disabled={!testInfo.subjectId}
                >
                  <option value="">Tất cả chủ đề</option>
                  {topics.map((topic) => (
                    <option key={topic.id} value={topic.id}>
                      {topic.name}
                    </option>
                  ))}
                </select>
              </div>

              {/* Difficulty Filter */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Độ khó</label>
                <select
                  value={difficultyFilter}
                  onChange={(e) => setDifficultyFilter(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                >
                  <option value="">Tất cả</option>
                  <option value="EASY">Dễ</option>
                  <option value="MEDIUM">Trung bình</option>
                  <option value="HARD">Khó</option>
                </select>
              </div>

              {/* Cognitive Level Filter */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Mức độ tư duy</label>
                <select
                  value={cognitiveLevelFilter}
                  onChange={(e) => setCognitiveLevelFilter(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                >
                  <option value="">Tất cả</option>
                  <option value="REMEMBER">Nhận biết</option>
                  <option value="UNDERSTAND">Thông hiểu</option>
                  <option value="APPLY">Vận dụng</option>
                  <option value="ANALYZE">Vận dụng cao</option>
                </select>
              </div>

              {/* Grade Filter */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Khối</label>
                <select
                  value={gradeFilter}
                  onChange={(e) => setGradeFilter(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                >
                  <option value="">Tất cả khối</option>
                  <option value="1">Lớp 1</option>
                  <option value="2">Lớp 2</option>
                  <option value="3">Lớp 3</option>
                  <option value="4">Lớp 4</option>
                  <option value="5">Lớp 5</option>
                  <option value="6">Lớp 6</option>
                  <option value="7">Lớp 7</option>
                  <option value="8">Lớp 8</option>
                  <option value="9">Lớp 9</option>
                  <option value="10">Lớp 10</option>
                  <option value="11">Lớp 11</option>
                  <option value="12">Lớp 12</option>
                </select>
              </div>
            </div>
          </div>

          {/* Selection Summary */}
          <div className="bg-white rounded-lg border border-gray-200 p-6">
            <h2 className="text-lg font-semibold text-gray-900 mb-4">Tổng kết</h2>
            <div className="space-y-3">
              <div className="flex justify-between items-center">
                <span className="text-gray-600">Đã chọn:</span>
                <span className={`font-semibold ${
                  selectedQuestionIds.size === testInfo.totalQuestions
                    ? 'text-green-600'
                    : 'text-orange-600'
                }`}>
                  {selectedQuestionIds.size} / {testInfo.totalQuestions} câu
                </span>
              </div>
              <div className="flex justify-between items-center">
                <span className="text-gray-600">Tổng điểm:</span>
                <span className="font-semibold text-gray-900">
                  {selectedQuestionIds.size * 10} điểm
                </span>
              </div>
              <div className="flex justify-between items-center">
                <span className="text-gray-600">Thời gian:</span>
                <span className="font-semibold text-gray-900">{testInfo.duration} phút</span>
              </div>
            </div>

            <div className="mt-4 pt-4 border-t border-gray-200 space-y-2">
              <button
                onClick={handleSubmit}
                disabled={saving || selectedQuestionIds.size !== testInfo.totalQuestions}
                className="w-full px-4 py-2.5 bg-primary-600 text-white font-medium rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {saving ? 'Đang lưu...' : 'Tạo bài kiểm tra'}
              </button>
              <button
                onClick={clearSelection}
                disabled={selectedQuestionIds.size === 0}
                className="w-full px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200 transition-colors disabled:opacity-50"
              >
                Bỏ chọn tất cả
              </button>
            </div>
          </div>
        </div>


        {/* Right Column - Questions List */}
        <div className="lg:col-span-2">
          <div className="bg-white rounded-lg border border-gray-200">
            {/* Header */}
            <div className="p-4 border-b border-gray-200 flex items-center justify-between">
              <div>
                <h2 className="text-lg font-semibold text-gray-900">Danh sách câu hỏi</h2>
                <p className="text-sm text-gray-500">
                  {testInfo.subjectId
                    ? `${filteredQuestions.length} câu hỏi phù hợp`
                    : 'Chọn môn học để xem câu hỏi'}
                </p>
              </div>
              {testInfo.subjectId && filteredQuestions.length > 0 && (
                <button
                  onClick={selectAllVisible}
                  className="px-3 py-1.5 text-sm text-primary-600 hover:bg-primary-50 rounded-lg transition-colors"
                >
                  Chọn tất cả hiển thị
                </button>
              )}
            </div>

            {/* Questions */}
            <div className="divide-y divide-gray-200 max-h-[calc(100vh-300px)] overflow-y-auto">
              {questionsLoading ? (
                <div className="p-8 text-center">
                  <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600 mx-auto"></div>
                  <p className="text-gray-500 mt-2">Đang tải câu hỏi...</p>
                </div>
              ) : !testInfo.subjectId ? (
                <div className="p-8 text-center">
                  <p className="text-gray-500">Vui lòng chọn môn học để xem danh sách câu hỏi</p>
                </div>
              ) : filteredQuestions.length === 0 ? (
                <div className="p-8 text-center">
                  <p className="text-gray-500">Không tìm thấy câu hỏi phù hợp</p>
                </div>
              ) : (
                filteredQuestions.map((question) => {
                  const isSelected = selectedQuestionIds.has(question.id);
                  return (
                    <div
                      key={question.id}
                      onClick={() => toggleQuestionSelection(question.id)}
                      className={`p-4 cursor-pointer transition-colors ${
                        isSelected
                          ? 'bg-primary-50 border-l-4 border-l-primary-500'
                          : 'hover:bg-gray-50'
                      }`}
                    >
                      <div className="flex items-start gap-3">
                        {/* Checkbox */}
                        <div
                          className={`flex-shrink-0 w-6 h-6 rounded-full border-2 flex items-center justify-center ${
                            isSelected
                              ? 'bg-primary-600 border-primary-600'
                              : 'border-gray-300'
                          }`}
                        >
                          {isSelected && <CheckCircleIcon className="w-4 h-4 text-white" />}
                        </div>

                        {/* Content */}
                        <div className="flex-1 min-w-0">
                          <p className="text-sm text-gray-900 line-clamp-2">
                            {decodeHtmlEntities(question.contentPreview || question.content || '')}
                          </p>

                          <div className="flex items-center gap-2 mt-2 flex-wrap">
                            {question.topicName && (
                              <span className="text-xs text-gray-500 bg-gray-100 px-2 py-0.5 rounded">
                                {question.topicName}
                              </span>
                            )}
                            {question.grade && (
                              <span className="text-xs text-indigo-600 bg-indigo-50 px-2 py-0.5 rounded">
                                Lớp {question.grade}
                              </span>
                            )}
                            <span
                              className={`px-2 py-0.5 rounded text-xs font-medium ${
                                difficultyColors[question.difficulty] || 'bg-gray-100 text-gray-700'
                              }`}
                            >
                              {difficultyLabels[question.difficulty] || question.difficulty}
                            </span>
                            <span
                              className={`px-2 py-0.5 rounded text-xs font-medium ${
                                cognitiveLevelColors[question.cognitiveLevel] ||
                                'bg-gray-100 text-gray-700'
                              }`}
                            >
                              {cognitiveLevelLabels[question.cognitiveLevel] ||
                                question.cognitiveLevel}
                            </span>
                            <span className="text-xs text-gray-400">
                              {(question.type || question.questionType) === 'MULTIPLE_CHOICE'
                                ? 'Trắc nghiệm'
                                : 'Tự luận'}
                            </span>
                          </div>
                        </div>
                      </div>
                    </div>
                  );
                })
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ManualTestCreation;
