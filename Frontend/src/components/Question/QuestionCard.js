import { 
  EyeIcon, 
  PencilIcon, 
  TrashIcon, 
  DocumentDuplicateIcon,
  CheckCircleIcon,
  QuestionMarkCircleIcon,
  AcademicCapIcon,
  BookOpenIcon,
  UserIcon
} from '@heroicons/react/24/outline';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

/**
 * QuestionCard - Card hiển thị thông tin câu hỏi
 * Requirements: 5.1
 * Validates:
 *   - Property 20: Cấu trúc danh sách câu hỏi
 */
const QuestionCard = ({ 
  question, 
  onView, 
  onEdit, 
  onDelete, 
  onDuplicate,
  disabled = false 
}) => {
  // Difficulty badge styles
  const getDifficultyBadge = (difficulty) => {
    const styles = {
      EASY: 'bg-green-100 text-green-800',
      MEDIUM: 'bg-yellow-100 text-yellow-800',
      HARD: 'bg-red-100 text-red-800'
    };
    const labels = {
      EASY: 'Dễ',
      MEDIUM: 'Trung bình',
      HARD: 'Khó'
    };
    return {
      className: styles[difficulty] || 'bg-gray-100 text-gray-800',
      label: labels[difficulty] || difficulty
    };
  };

  // Question type badge styles
  const getTypeBadge = (type) => {
    const styles = {
      MULTIPLE_CHOICE: 'bg-blue-100 text-blue-800',
      SHORT_ANSWER: 'bg-purple-100 text-purple-800'
    };
    const labels = {
      MULTIPLE_CHOICE: 'Trắc nghiệm',
      SHORT_ANSWER: 'Tự luận'
    };
    return {
      className: styles[type] || 'bg-gray-100 text-gray-800',
      label: labels[type] || type
    };
  };

  // Cognitive level badge
  const getCognitiveLevelBadge = (level) => {
    const labels = {
      REMEMBER: 'Nhận biết',
      UNDERSTAND: 'Thông hiểu',
      APPLY: 'Vận dụng',
      ANALYZE: 'Vận dụng cao'
    };
    return labels[level] || level;
  };

  // Truncate content for display with HTML entity decoding
  const truncateContent = (content, maxLength = 150) => {
    if (!content) return '';
    const decoded = decodeHtmlEntities(content);
    if (decoded.length <= maxLength) return decoded;
    return decoded.substring(0, maxLength) + '...';
  };

  const difficultyBadge = getDifficultyBadge(question.difficulty);
  const typeBadge = getTypeBadge(question.type);
  const isUsedInTest = question.isUsedInTest || question.usedInTest;

  return (
    <div className="card hover:shadow-md transition-shadow duration-200">
      {/* Header */}
      <div className="flex items-start justify-between mb-3">
        <div className="flex items-center gap-2 flex-wrap">
          {/* Question ID */}
          <span className="text-xs font-mono text-gray-500 bg-gray-100 px-2 py-0.5 rounded">
            #{question.id}
          </span>
          
          {/* Type Badge */}
          <span className={`badge text-xs ${typeBadge.className}`}>
            {typeBadge.label}
          </span>
          
          {/* Difficulty Badge */}
          <span className={`badge text-xs ${difficultyBadge.className}`}>
            {difficultyBadge.label}
          </span>

          {/* Used in Test indicator */}
          {isUsedInTest && (
            <span className="badge text-xs bg-orange-100 text-orange-800">
              <CheckCircleIcon className="w-3 h-3 mr-1" />
              Đã dùng
            </span>
          )}
        </div>

        {/* Points */}
        <span className="text-sm font-semibold text-primary-600">
          {question.points || 1} điểm
        </span>
      </div>

      {/* Question Content - Hiển thị nổi bật */}
      <div className="mb-4 bg-blue-50 border border-blue-100 rounded-lg p-3">
        <p className="text-gray-900 font-medium text-base leading-relaxed">
          {truncateContent(question.content || question.contentPreview, 200) || 
           <span className="text-gray-400 italic">Không có nội dung</span>}
        </p>
      </div>

      {/* Metadata */}
      <div className="flex flex-wrap items-center gap-3 text-xs text-gray-500 mb-4">
        {/* Subject */}
        {(question.subject || question.subjectName) && (
          <div className="flex items-center gap-1">
            <BookOpenIcon className="w-4 h-4" />
            <span>{question.subject?.name || question.subjectName}</span>
          </div>
        )}

        {/* Topic */}
        {(question.topic || question.topicName) && (
          <div className="flex items-center gap-1">
            <QuestionMarkCircleIcon className="w-4 h-4" />
            <span>{question.topic?.name || question.topicName}</span>
          </div>
        )}

        {/* Cognitive Level */}
        {question.cognitiveLevel && (
          <div className="flex items-center gap-1">
            <AcademicCapIcon className="w-4 h-4" />
            <span>{getCognitiveLevelBadge(question.cognitiveLevel)}</span>
          </div>
        )}

        {/* Grade */}
        {question.grade && (
          <span className="text-gray-400">
            Khối {question.grade}
          </span>
        )}

        {/* Creator Name */}
        {(question.createdByName || question.creatorName) && (
          <div className="flex items-center gap-1 text-primary-600">
            <UserIcon className="w-4 h-4" />
            <span>{question.createdByName || question.creatorName}</span>
          </div>
        )}
      </div>

      {/* Actions */}
      <div className="flex items-center justify-end gap-2 pt-3 border-t border-gray-100">
        <button
          onClick={() => onView(question)}
          disabled={disabled}
          className="flex items-center gap-1 px-3 py-1.5 text-sm text-gray-600 hover:text-primary-600 hover:bg-primary-50 rounded-lg transition-colors"
          title="Xem chi tiết"
        >
          <EyeIcon className="w-4 h-4" />
          <span className="hidden sm:inline">Xem</span>
        </button>

        <button
          onClick={() => onEdit(question)}
          disabled={disabled || isUsedInTest}
          className={`
            flex items-center gap-1 px-3 py-1.5 text-sm rounded-lg transition-colors
            ${isUsedInTest 
              ? 'text-gray-400 cursor-not-allowed' 
              : 'text-gray-600 hover:text-blue-600 hover:bg-blue-50'
            }
          `}
          title={isUsedInTest ? 'Không thể sửa câu hỏi đã dùng trong bài kiểm tra' : 'Chỉnh sửa'}
        >
          <PencilIcon className="w-4 h-4" />
          <span className="hidden sm:inline">Sửa</span>
        </button>

        <button
          onClick={() => onDuplicate(question)}
          disabled={disabled}
          className="flex items-center gap-1 px-3 py-1.5 text-sm text-gray-600 hover:text-green-600 hover:bg-green-50 rounded-lg transition-colors"
          title="Nhân bản"
        >
          <DocumentDuplicateIcon className="w-4 h-4" />
          <span className="hidden sm:inline">Nhân bản</span>
        </button>

        <button
          onClick={() => onDelete(question)}
          disabled={disabled || isUsedInTest}
          className={`
            flex items-center gap-1 px-3 py-1.5 text-sm rounded-lg transition-colors
            ${isUsedInTest 
              ? 'text-gray-400 cursor-not-allowed' 
              : 'text-gray-600 hover:text-red-600 hover:bg-red-50'
            }
          `}
          title={isUsedInTest ? 'Không thể xóa câu hỏi đã dùng trong bài kiểm tra' : 'Xóa'}
        >
          <TrashIcon className="w-4 h-4" />
          <span className="hidden sm:inline">Xóa</span>
        </button>
      </div>
    </div>
  );
};

export default QuestionCard;
