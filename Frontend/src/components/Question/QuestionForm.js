import { useState, useEffect } from 'react';
import { XMarkIcon, PhotoIcon } from '@heroicons/react/24/outline';
import QuestionTypeSelector from './QuestionTypeSelector';
import DifficultySelector from './DifficultySelector';
import CognitiveLevelSelector from './CognitiveLevelSelector';
import MCQEditor from './MCQEditor';
import ShortAnswerEditor from './ShortAnswerEditor';
import { LoadingSpinner } from '../Common';
import subjectService from '../../services/subjectService';

/**
 * QuestionForm - Form chính để tạo/sửa câu hỏi
 * Requirements: 1.1, 2.1, 3.3, 3.4
 * Validates:
 *   - Property 1: Lưu trữ đầy đủ thông tin câu hỏi trắc nghiệm
 *   - Property 5: Validation đáp án đúng cho MCQ
 *   - Property 6: Lưu trữ đầy đủ thông tin câu tự luận
 *   - Property 9: Validation đáp án mẫu cho tự luận
 *   - Property 12: Validation độ khó
 *   - Property 13: Validation mức độ tư duy Bloom
 *   - Property 14: Validation metadata bắt buộc
 */
const QuestionForm = ({ 
  isOpen, 
  onClose, 
  onSubmit, 
  initialData = null,
  isLoading = false 
}) => {
  // Form state
  const [formData, setFormData] = useState({
    type: 'MULTIPLE_CHOICE',
    content: '',
    subjectId: '',
    topicId: '',
    difficulty: '',
    cognitiveLevel: '',
    grade: '',
    points: 1,
    imageUrl: '',
    isMultiSelect: false,
    options: [],
    correctAnswer: '',
    expectedAnswer: '',
    explanation: '',
  });

  // Subjects and topics
  const [subjects, setSubjects] = useState([]);
  const [topics, setTopics] = useState([]);
  const [loadingSubjects, setLoadingSubjects] = useState(false);
  const [loadingTopics, setLoadingTopics] = useState(false);

  // Validation errors
  const [errors, setErrors] = useState({});

  // Grade options
  const grades = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '10', '11', '12'];

  // Load subjects on mount
  useEffect(() => {
    loadSubjects();
  }, []);

  // Load topics when subject changes
  useEffect(() => {
    if (formData.subjectId) {
      loadTopics(formData.subjectId);
    } else {
      setTopics([]);
      setFormData(prev => ({ ...prev, topicId: '' }));
    }
  }, [formData.subjectId]);

  // Initialize form with initial data (for edit mode)
  useEffect(() => {
    if (initialData) {
      setFormData({
        type: initialData.type || 'MULTIPLE_CHOICE',
        content: initialData.content || '',
        subjectId: initialData.subjectId || initialData.subject?.id || '',
        topicId: initialData.topicId || initialData.topic?.id || '',
        difficulty: initialData.difficulty || '',
        cognitiveLevel: initialData.cognitiveLevel || '',
        grade: initialData.grade || '',
        points: initialData.points || 1,
        imageUrl: initialData.imageUrl || '',
        isMultiSelect: initialData.isMultiSelect || false,
        options: initialData.options || [],
        correctAnswer: initialData.correctAnswer || '',
        expectedAnswer: initialData.expectedAnswer || '',
        explanation: initialData.explanation || '',
      });
    } else {
      // Reset form for create mode
      setFormData({
        type: 'MULTIPLE_CHOICE',
        content: '',
        subjectId: '',
        topicId: '',
        difficulty: '',
        cognitiveLevel: '',
        grade: '',
        points: 1,
        imageUrl: '',
        isMultiSelect: false,
        options: [],
        correctAnswer: '',
        expectedAnswer: '',
        explanation: '',
      });
    }
    setErrors({});
  }, [initialData, isOpen]);

  const loadSubjects = async () => {
    setLoadingSubjects(true);
    try {
      const data = await subjectService.getAllSubjects();
      // Service now returns array directly
      setSubjects(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Error loading subjects:', error);
      setSubjects([]);
    } finally {
      setLoadingSubjects(false);
    }
  };

  const loadTopics = async (subjectId) => {
    setLoadingTopics(true);
    try {
      const data = await subjectService.getSubjectTopics(subjectId);
      // Service now returns array directly
      setTopics(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Error loading topics:', error);
      setTopics([]);
    } finally {
      setLoadingTopics(false);
    }
  };

  const handleChange = (field, value) => {
    setFormData(prev => ({ ...prev, [field]: value }));
    // Clear error when field is changed
    if (errors[field]) {
      setErrors(prev => ({ ...prev, [field]: null }));
    }
  };

  const validateForm = () => {
    const newErrors = {};

    // Required fields validation
    if (!formData.content?.trim()) {
      newErrors.content = 'Nội dung câu hỏi không được để trống';
    }

    if (!formData.subjectId) {
      newErrors.subjectId = 'Vui lòng chọn môn học';
    }

    if (!formData.difficulty) {
      newErrors.difficulty = 'Vui lòng chọn độ khó';
    }

    if (!formData.cognitiveLevel) {
      newErrors.cognitiveLevel = 'Vui lòng chọn mức độ tư duy';
    }

    if (!formData.grade) {
      newErrors.grade = 'Vui lòng chọn khối học';
    }

    if (!formData.points || formData.points < 1) {
      newErrors.points = 'Điểm số phải lớn hơn 0';
    }

    // Type-specific validation
    if (formData.type === 'MULTIPLE_CHOICE') {
      // Validate MCQ options
      if (!formData.options || formData.options.length < 4) {
        newErrors.options = 'Câu hỏi trắc nghiệm phải có ít nhất 4 đáp án';
      } else {
        // Check if at least one correct answer
        const hasCorrectAnswer = formData.options.some(opt => opt.isCorrect);
        if (!hasCorrectAnswer) {
          newErrors.options = 'Phải có ít nhất một đáp án đúng';
        }

        // Check if all options have content
        formData.options.forEach((opt, index) => {
          if (!opt.content?.trim()) {
            newErrors[`option_${index}`] = 'Nội dung đáp án không được để trống';
          }
        });
      }
    } else if (formData.type === 'SHORT_ANSWER') {
      // Validate short answer
      if (!formData.correctAnswer?.trim()) {
        newErrors.correctAnswer = 'Đáp án mẫu không được để trống';
      }
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    // Prepare data for submission
    const submitData = {
      ...formData,
      subjectId: parseInt(formData.subjectId),
      topicId: formData.topicId ? parseInt(formData.topicId) : null,
      points: parseInt(formData.points),
    };

    onSubmit(submitData);
  };

  if (!isOpen) return null;

  const isEditMode = !!initialData;

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-4xl max-h-[90vh] overflow-hidden flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-200">
          <h2 className="text-xl font-bold text-gray-900">
            {isEditMode ? 'Chỉnh sửa câu hỏi' : 'Tạo câu hỏi mới'}
          </h2>
          <button
            onClick={onClose}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
            aria-label="Đóng"
          >
            <XMarkIcon className="w-6 h-6 text-gray-500" />
          </button>
        </div>

        {/* Form Content */}
        <form onSubmit={handleSubmit} className="flex-1 overflow-y-auto p-6 space-y-6">
          {/* Question Type */}
          <QuestionTypeSelector
            value={formData.type}
            onChange={(value) => handleChange('type', value)}
            disabled={isEditMode || isLoading}
          />

          {/* Question Content */}
          <div className="space-y-2">
            <label className="block text-sm font-medium text-gray-700">
              Nội dung câu hỏi <span className="text-red-500">*</span>
            </label>
            <textarea
              value={formData.content}
              onChange={(e) => handleChange('content', e.target.value)}
              placeholder="Nhập nội dung câu hỏi..."
              disabled={isLoading}
              rows={4}
              className={`
                w-full input-field resize-none
                ${errors.content ? 'border-red-300 focus:ring-red-500' : ''}
              `}
            />
            {errors.content && (
              <p className="text-sm text-red-600">{errors.content}</p>
            )}
          </div>

          {/* Subject and Topic */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <label className="block text-sm font-medium text-gray-700">
                Môn học <span className="text-red-500">*</span>
              </label>
              <select
                value={formData.subjectId}
                onChange={(e) => handleChange('subjectId', e.target.value)}
                disabled={isLoading || loadingSubjects}
                className={`
                  w-full input-field
                  ${errors.subjectId ? 'border-red-300 focus:ring-red-500' : ''}
                `}
              >
                <option value="">-- Chọn môn học --</option>
                {subjects.map((subject) => (
                  <option key={subject.id} value={subject.id}>
                    {subject.name}
                  </option>
                ))}
              </select>
              {errors.subjectId && (
                <p className="text-sm text-red-600">{errors.subjectId}</p>
              )}
            </div>

            <div className="space-y-2">
              <label className="block text-sm font-medium text-gray-700">
                Chủ đề
              </label>
              <select
                value={formData.topicId}
                onChange={(e) => handleChange('topicId', e.target.value)}
                disabled={isLoading || loadingTopics || !formData.subjectId}
                className="w-full input-field"
              >
                <option value="">-- Chọn chủ đề --</option>
                {topics.map((topic) => (
                  <option key={topic.id} value={topic.id}>
                    {topic.name}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* Grade and Points */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="space-y-2">
              <label className="block text-sm font-medium text-gray-700">
                Khối học <span className="text-red-500">*</span>
              </label>
              <select
                value={formData.grade}
                onChange={(e) => handleChange('grade', e.target.value)}
                disabled={isLoading}
                className={`
                  w-full input-field
                  ${errors.grade ? 'border-red-300 focus:ring-red-500' : ''}
                `}
              >
                <option value="">-- Chọn khối --</option>
                {grades.map((grade) => (
                  <option key={grade} value={grade}>
                    Khối {grade}
                  </option>
                ))}
              </select>
              {errors.grade && (
                <p className="text-sm text-red-600">{errors.grade}</p>
              )}
            </div>

            <div className="space-y-2">
              <label className="block text-sm font-medium text-gray-700">
                Điểm số <span className="text-red-500">*</span>
              </label>
              <input
                type="number"
                min="1"
                max="100"
                value={formData.points}
                onChange={(e) => handleChange('points', e.target.value)}
                disabled={isLoading}
                className={`
                  w-full input-field
                  ${errors.points ? 'border-red-300 focus:ring-red-500' : ''}
                `}
              />
              {errors.points && (
                <p className="text-sm text-red-600">{errors.points}</p>
              )}
            </div>
          </div>

          {/* Difficulty */}
          <DifficultySelector
            value={formData.difficulty}
            onChange={(value) => handleChange('difficulty', value)}
            error={errors.difficulty}
            disabled={isLoading}
          />

          {/* Cognitive Level */}
          <CognitiveLevelSelector
            value={formData.cognitiveLevel}
            onChange={(value) => handleChange('cognitiveLevel', value)}
            error={errors.cognitiveLevel}
            disabled={isLoading}
          />

          {/* Image URL (optional) */}
          <div className="space-y-2">
            <label className="block text-sm font-medium text-gray-700">
              Hình ảnh (URL)
            </label>
            <div className="flex items-center gap-2">
              <PhotoIcon className="w-5 h-5 text-gray-400" />
              <input
                type="url"
                value={formData.imageUrl}
                onChange={(e) => handleChange('imageUrl', e.target.value)}
                placeholder="https://example.com/image.jpg"
                disabled={isLoading}
                className="flex-1 input-field"
              />
            </div>
            {formData.imageUrl && (
              <div className="mt-2">
                <img 
                  src={formData.imageUrl} 
                  alt="Preview" 
                  className="max-h-40 rounded-lg border border-gray-200"
                  onError={(e) => e.target.style.display = 'none'}
                />
              </div>
            )}
          </div>

          {/* Type-specific editors */}
          <div className="border-t border-gray-200 pt-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">
              {formData.type === 'MULTIPLE_CHOICE' ? 'Các đáp án' : 'Đáp án mẫu'}
            </h3>

            {formData.type === 'MULTIPLE_CHOICE' ? (
              <MCQEditor
                options={formData.options}
                onChange={(options) => handleChange('options', options)}
                isMultiSelect={formData.isMultiSelect}
                onMultiSelectChange={(value) => handleChange('isMultiSelect', value)}
                errors={errors}
                disabled={isLoading}
              />
            ) : (
              <ShortAnswerEditor
                correctAnswer={formData.correctAnswer}
                expectedAnswer={formData.expectedAnswer}
                explanation={formData.explanation}
                onCorrectAnswerChange={(value) => handleChange('correctAnswer', value)}
                onExpectedAnswerChange={(value) => handleChange('expectedAnswer', value)}
                onExplanationChange={(value) => handleChange('explanation', value)}
                errors={errors}
                disabled={isLoading}
              />
            )}
          </div>
        </form>

        {/* Footer */}
        <div className="flex items-center justify-end gap-3 p-6 border-t border-gray-200 bg-gray-50">
          <button
            type="button"
            onClick={onClose}
            disabled={isLoading}
            className="px-4 py-2 text-gray-700 bg-white border border-gray-300 hover:bg-gray-50 rounded-lg font-medium transition-colors"
          >
            Hủy
          </button>
          <button
            type="submit"
            onClick={handleSubmit}
            disabled={isLoading}
            className={`
              flex items-center justify-center gap-2 px-6 py-2 bg-primary-600 text-white rounded-lg font-medium transition-colors
              ${isLoading ? 'opacity-50 cursor-not-allowed' : 'hover:bg-primary-700'}
            `}
          >
            {isLoading ? (
              <>
                <LoadingSpinner size="sm" />
                <span>Đang xử lý...</span>
              </>
            ) : (
              isEditMode ? 'Cập nhật' : 'Tạo câu hỏi'
            )}
          </button>
        </div>
      </div>
    </div>
  );
};

export default QuestionForm;
