import { 
  CheckCircleIcon, 
  XCircleIcon,
  InformationCircleIcon
} from '@heroicons/react/24/solid';
import DetailedExplanation from './DetailedExplanation';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

/**
 * MCQFeedback - Component hiển thị giải thích cho câu trắc nghiệm
 * Requirements: 6.2, 6.3, 6.4
 * Validates:
 *   - Property 25: So sánh câu trả lời MCQ
 *   - Property 26: Hiển thị feedback cho câu trả lời sai
 *   - Property 27: Cấu trúc giải thích MCQ
 *   - Property 28: Hiển thị media trong giải thích
 */
const MCQFeedback = ({
  feedback,
  showExplanation = true,
  className = ''
}) => {
  if (!feedback) {
    return null;
  }

  const {
    questionId,
    questionContent,
    correct,
    pointsEarned,
    maxPoints,
    selectedOptions = [],
    correctOptions = [],
    allOptions = [],
    correctExplanation,
    imageUrl,
    formulas,
    examples
  } = feedback;

  // Get option letter (A, B, C, D...)
  const getOptionLetter = (index) => String.fromCharCode(65 + index);

  // Determine option status
  const getOptionStatus = (option) => {
    const isSelected = option.isSelected || option.selected;
    const isCorrect = option.isCorrect || option.correct;
    
    if (isSelected && isCorrect) return 'correct-selected'; // Green - correct and selected
    if (isSelected && !isCorrect) return 'incorrect-selected'; // Red - wrong selection
    if (!isSelected && isCorrect) return 'correct-missed'; // Yellow - should have selected
    return 'neutral'; // Gray - not selected, not correct
  };

  const getOptionStyles = (status) => {
    switch (status) {
      case 'correct-selected':
        return 'bg-green-100 border-green-400 ring-2 ring-green-400';
      case 'incorrect-selected':
        return 'bg-red-100 border-red-400 ring-2 ring-red-400';
      case 'correct-missed':
        return 'bg-yellow-100 border-yellow-400';
      default:
        return 'bg-gray-50 border-gray-200';
    }
  };

  const getOptionIcon = (status) => {
    switch (status) {
      case 'correct-selected':
        return <CheckCircleIcon className="w-5 h-5 text-green-600" />;
      case 'incorrect-selected':
        return <XCircleIcon className="w-5 h-5 text-red-600" />;
      case 'correct-missed':
        return <CheckCircleIcon className="w-5 h-5 text-yellow-600" />;
      default:
        return null;
    }
  };

  return (
    <div className={`space-y-6 ${className}`}>
      {/* Score Header */}
      <div className={`flex items-center justify-between p-4 rounded-lg ${
        correct ? 'bg-green-100' : 'bg-red-100'
      }`}>
        <div className="flex items-center gap-3">
          {correct ? (
            <CheckCircleIcon className="w-8 h-8 text-green-600" />
          ) : (
            <XCircleIcon className="w-8 h-8 text-red-600" />
          )}
          <div>
            <p className={`text-lg font-bold ${correct ? 'text-green-700' : 'text-red-700'}`}>
              {correct ? 'Chính xác!' : 'Chưa chính xác'}
            </p>
            <p className="text-sm text-gray-600">
              Câu hỏi #{questionId}
            </p>
          </div>
        </div>
        <div className="text-right">
          <p className={`text-2xl font-bold ${correct ? 'text-green-600' : 'text-red-600'}`}>
            {pointsEarned ?? 0}/{maxPoints ?? 0}
          </p>
          <p className="text-sm text-gray-600">điểm</p>
        </div>
      </div>

      {/* Question Content */}
      {questionContent && (
        <div className="bg-gray-50 rounded-lg p-4 border border-gray-200">
          <h4 className="text-sm font-medium text-gray-500 mb-2">Câu hỏi</h4>
          <p className="text-gray-800 whitespace-pre-wrap">{decodeHtmlEntities(questionContent)}</p>
        </div>
      )}


      {/* Options with Feedback */}
      <div className="space-y-3">
        <h4 className="text-sm font-medium text-gray-500">Các đáp án</h4>
        {allOptions.map((option, index) => {
          const status = getOptionStatus(option);
          const isSelected = option.isSelected || option.selected;
          const isCorrect = option.isCorrect || option.correct;
          
          return (
            <div 
              key={option.optionId || index}
              className={`rounded-lg p-4 border-2 transition-all ${getOptionStyles(status)}`}
            >
              <div className="flex items-start gap-3">
                {/* Option Letter */}
                <span className={`flex-shrink-0 w-8 h-8 flex items-center justify-center rounded-full font-semibold text-sm ${
                  status === 'correct-selected' ? 'bg-green-200 text-green-800' :
                  status === 'incorrect-selected' ? 'bg-red-200 text-red-800' :
                  status === 'correct-missed' ? 'bg-yellow-200 text-yellow-800' :
                  'bg-gray-200 text-gray-700'
                }`}>
                  {getOptionLetter(option.order ?? index)}
                </span>

                {/* Option Content */}
                <div className="flex-1">
                  <p className="text-gray-800 font-medium">{decodeHtmlEntities(option.content)}</p>
                  
                  {/* Status Labels */}
                  <div className="flex flex-wrap gap-2 mt-2">
                    {isSelected && (
                      <span className={`text-xs px-2 py-1 rounded-full ${
                        isCorrect ? 'bg-green-200 text-green-800' : 'bg-red-200 text-red-800'
                      }`}>
                        Bạn đã chọn
                      </span>
                    )}
                    {isCorrect && (
                      <span className="text-xs px-2 py-1 rounded-full bg-green-200 text-green-800">
                        Đáp án đúng
                      </span>
                    )}
                  </div>

                  {/* Option Explanation */}
                  {showExplanation && option.explanation && (
                    <div className={`mt-3 p-3 rounded-lg ${
                      isCorrect ? 'bg-green-50 border border-green-200' : 'bg-gray-100 border border-gray-200'
                    }`}>
                      <div className="flex items-start gap-2">
                        <InformationCircleIcon className={`w-4 h-4 flex-shrink-0 mt-0.5 ${
                          isCorrect ? 'text-green-600' : 'text-gray-500'
                        }`} />
                        <p className={`text-sm ${isCorrect ? 'text-green-800' : 'text-gray-700'}`}>
                          {option.explanation}
                        </p>
                      </div>
                    </div>
                  )}

                  {/* Option Image */}
                  {option.imageUrl && (
                    <div className="mt-3">
                      <img 
                        src={option.imageUrl} 
                        alt={`Option ${getOptionLetter(option.order ?? index)}`}
                        className="max-h-32 rounded border border-gray-200"
                      />
                    </div>
                  )}
                </div>

                {/* Status Icon */}
                <div className="flex-shrink-0">
                  {getOptionIcon(status)}
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* Detailed Explanation */}
      {showExplanation && (correctExplanation || imageUrl || formulas || examples) && (
        <div className="border-t border-gray-200 pt-6">
          <h4 className="text-sm font-medium text-gray-500 mb-4">Giải thích chi tiết</h4>
          <DetailedExplanation
            correctExplanation={correctExplanation}
            examples={examples}
            formulas={formulas}
            imageUrl={imageUrl}
          />
        </div>
      )}
    </div>
  );
};

export default MCQFeedback;
