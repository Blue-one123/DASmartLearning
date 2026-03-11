import { useState, useEffect } from 'react';
import { MagnifyingGlassIcon, FunnelIcon, XMarkIcon } from '@heroicons/react/24/outline';
import subjectService from '../../services/subjectService';

/**
 * QuestionFilters - Bộ lọc câu hỏi (môn học, độ khó, chủ đề)
 * Requirements: 5.2, 5.3, 5.4
 * Validates:
 *   - Property 21: Lọc theo môn học
 *   - Property 22: Lọc theo độ khó
 *   - Property 23: Tìm kiếm theo nội dung
 */
const QuestionFilters = ({ 
  filters, 
  onFilterChange, 
  onSearch,
  disabled = false,
  currentUserId = null
}) => {
  const [subjects, setSubjects] = useState([]);
  const [topics, setTopics] = useState([]);
  const [loadingSubjects, setLoadingSubjects] = useState(false);
  const [loadingTopics, setLoadingTopics] = useState(false);
  const [searchText, setSearchText] = useState(filters.search || '');
  const [showFilters, setShowFilters] = useState(false);

  // Difficulty options
  const difficultyOptions = [
    { value: '', label: 'Tất cả độ khó' },
    { value: 'EASY', label: 'Dễ' },
    { value: 'MEDIUM', label: 'Trung bình' },
    { value: 'HARD', label: 'Khó' }
  ];

  // Cognitive level options
  const cognitiveLevelOptions = [
    { value: '', label: 'Tất cả mức độ' },
    { value: 'REMEMBER', label: 'Nhận biết' },
    { value: 'UNDERSTAND', label: 'Thông hiểu' },
    { value: 'APPLY', label: 'Vận dụng' },
    { value: 'ANALYZE', label: 'Vận dụng cao' }
  ];

  // Question type options
  const typeOptions = [
    { value: '', label: 'Tất cả loại' },
    { value: 'MULTIPLE_CHOICE', label: 'Trắc nghiệm' },
    { value: 'SHORT_ANSWER', label: 'Tự luận ngắn' }
  ];

  // Load subjects on mount
  useEffect(() => {
    loadSubjects();
  }, []);

  // Load topics when subject changes
  useEffect(() => {
    if (filters.subjectId) {
      loadTopics(filters.subjectId);
    } else {
      setTopics([]);
    }
  }, [filters.subjectId]);

  const loadSubjects = async () => {
    setLoadingSubjects(true);
    try {
      const response = await subjectService.getAllSubjects();
      setSubjects(response.data || response || []);
    } catch (error) {
      console.error('Error loading subjects:', error);
    } finally {
      setLoadingSubjects(false);
    }
  };

  const loadTopics = async (subjectId) => {
    setLoadingTopics(true);
    try {
      const response = await subjectService.getSubjectTopics(subjectId);
      setTopics(response.data || response || []);
    } catch (error) {
      console.error('Error loading topics:', error);
      setTopics([]);
    } finally {
      setLoadingTopics(false);
    }
  };

  const handleFilterChange = (field, value) => {
    const newFilters = { ...filters, [field]: value };
    
    // Reset topic when subject changes
    if (field === 'subjectId') {
      newFilters.topicId = '';
    }
    
    onFilterChange(newFilters);
  };

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    onSearch(searchText);
  };

  const handleClearFilters = () => {
    setSearchText('');
    onFilterChange({
      search: '',
      subjectId: '',
      topicId: '',
      difficulty: '',
      cognitiveLevel: '',
      type: '',
      creatorId: ''
    });
    onSearch('');
  };

  const handleMyQuestionsToggle = () => {
    if (filters.creatorId) {
      // Currently showing only my questions, switch to all
      handleFilterChange('creatorId', '');
    } else {
      // Currently showing all, switch to only my questions
      handleFilterChange('creatorId', currentUserId);
    }
  };

  const hasActiveFilters = filters.subjectId || filters.topicId || 
    filters.difficulty || filters.cognitiveLevel || filters.type || filters.search || filters.creatorId;

  return (
    <div className="space-y-4">
      {/* Search Bar */}
      <div className="flex items-center gap-3">
        <form onSubmit={handleSearchSubmit} className="flex-1">
          <div className="relative">
            <MagnifyingGlassIcon className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
            <input
              type="text"
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              placeholder="Tìm kiếm theo nội dung câu hỏi..."
              disabled={disabled}
              className="w-full pl-10 pr-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none transition-all"
            />
          </div>
        </form>
        
        <button
          type="button"
          onClick={() => setShowFilters(!showFilters)}
          className={`
            flex items-center gap-2 px-4 py-2.5 border rounded-lg font-medium transition-colors
            ${showFilters 
              ? 'bg-primary-50 border-primary-300 text-primary-700' 
              : 'bg-white border-gray-300 text-gray-700 hover:bg-gray-50'
            }
          `}
        >
          <FunnelIcon className="w-5 h-5" />
          <span className="hidden sm:inline">Bộ lọc</span>
          {hasActiveFilters && (
            <span className="w-2 h-2 bg-primary-500 rounded-full"></span>
          )}
        </button>

        {hasActiveFilters && (
          <button
            type="button"
            onClick={handleClearFilters}
            className="flex items-center gap-1 px-3 py-2.5 text-gray-600 hover:text-gray-800 transition-colors"
          >
            <XMarkIcon className="w-4 h-4" />
            <span className="hidden sm:inline text-sm">Xóa lọc</span>
          </button>
        )}
      </div>

      {/* Filter Panel */}
      {showFilters && (
        <div className="bg-gray-50 rounded-lg p-4 border border-gray-200">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5 gap-4">
            {/* Subject Filter */}
            <div className="space-y-1">
              <label className="block text-sm font-medium text-gray-700">
                Môn học
              </label>
              <select
                value={filters.subjectId || ''}
                onChange={(e) => handleFilterChange('subjectId', e.target.value)}
                disabled={disabled || loadingSubjects}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none text-sm"
              >
                <option value="">Tất cả môn học</option>
                {subjects.map((subject) => (
                  <option key={subject.id} value={subject.id}>
                    {subject.name}
                  </option>
                ))}
              </select>
            </div>

            {/* Topic Filter */}
            <div className="space-y-1">
              <label className="block text-sm font-medium text-gray-700">
                Chủ đề
              </label>
              <select
                value={filters.topicId || ''}
                onChange={(e) => handleFilterChange('topicId', e.target.value)}
                disabled={disabled || loadingTopics || !filters.subjectId}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none text-sm"
              >
                <option value="">Tất cả chủ đề</option>
                {topics.map((topic) => (
                  <option key={topic.id} value={topic.id}>
                    {topic.name}
                  </option>
                ))}
              </select>
            </div>

            {/* Question Type Filter */}
            <div className="space-y-1">
              <label className="block text-sm font-medium text-gray-700">
                Loại câu hỏi
              </label>
              <select
                value={filters.type || ''}
                onChange={(e) => handleFilterChange('type', e.target.value)}
                disabled={disabled}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none text-sm"
              >
                {typeOptions.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>

            {/* Difficulty Filter */}
            <div className="space-y-1">
              <label className="block text-sm font-medium text-gray-700">
                Độ khó
              </label>
              <select
                value={filters.difficulty || ''}
                onChange={(e) => handleFilterChange('difficulty', e.target.value)}
                disabled={disabled}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none text-sm"
              >
                {difficultyOptions.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>

            {/* Cognitive Level Filter */}
            <div className="space-y-1">
              <label className="block text-sm font-medium text-gray-700">
                Mức độ tư duy
              </label>
              <select
                value={filters.cognitiveLevel || ''}
                onChange={(e) => handleFilterChange('cognitiveLevel', e.target.value)}
                disabled={disabled}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none text-sm"
              >
                {cognitiveLevelOptions.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* My Questions Toggle */}
          {currentUserId && (
            <div className="mt-4 pt-4 border-t border-gray-200">
              <label className="flex items-center gap-2 cursor-pointer">
                <input
                  type="checkbox"
                  checked={!!filters.creatorId}
                  onChange={handleMyQuestionsToggle}
                  disabled={disabled}
                  className="w-4 h-4 text-primary-600 border-gray-300 rounded focus:ring-primary-500"
                />
                <span className="text-sm font-medium text-gray-700">
                  Chỉ hiển thị câu hỏi của tôi
                </span>
              </label>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default QuestionFilters;
