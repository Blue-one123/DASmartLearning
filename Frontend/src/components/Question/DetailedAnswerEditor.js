import { useState, useEffect } from 'react';
import { 
  XMarkIcon, 
  BookOpenIcon,
  CheckCircleIcon,
  ExclamationTriangleIcon
} from '@heroicons/react/24/outline';
import MCQExplanationEditor from './MCQExplanationEditor';
import ShortAnswerExplanationEditor from './ShortAnswerExplanationEditor';
import ScoringRubricEditor from './ScoringRubricEditor';
import questionService from '../../services/questionService';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

/**
 * DetailedAnswerEditor - Main editor for detailed answers
 * Requirements: 1.2, 2.2, 2.4
 * Validates:
 *   - Property 2: Lưu trữ giải thích cho từng đáp án
 *   - Property 7: Lưu trữ cấu trúc đáp án chi tiết cho tự luận
 *   - Property 8: Lưu trữ rubric chấm điểm
 */
const DetailedAnswerEditor = ({ 
  isOpen, 
  onClose, 
  question,
  onSave,
  isLoading: externalLoading = false 
}) => {
  // Form state
  const [formData, setFormData] = useState({
    correctExplanation: '',
    incorrectExplanations: '{}',
    keyPoints: '[]',
    reasoningSteps: '[]',
    examples: '',
    formulas: '',
    scoringRubric: '[]',
    imageUrl: '',
  });

  const [isLoading, setIsLoading] = useState(false);
  const [isSaving, setIsSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [hasExistingAnswer, setHasExistingAnswer] = useState(false);

  // Load existing detailed answer when question changes
  useEffect(() => {
    if (isOpen && question?.id) {
      loadDetailedAnswer();
    }
  }, [isOpen, question?.id]);

  // Reset form when modal closes
  useEffect(() => {
    if (!isOpen) {
      setFormData({
        correctExplanation: '',
        incorrectExplanations: '{}',
        keyPoints: '[]',
        reasoningSteps: '[]',
        examples: '',
        formulas: '',
        scoringRubric: '[]',
        imageUrl: '',
      });
      setError('');
      setSuccess('');
      setHasExistingAnswer(false);
    }
  }, [isOpen]);

  const loadDetailedAnswer = async () => {
    setIsLoading(true);
    setError('');
    
    try {
      const response = await questionService.getDetailedAnswer(question.id);
      if (response.success && response.data) {
        const data = response.data;
        setFormData({
          correctExplanation: data.correctExplanation || '',
          incorrectExplanations: data.incorrectExplanations || '{}',
          keyPoints: data.keyPoints || '[]',
          reasoningSteps: data.reasoningSteps || '[]',
          examples: data.examples || '',
          formulas: data.formulas || '',
          scoringRubric: data.scoringRubric || '[]',
          imageUrl: data.imageUrl || '',
        });
        setHasExistingAnswer(true);
      }
    } catch (err) {
      // 404 means no detailed answer exists yet, which is fine
      if (err.response?.status !== 404) {
        console.error('Error loading detailed answer:', err);
      }
      setHasExistingAnswer(false);
    } finally {
      setIsLoading(false);
    }
  };

  const handleChange = (field, value) => {
    setFormData(prev => ({ ...prev, [field]: value }));
    setError('');
    setSuccess('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!question?.id) {
      setError('Không tìm thấy thông tin câu hỏi');
      return;
    }

    setIsSaving(true);
    setError('');
    setSuccess('');

    try {
      const submitData = {
        ...formData,
        questionId: question.id,
      };

      let response;
      if (hasExistingAnswer) {
        response = await questionService.updateDetailedAnswer(question.id, submitData);
      } else {
        response = await questionService.createDetailedAnswer(question.id, submitData);
      }

      if (response.success) {
        setSuccess('Đã lưu đáp án chi tiết thành công!');
        setHasExistingAnswer(true);
        
        if (onSave) {
          onSave(response.data);
        }

        // Auto close after success
        setTimeout(() => {
          onClose();
        }, 1500);
      } else {
        setError(response.message || 'Không thể lưu đáp án chi tiết');
      }
    } catch (err) {
      console.error('Error saving detailed answer:', err);
      setError(err.userMessage || err.response?.data?.message || 'Không thể lưu đáp án chi tiết');
    } finally {
      setIsSaving(false);
    }
  };

  if (!isOpen) return null;

  const isMCQ = question?.type === 'MULTIPLE_CHOICE';
  const disabled = isLoading || isSaving || externalLoading;

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-4xl max-h-[90vh] overflow-hidden flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-200 bg-gradient-to-r from-primary-50 to-blue-50">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-primary-100 rounded-lg">
              <BookOpenIcon className="w-6 h-6 text-primary-600" />
            </div>
            <div>
              <h2 className="text-xl font-bold text-gray-900">
                Đáp án chi tiết
              </h2>
              <p className="text-sm text-gray-500">
                {isMCQ ? 'Câu hỏi trắc nghiệm' : 'Câu hỏi tự luận'} • 
                {hasExistingAnswer ? ' Chỉnh sửa' : ' Tạo mới'}
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            disabled={disabled}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
            aria-label="Đóng"
          >
            <XMarkIcon className="w-6 h-6 text-gray-500" />
          </button>
        </div>

        {/* Question preview */}
        <div className="px-6 py-4 bg-gray-50 border-b border-gray-200">
          <h3 className="text-sm font-medium text-gray-500 mb-2">Câu hỏi:</h3>
          <p className="text-gray-900 line-clamp-3">{decodeHtmlEntities(question?.content)}</p>
        </div>

        {/* Form Content */}
        <form onSubmit={handleSubmit} className="flex-1 overflow-y-auto p-6">
          {isLoading ? (
            <div className="flex flex-col items-center justify-center py-12">
              <svg className="animate-spin h-10 w-10 text-primary-600 mb-4" viewBox="0 0 24 24">
                <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" />
                <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
              </svg>
              <p className="text-gray-500">Đang tải đáp án chi tiết...</p>
            </div>
          ) : (
            <div className="space-y-8">
              {/* MCQ Explanation Editor */}
              {isMCQ ? (
                <MCQExplanationEditor
                  options={question?.options || []}
                  correctExplanation={formData.correctExplanation}
                  incorrectExplanations={formData.incorrectExplanations}
                  imageUrl={formData.imageUrl}
                  onCorrectExplanationChange={(value) => handleChange('correctExplanation', value)}
                  onIncorrectExplanationsChange={(value) => handleChange('incorrectExplanations', value)}
                  onImageUrlChange={(value) => handleChange('imageUrl', value)}
                  disabled={disabled}
                />
              ) : (
                <>
                  {/* Short Answer Explanation Editor */}
                  <ShortAnswerExplanationEditor
                    keyPoints={formData.keyPoints}
                    reasoningSteps={formData.reasoningSteps}
                    examples={formData.examples}
                    formulas={formData.formulas}
                    imageUrl={formData.imageUrl}
                    onKeyPointsChange={(value) => handleChange('keyPoints', value)}
                    onReasoningStepsChange={(value) => handleChange('reasoningSteps', value)}
                    onExamplesChange={(value) => handleChange('examples', value)}
                    onFormulasChange={(value) => handleChange('formulas', value)}
                    onImageUrlChange={(value) => handleChange('imageUrl', value)}
                    disabled={disabled}
                  />

                  {/* Scoring Rubric Editor */}
                  <div className="pt-6 border-t border-gray-200">
                    <h3 className="text-lg font-semibold text-gray-900 mb-4">
                      Thang điểm chi tiết
                    </h3>
                    <ScoringRubricEditor
                      scoringRubric={formData.scoringRubric}
                      totalPoints={question?.points || 10}
                      onChange={(value) => handleChange('scoringRubric', value)}
                      disabled={disabled}
                    />
                  </div>
                </>
              )}
            </div>
          )}
        </form>

        {/* Footer */}
        <div className="p-6 border-t border-gray-200 bg-gray-50">
          {/* Error message */}
          {error && (
            <div className="flex items-center gap-2 p-3 mb-4 bg-red-50 border border-red-200 rounded-lg">
              <ExclamationTriangleIcon className="w-5 h-5 text-red-500 flex-shrink-0" />
              <p className="text-sm text-red-600">{error}</p>
            </div>
          )}

          {/* Success message */}
          {success && (
            <div className="flex items-center gap-2 p-3 mb-4 bg-green-50 border border-green-200 rounded-lg">
              <CheckCircleIcon className="w-5 h-5 text-green-500 flex-shrink-0" />
              <p className="text-sm text-green-600">{success}</p>
            </div>
          )}

          <div className="flex items-center justify-end gap-3">
            <button
              type="button"
              onClick={onClose}
              disabled={disabled}
              className="px-4 py-2 text-gray-700 bg-white border border-gray-300 hover:bg-gray-50 rounded-lg font-medium transition-colors"
            >
              Hủy
            </button>
            <button
              type="submit"
              onClick={handleSubmit}
              disabled={disabled}
              className={`
                px-6 py-2 bg-primary-600 text-white rounded-lg font-medium transition-colors
                ${disabled ? 'opacity-50 cursor-not-allowed' : 'hover:bg-primary-700'}
              `}
            >
              {isSaving ? (
                <span className="flex items-center gap-2">
                  <svg className="animate-spin h-4 w-4" viewBox="0 0 24 24">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none" />
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z" />
                  </svg>
                  Đang lưu...
                </span>
              ) : (
                hasExistingAnswer ? 'Cập nhật' : 'Lưu đáp án chi tiết'
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default DetailedAnswerEditor;
