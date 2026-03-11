import { useState, useEffect } from 'react';
import { 
  AcademicCapIcon, 
  ChartBarIcon,
  ExclamationTriangleIcon 
} from '@heroicons/react/24/outline';
import subjectService from '../../services/subjectService';
import DifficultyDistributionInput from './DifficultyDistributionInput';
import CognitiveLevelDistributionInput from './CognitiveLevelDistributionInput';

/**
 * TestCriteriaForm - Form nhập tiêu chí tạo đề tự động
 * Requirements: 9.1
 * Validates: Property 40 - Chấp nhận tiêu chí tạo đề
 */
const TestCriteriaForm = ({ 
  criteria, 
  onChange, 
  onSubmit,
  onPreview,
  loading = false,
  errors = {}
}) => {
  const [subjects, setSubjects] = useState([]);
  const [topics, setTopics] = useState([]);
  const [loadingSubjects, setLoadingSubjects] = useState(false);
  const [loadingTopics, setLoadingTopics] = useState(false);
  const [validationErrors, setValidationErrors] = useState({});

  // Load subjects on mount
  useEffect(() => {
    loadSubjects();
  }, []);

  // Load topics when subject changes
  useEffect(() => {
    if (criteria.subjectId) {
      loadTopics(criteria.subjectId);
    } else {
      setTopics([]);
    }
  }, [criteria.subjectId]);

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

  const handleFieldChange = (field, value) => {
    onChange({ ...criteria, [field]: value });
    
    // Clear validation error for this field
    if (validationErrors[field]) {
      setValidationErrors({ ...validationErrors, [field]: null });
    }
  };

  const validateForm = () => {
    const newErrors = {};

    // Validate required fields
    if (!criteria.subjectId) {
      newErrors.subjectId = 'Vui lòng chọn môn học';
    }

    if (!criteria.totalQuestions || criteria.totalQuestions < 1) {
      newErrors.totalQuestions = 'Số lượng câu hỏi phải lớn hơn 0';
    }

    // Validate difficulty distribution
    if (criteria.difficultyDistribution) {
      const diffTotal = Object.values(criteria.difficultyDistribution).reduce((sum, val) => sum + (val || 0), 0);
      if (diffTotal !== 100) {
        newErrors.difficultyDistribution = `Tổng phân bổ độ khó phải bằng 100% (hiện tại: ${diffTotal}%)`;
      }
    }

    // Validate cognitive level distribution
    if (criteria.cognitiveLevelDistribution) {
      const cogTotal = Object.values(criteria.cognitiveLevelDistribution).reduce((sum, val) => sum + (val || 0), 0);
      if (cogTotal !== 100) {
        newErrors.cognitiveLevelDistribution = `Tổng phân bổ mức độ tư duy phải bằng 100% (hiện tại: ${cogTotal}%)`;
      }
    }

    setValidationErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (validateForm()) {
      onSubmit(criteria);
    }
  };

  const handlePreview = () => {
    if (validateForm()) {
      onPreview(criteria);
    }
  };

  const allErrors = { ...validationErrors, ...errors };

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      {/* Header */}
      <div className="flex items-center gap-3 pb-4 border-b border-gray-200">
        <div className="p-2 bg-primary-100 rounded-lg">
          <AcademicCapIcon className="w-6 h-6 text-primary-600" />
        </div>
        <div>
          <h3 className="text-lg font-semibold text-gray-900">
            Tiêu chí tạo đề tự động
          </h3>
          <p className="text-sm text-gray-600">
            Nhập thông tin để hệ thống tự động chọn câu hỏi phù hợp
          </p>
        </div>
      </div>

      {/* Basic Information */}
      <div className="space-y-4">
        <h4 className="font-medium text-gray-900 flex items-center gap-2">
          <ChartBarIcon className="w-5 h-5 text-gray-500" />
          Thông tin cơ bản
        </h4>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {/* Subject Selection */}
          <div className="space-y-2">
            <label className="block text-sm font-medium text-gray-700">
              Môn học <span className="text-red-500">*</span>
            </label>
            <select
              value={criteria.subjectId || ''}
              onChange={(e) => handleFieldChange('subjectId', e.target.value)}
              disabled={loading || loadingSubjects}
              className={`
                w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none
                ${allErrors.subjectId ? 'border-red-300' : 'border-gray-300'}
              `}
            >
              <option value="">-- Chọn môn học --</option>
              {subjects.map((subject) => (
                <option key={subject.id} value={subject.id}>
                  {subject.name}
                </option>
              ))}
            </select>
            {allErrors.subjectId && (
              <p className="text-sm text-red-600">{allErrors.subjectId}</p>
            )}
          </div>

          {/* Total Questions */}
          <div className="space-y-2">
            <label className="block text-sm font-medium text-gray-700">
              Số lượng câu hỏi <span className="text-red-500">*</span>
            </label>
            <input
              type="number"
              min="1"
              value={criteria.totalQuestions || ''}
              onChange={(e) => handleFieldChange('totalQuestions', parseInt(e.target.value) || 0)}
              disabled={loading}
              placeholder="Nhập số lượng câu hỏi"
              className={`
                w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none
                ${allErrors.totalQuestions ? 'border-red-300' : 'border-gray-300'}
              `}
            />
            {allErrors.totalQuestions && (
              <p className="text-sm text-red-600">{allErrors.totalQuestions}</p>
            )}
          </div>
        </div>

        {/* Topics Selection (Optional) */}
        <div className="space-y-2">
          <label className="block text-sm font-medium text-gray-700">
            Chủ đề (tùy chọn)
          </label>
          <select
            multiple
            value={criteria.topicIds || []}
            onChange={(e) => {
              const selected = Array.from(e.target.selectedOptions, option => option.value);
              handleFieldChange('topicIds', selected);
            }}
            disabled={loading || loadingTopics || !criteria.subjectId}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent outline-none"
            size="4"
          >
            {topics.map((topic) => (
              <option key={topic.id} value={topic.id}>
                {topic.name}
              </option>
            ))}
          </select>
          <p className="text-xs text-gray-500">
            Giữ Ctrl (hoặc Cmd) để chọn nhiều chủ đề. Để trống để chọn tất cả chủ đề.
          </p>
        </div>

        {/* Exclude Used Questions */}
        <div className="flex items-center gap-2">
          <input
            type="checkbox"
            id="excludeUsedQuestions"
            checked={criteria.excludeUsedQuestions !== false}
            onChange={(e) => handleFieldChange('excludeUsedQuestions', e.target.checked)}
            disabled={loading}
            className="w-4 h-4 text-primary-600 border-gray-300 rounded focus:ring-primary-500"
          />
          <label htmlFor="excludeUsedQuestions" className="text-sm text-gray-700">
            Loại trừ câu hỏi đã sử dụng trong các bài kiểm tra khác
          </label>
        </div>
      </div>

      {/* Difficulty Distribution */}
      <div className="space-y-4">
        <DifficultyDistributionInput
          distribution={criteria.difficultyDistribution || {}}
          onChange={(dist) => handleFieldChange('difficultyDistribution', dist)}
          disabled={loading}
          error={allErrors.difficultyDistribution}
        />
      </div>

      {/* Cognitive Level Distribution */}
      <div className="space-y-4">
        <CognitiveLevelDistributionInput
          distribution={criteria.cognitiveLevelDistribution || {}}
          onChange={(dist) => handleFieldChange('cognitiveLevelDistribution', dist)}
          disabled={loading}
          error={allErrors.cognitiveLevelDistribution}
        />
      </div>

      {/* Warning Message */}
      {(allErrors.difficultyDistribution || allErrors.cognitiveLevelDistribution) && (
        <div className="flex items-start gap-3 p-4 bg-yellow-50 border border-yellow-200 rounded-lg">
          <ExclamationTriangleIcon className="w-5 h-5 text-yellow-600 flex-shrink-0 mt-0.5" />
          <div className="text-sm text-yellow-800">
            <p className="font-medium">Lưu ý về phân bổ tỷ lệ</p>
            <p className="mt-1">
              Tổng tỷ lệ phần trăm của mỗi loại phân bổ phải bằng 100%. 
              Vui lòng điều chỉnh các giá trị để đảm bảo tổng bằng 100%.
            </p>
          </div>
        </div>
      )}

      {/* Action Buttons */}
      <div className="flex items-center gap-3 pt-4 border-t border-gray-200">
        <button
          type="button"
          onClick={handlePreview}
          disabled={loading}
          className="flex-1 px-4 py-2.5 border border-gray-300 text-gray-700 font-medium rounded-lg hover:bg-gray-50 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
        >
          Xem trước
        </button>
        <button
          type="submit"
          disabled={loading}
          className="flex-1 px-4 py-2.5 bg-primary-600 text-white font-medium rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {loading ? 'Đang tạo đề...' : 'Tạo đề tự động'}
        </button>
      </div>
    </form>
  );
};

export default TestCriteriaForm;
