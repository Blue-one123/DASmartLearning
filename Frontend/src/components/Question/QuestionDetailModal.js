import { useState, useEffect } from 'react';
import { 
  XMarkIcon, 
  CheckCircleIcon, 
  XCircleIcon,
  PhotoIcon,
  AcademicCapIcon,
  BookOpenIcon,
  ClockIcon,
  DocumentTextIcon
} from '@heroicons/react/24/outline';
import questionService from '../../services/questionService';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

/**
 * QuestionDetailModal - Modal xem chi tiết câu hỏi
 * Requirements: 5.5
 * Validates:
 *   - Property 24: Hiển thị chi tiết câu hỏi đầy đủ
 */
const QuestionDetailModal = ({ 
  isOpen, 
  onClose, 
  question,
  onEdit,
  onDuplicate
}) => {
  const [detailedAnswer, setDetailedAnswer] = useState(null);
  const [loadingAnswer, setLoadingAnswer] = useState(false);
  const [activeTab, setActiveTab] = useState('question');

  // Load detailed answer when modal opens
  useEffect(() => {
    if (isOpen && question?.id) {
      loadDetailedAnswer();
    }
  }, [isOpen, question?.id]);

  const loadDetailedAnswer = async () => {
    setLoadingAnswer(true);
    try {
      const response = await questionService.getDetailedAnswer(question.id);
      setDetailedAnswer(response.data || response);
    } catch (error) {
      console.error('Error loading detailed answer:', error);
      setDetailedAnswer(null);
    } finally {
      setLoadingAnswer(false);
    }
  };

  if (!isOpen || !question) return null;

  // Helper functions
  const getDifficultyLabel = (difficulty) => {
    const labels = {
      EASY: 'Dễ',
      MEDIUM: 'Trung bình',
      HARD: 'Khó'
    };
    return labels[difficulty] || difficulty;
  };

  const getDifficultyColor = (difficulty) => {
    const colors = {
      EASY: 'text-green-600 bg-green-100',
      MEDIUM: 'text-yellow-600 bg-yellow-100',
      HARD: 'text-red-600 bg-red-100'
    };
    return colors[difficulty] || 'text-gray-600 bg-gray-100';
  };

  const getTypeLabel = (type) => {
    const labels = {
      MULTIPLE_CHOICE: 'Trắc nghiệm',
      SHORT_ANSWER: 'Tự luận ngắn'
    };
    return labels[type] || type;
  };

  const getCognitiveLevelLabel = (level) => {
    const labels = {
      REMEMBER: 'Nhận biết',
      UNDERSTAND: 'Thông hiểu',
      APPLY: 'Vận dụng',
      ANALYZE: 'Vận dụng cao'
    };
    return labels[level] || level;
  };

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    return new Date(dateString).toLocaleDateString('vi-VN', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const isUsedInTest = question.isUsedInTest || question.usedInTest;

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-4xl max-h-[90vh] overflow-hidden flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-200">
          <div className="flex items-center gap-3">
            <span className="text-sm font-mono text-gray-500 bg-gray-100 px-2 py-1 rounded">
              #{question.id}
            </span>
            <h2 className="text-xl font-bold text-gray-900">
              Chi tiết câu hỏi
            </h2>
            {isUsedInTest && (
              <span className="badge text-xs bg-orange-100 text-orange-800">
                <CheckCircleIcon className="w-3 h-3 mr-1" />
                Đã dùng trong bài kiểm tra
              </span>
            )}
          </div>
          <button
            onClick={onClose}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
            aria-label="Đóng"
          >
            <XMarkIcon className="w-6 h-6 text-gray-500" />
          </button>
        </div>

        {/* Tabs */}
        <div className="flex border-b border-gray-200">
          <button
            onClick={() => setActiveTab('question')}
            className={`px-6 py-3 text-sm font-medium transition-colors ${
              activeTab === 'question'
                ? 'text-primary-600 border-b-2 border-primary-600'
                : 'text-gray-500 hover:text-gray-700'
            }`}
          >
            Câu hỏi
          </button>
          <button
            onClick={() => setActiveTab('answer')}
            className={`px-6 py-3 text-sm font-medium transition-colors ${
              activeTab === 'answer'
                ? 'text-primary-600 border-b-2 border-primary-600'
                : 'text-gray-500 hover:text-gray-700'
            }`}
          >
            Đáp án chi tiết
          </button>
          <button
            onClick={() => setActiveTab('metadata')}
            className={`px-6 py-3 text-sm font-medium transition-colors ${
              activeTab === 'metadata'
                ? 'text-primary-600 border-b-2 border-primary-600'
                : 'text-gray-500 hover:text-gray-700'
            }`}
          >
            Thông tin
          </button>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto p-6">
          {/* Question Tab */}
          {activeTab === 'question' && (
            <div className="space-y-6">
              {/* Question Content */}
              <div>
                <h3 className="text-sm font-medium text-gray-500 mb-2">Nội dung câu hỏi</h3>
                <div className="bg-gray-50 rounded-lg p-4">
                  <p className="text-gray-800 whitespace-pre-wrap">{decodeHtmlEntities(question.content)}</p>
                </div>
              </div>

              {/* Question Image */}
              {question.imageUrl && (
                <div>
                  <h3 className="text-sm font-medium text-gray-500 mb-2">Hình ảnh</h3>
                  <div className="bg-gray-50 rounded-lg p-4">
                    <img 
                      src={question.imageUrl} 
                      alt="Question" 
                      className="max-h-64 rounded-lg border border-gray-200"
                      onError={(e) => {
                        e.target.style.display = 'none';
                        e.target.nextSibling.style.display = 'flex';
                      }}
                    />
                    <div className="hidden items-center gap-2 text-gray-500">
                      <PhotoIcon className="w-5 h-5" />
                      <span>Không thể tải hình ảnh</span>
                    </div>
                  </div>
                </div>
              )}

              {/* Options (for MCQ) */}
              {question.type === 'MULTIPLE_CHOICE' && question.options && (
                <div>
                  <h3 className="text-sm font-medium text-gray-500 mb-2">Các đáp án</h3>
                  <div className="space-y-2">
                    {question.options.map((option, index) => (
                      <div 
                        key={option.id || index}
                        className={`
                          flex items-start gap-3 p-3 rounded-lg border
                          ${option.isCorrect || option.correct
                            ? 'bg-green-50 border-green-200' 
                            : 'bg-white border-gray-200'
                          }
                        `}
                      >
                        <span className="flex-shrink-0 w-6 h-6 flex items-center justify-center rounded-full bg-gray-200 text-sm font-medium">
                          {String.fromCharCode(65 + index)}
                        </span>
                        <div className="flex-1">
                          <p className="text-gray-800">{decodeHtmlEntities(option.content)}</p>
                          {option.explanation && (
                            <p className="text-sm text-gray-500 mt-1 italic">
                              {decodeHtmlEntities(option.explanation)}
                            </p>
                          )}
                        </div>
                        {(option.isCorrect || option.correct) && (
                          <CheckCircleIcon className="w-5 h-5 text-green-600 flex-shrink-0" />
                        )}
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* Correct Answer (for Short Answer) */}
              {question.type === 'SHORT_ANSWER' && question.correctAnswer && (
                <div>
                  <h3 className="text-sm font-medium text-gray-500 mb-2">Đáp án mẫu</h3>
                  <div className="bg-green-50 rounded-lg p-4 border border-green-200">
                    <p className="text-gray-800 whitespace-pre-wrap">{question.correctAnswer}</p>
                  </div>
                </div>
              )}
            </div>
          )}

          {/* Answer Tab */}
          {activeTab === 'answer' && (
            <div className="space-y-6">
              {loadingAnswer ? (
                <div className="flex items-center justify-center py-12">
                  <div className="loading-spinner"></div>
                </div>
              ) : detailedAnswer ? (
                <>
                  {/* Correct Explanation */}
                  {detailedAnswer.correctExplanation && (
                    <div>
                      <h3 className="text-sm font-medium text-gray-500 mb-2">Giải thích đáp án đúng</h3>
                      <div className="bg-green-50 rounded-lg p-4 border border-green-200">
                        <p className="text-gray-800 whitespace-pre-wrap">{detailedAnswer.correctExplanation}</p>
                      </div>
                    </div>
                  )}

                  {/* Incorrect Explanations */}
                  {detailedAnswer.incorrectExplanations && (
                    <div>
                      <h3 className="text-sm font-medium text-gray-500 mb-2">Giải thích đáp án sai</h3>
                      <div className="bg-red-50 rounded-lg p-4 border border-red-200">
                        <p className="text-gray-800 whitespace-pre-wrap">
                          {typeof detailedAnswer.incorrectExplanations === 'string' 
                            ? detailedAnswer.incorrectExplanations 
                            : JSON.stringify(detailedAnswer.incorrectExplanations, null, 2)
                          }
                        </p>
                      </div>
                    </div>
                  )}

                  {/* Key Points */}
                  {detailedAnswer.keyPoints && (
                    <div>
                      <h3 className="text-sm font-medium text-gray-500 mb-2">Các ý chính</h3>
                      <div className="bg-blue-50 rounded-lg p-4 border border-blue-200">
                        {Array.isArray(detailedAnswer.keyPoints) ? (
                          <ul className="list-disc list-inside space-y-1">
                            {detailedAnswer.keyPoints.map((point, index) => (
                              <li key={index} className="text-gray-800">{point}</li>
                            ))}
                          </ul>
                        ) : (
                          <p className="text-gray-800 whitespace-pre-wrap">{detailedAnswer.keyPoints}</p>
                        )}
                      </div>
                    </div>
                  )}

                  {/* Reasoning Steps */}
                  {detailedAnswer.reasoningSteps && (
                    <div>
                      <h3 className="text-sm font-medium text-gray-500 mb-2">Các bước lập luận</h3>
                      <div className="bg-purple-50 rounded-lg p-4 border border-purple-200">
                        {Array.isArray(detailedAnswer.reasoningSteps) ? (
                          <ol className="list-decimal list-inside space-y-1">
                            {detailedAnswer.reasoningSteps.map((step, index) => (
                              <li key={index} className="text-gray-800">{step}</li>
                            ))}
                          </ol>
                        ) : (
                          <p className="text-gray-800 whitespace-pre-wrap">{detailedAnswer.reasoningSteps}</p>
                        )}
                      </div>
                    </div>
                  )}

                  {/* Examples */}
                  {detailedAnswer.examples && (
                    <div>
                      <h3 className="text-sm font-medium text-gray-500 mb-2">Ví dụ minh họa</h3>
                      <div className="bg-yellow-50 rounded-lg p-4 border border-yellow-200">
                        <p className="text-gray-800 whitespace-pre-wrap">{detailedAnswer.examples}</p>
                      </div>
                    </div>
                  )}

                  {/* Formulas */}
                  {detailedAnswer.formulas && (
                    <div>
                      <h3 className="text-sm font-medium text-gray-500 mb-2">Công thức</h3>
                      <div className="bg-gray-50 rounded-lg p-4 border border-gray-200 font-mono">
                        <p className="text-gray-800 whitespace-pre-wrap">{detailedAnswer.formulas}</p>
                      </div>
                    </div>
                  )}

                  {/* Scoring Rubric */}
                  {detailedAnswer.scoringRubric && (
                    <div>
                      <h3 className="text-sm font-medium text-gray-500 mb-2">Thang điểm chi tiết</h3>
                      <div className="bg-orange-50 rounded-lg p-4 border border-orange-200">
                        <p className="text-gray-800 whitespace-pre-wrap">
                          {typeof detailedAnswer.scoringRubric === 'string' 
                            ? detailedAnswer.scoringRubric 
                            : JSON.stringify(detailedAnswer.scoringRubric, null, 2)
                          }
                        </p>
                      </div>
                    </div>
                  )}

                  {/* Answer Image */}
                  {detailedAnswer.imageUrl && (
                    <div>
                      <h3 className="text-sm font-medium text-gray-500 mb-2">Hình ảnh giải thích</h3>
                      <div className="bg-gray-50 rounded-lg p-4">
                        <img 
                          src={detailedAnswer.imageUrl} 
                          alt="Explanation" 
                          className="max-h-64 rounded-lg border border-gray-200"
                        />
                      </div>
                    </div>
                  )}
                </>
              ) : (
                <div className="text-center py-12 text-gray-500">
                  <DocumentTextIcon className="w-12 h-12 mx-auto mb-3 text-gray-300" />
                  <p>Chưa có đáp án chi tiết cho câu hỏi này</p>
                </div>
              )}
            </div>
          )}

          {/* Metadata Tab */}
          {activeTab === 'metadata' && (
            <div className="space-y-6">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {/* Type */}
                <div className="bg-gray-50 rounded-lg p-4">
                  <h4 className="text-sm font-medium text-gray-500 mb-1">Loại câu hỏi</h4>
                  <p className="text-gray-800 font-medium">{getTypeLabel(question.type)}</p>
                </div>

                {/* Difficulty */}
                <div className="bg-gray-50 rounded-lg p-4">
                  <h4 className="text-sm font-medium text-gray-500 mb-1">Độ khó</h4>
                  <span className={`badge ${getDifficultyColor(question.difficulty)}`}>
                    {getDifficultyLabel(question.difficulty)}
                  </span>
                </div>

                {/* Subject */}
                <div className="bg-gray-50 rounded-lg p-4">
                  <h4 className="text-sm font-medium text-gray-500 mb-1">Môn học</h4>
                  <div className="flex items-center gap-2">
                    <BookOpenIcon className="w-5 h-5 text-gray-400" />
                    <p className="text-gray-800">{question.subject?.name || question.subjectName || 'N/A'}</p>
                  </div>
                </div>

                {/* Topic */}
                <div className="bg-gray-50 rounded-lg p-4">
                  <h4 className="text-sm font-medium text-gray-500 mb-1">Chủ đề</h4>
                  <p className="text-gray-800">{question.topic?.name || question.topicName || 'Không có'}</p>
                </div>

                {/* Cognitive Level */}
                <div className="bg-gray-50 rounded-lg p-4">
                  <h4 className="text-sm font-medium text-gray-500 mb-1">Mức độ tư duy</h4>
                  <div className="flex items-center gap-2">
                    <AcademicCapIcon className="w-5 h-5 text-gray-400" />
                    <p className="text-gray-800">{getCognitiveLevelLabel(question.cognitiveLevel)}</p>
                  </div>
                </div>

                {/* Grade */}
                <div className="bg-gray-50 rounded-lg p-4">
                  <h4 className="text-sm font-medium text-gray-500 mb-1">Khối học</h4>
                  <p className="text-gray-800">Khối {question.grade || 'N/A'}</p>
                </div>

                {/* Points */}
                <div className="bg-gray-50 rounded-lg p-4">
                  <h4 className="text-sm font-medium text-gray-500 mb-1">Điểm số</h4>
                  <p className="text-gray-800 font-semibold text-primary-600">{question.points || 1} điểm</p>
                </div>

                {/* Multi-select */}
                {question.type === 'MULTIPLE_CHOICE' && (
                  <div className="bg-gray-50 rounded-lg p-4">
                    <h4 className="text-sm font-medium text-gray-500 mb-1">Chọn nhiều đáp án</h4>
                    <p className="text-gray-800">
                      {question.isMultiSelect || question.multiSelect ? 'Có' : 'Không'}
                    </p>
                  </div>
                )}

                {/* Created At */}
                <div className="bg-gray-50 rounded-lg p-4">
                  <h4 className="text-sm font-medium text-gray-500 mb-1">Ngày tạo</h4>
                  <div className="flex items-center gap-2">
                    <ClockIcon className="w-5 h-5 text-gray-400" />
                    <p className="text-gray-800">{formatDate(question.createdAt)}</p>
                  </div>
                </div>

                {/* Last Modified */}
                {question.lastModified && (
                  <div className="bg-gray-50 rounded-lg p-4">
                    <h4 className="text-sm font-medium text-gray-500 mb-1">Cập nhật lần cuối</h4>
                    <div className="flex items-center gap-2">
                      <ClockIcon className="w-5 h-5 text-gray-400" />
                      <p className="text-gray-800">{formatDate(question.lastModified)}</p>
                    </div>
                  </div>
                )}
              </div>
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="flex items-center justify-end gap-3 p-6 border-t border-gray-200 bg-gray-50">
          <button
            onClick={onClose}
            className="px-4 py-2 text-gray-700 bg-white border border-gray-300 hover:bg-gray-50 rounded-lg font-medium transition-colors"
          >
            Đóng
          </button>
          {onDuplicate && (
            <button
              onClick={() => {
                onDuplicate(question);
                onClose();
              }}
              className="px-4 py-2 text-green-700 bg-green-50 border border-green-300 hover:bg-green-100 rounded-lg font-medium transition-colors"
            >
              Nhân bản
            </button>
          )}
          {onEdit && !isUsedInTest && (
            <button
              onClick={() => {
                onEdit(question);
                onClose();
              }}
              className="px-4 py-2 bg-primary-600 text-white hover:bg-primary-700 rounded-lg font-medium transition-colors"
            >
              Chỉnh sửa
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

export default QuestionDetailModal;
