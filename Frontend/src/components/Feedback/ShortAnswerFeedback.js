import { 
  CheckCircleIcon, 
  XCircleIcon,
  CheckIcon,
  XMarkIcon
} from '@heroicons/react/24/solid';
import AnswerComparison from './AnswerComparison';
import DetailedExplanation from './DetailedExplanation';
import { decodeHtmlEntities } from '../../utils/htmlUtils';

/**
 * ShortAnswerFeedback - Component hiển thị giải thích cho câu tự luận
 * Requirements: 7.2, 7.3
 * Validates:
 *   - Property 31: Cung cấp giải thích sau khi chấm
 *   - Property 32: Cấu trúc giải thích tự luận
 *   - Property 34: Tính điểm dựa trên key points
 */
const ShortAnswerFeedback = ({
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
    studentAnswer,
    modelAnswer,
    pointsEarned,
    maxPoints,
    matchPercentage,
    keyPointsFeedback = [],
    totalKeyPoints,
    matchedKeyPointsCount,
    correctExplanation,
    reasoningSteps,
    examples,
    formulas,
    imageUrl,
    scoringRubric
  } = feedback;

  const isCorrect = pointsEarned === maxPoints;
  const isPartiallyCorrect = pointsEarned > 0 && pointsEarned < maxPoints;

  // Get score color based on percentage
  const getScoreColor = () => {
    const percentage = (pointsEarned / maxPoints) * 100;
    if (percentage >= 80) return 'text-green-600';
    if (percentage >= 50) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getScoreBgColor = () => {
    const percentage = (pointsEarned / maxPoints) * 100;
    if (percentage >= 80) return 'bg-green-100';
    if (percentage >= 50) return 'bg-yellow-100';
    return 'bg-red-100';
  };

  const getStatusText = () => {
    if (isCorrect) return 'Xuất sắc!';
    if (isPartiallyCorrect) return 'Đúng một phần';
    return 'Chưa đạt';
  };

  const getStatusIcon = () => {
    if (isCorrect) return <CheckCircleIcon className="w-8 h-8 text-green-600" />;
    if (isPartiallyCorrect) return <CheckCircleIcon className="w-8 h-8 text-yellow-600" />;
    return <XCircleIcon className="w-8 h-8 text-red-600" />;
  };

  return (
    <div className={`space-y-6 ${className}`}>
      {/* Score Header */}
      <div className={`flex items-center justify-between p-4 rounded-lg ${getScoreBgColor()}`}>
        <div className="flex items-center gap-3">
          {getStatusIcon()}
          <div>
            <p className={`text-lg font-bold ${getScoreColor()}`}>
              {getStatusText()}
            </p>
            <p className="text-sm text-gray-600">
              Câu hỏi #{questionId}
            </p>
          </div>
        </div>
        <div className="text-right">
          <p className={`text-2xl font-bold ${getScoreColor()}`}>
            {pointsEarned ?? 0}/{maxPoints ?? 0}
          </p>
          <p className="text-sm text-gray-600">điểm</p>
          {matchPercentage !== undefined && matchPercentage !== null && (
            <p className={`text-xs ${getScoreColor()}`}>
              Độ khớp: {Math.round(matchPercentage)}%
            </p>
          )}
        </div>
      </div>

      {/* Question Content */}
      {questionContent && (
        <div className="bg-gray-50 rounded-lg p-4 border border-gray-200">
          <h4 className="text-sm font-medium text-gray-500 mb-2">Câu hỏi</h4>
          <p className="text-gray-800 whitespace-pre-wrap">{decodeHtmlEntities(questionContent)}</p>
        </div>
      )}

      {/* Answer Comparison */}
      <AnswerComparison
        studentAnswer={studentAnswer}
        correctAnswer={modelAnswer}
        isCorrect={isCorrect}
        pointsEarned={pointsEarned}
        maxPoints={maxPoints}
        matchPercentage={matchPercentage}
        type="text"
      />


      {/* Key Points Analysis */}
      {keyPointsFeedback && keyPointsFeedback.length > 0 && (
        <div className="bg-white rounded-lg border border-gray-200 overflow-hidden">
          <div className="bg-gray-50 px-4 py-3 border-b border-gray-200">
            <div className="flex items-center justify-between">
              <h4 className="text-sm font-semibold text-gray-700">
                Phân tích các ý chính
              </h4>
              <span className={`text-sm font-medium ${
                matchedKeyPointsCount === totalKeyPoints ? 'text-green-600' :
                matchedKeyPointsCount > 0 ? 'text-yellow-600' : 'text-red-600'
              }`}>
                {matchedKeyPointsCount ?? 0}/{totalKeyPoints ?? keyPointsFeedback.length} ý đạt
              </span>
            </div>
          </div>
          
          <div className="divide-y divide-gray-100">
            {keyPointsFeedback.map((keyPoint, index) => {
              const isMatched = keyPoint.matched || keyPoint.isMatched;
              const matchScore = keyPoint.matchScore ?? 0;
              
              return (
                <div 
                  key={index}
                  className={`p-4 ${isMatched ? 'bg-green-50' : 'bg-red-50'}`}
                >
                  <div className="flex items-start gap-3">
                    {/* Status Icon */}
                    <div className={`flex-shrink-0 w-6 h-6 rounded-full flex items-center justify-center ${
                      isMatched ? 'bg-green-200' : 'bg-red-200'
                    }`}>
                      {isMatched ? (
                        <CheckIcon className="w-4 h-4 text-green-700" />
                      ) : (
                        <XMarkIcon className="w-4 h-4 text-red-700" />
                      )}
                    </div>

                    {/* Key Point Content */}
                    <div className="flex-1">
                      <p className={`font-medium ${isMatched ? 'text-green-800' : 'text-red-800'}`}>
                        {decodeHtmlEntities(keyPoint.keyPointContent || keyPoint.content)}
                      </p>
                      
                      {/* Match Score */}
                      {matchScore > 0 && (
                        <div className="mt-2">
                          <div className="flex items-center gap-2">
                            <div className="flex-1 h-2 bg-gray-200 rounded-full overflow-hidden">
                              <div 
                                className={`h-full rounded-full ${
                                  matchScore >= 0.8 ? 'bg-green-500' :
                                  matchScore >= 0.5 ? 'bg-yellow-500' : 'bg-red-500'
                                }`}
                                style={{ width: `${matchScore * 100}%` }}
                              />
                            </div>
                            <span className="text-xs text-gray-600">
                              {Math.round(matchScore * 100)}%
                            </span>
                          </div>
                        </div>
                      )}

                      {/* Matched Keywords */}
                      {keyPoint.matchedKeywords && keyPoint.matchedKeywords.length > 0 && (
                        <div className="mt-2">
                          <span className="text-xs text-gray-500">Từ khóa khớp: </span>
                          <div className="flex flex-wrap gap-1 mt-1">
                            {keyPoint.matchedKeywords.map((keyword, idx) => (
                              <span 
                                key={idx}
                                className="text-xs px-2 py-0.5 rounded-full bg-green-200 text-green-800"
                              >
                                {keyword}
                              </span>
                            ))}
                          </div>
                        </div>
                      )}

                      {/* Unmatched Keywords */}
                      {keyPoint.unmatchedKeywords && keyPoint.unmatchedKeywords.length > 0 && (
                        <div className="mt-2">
                          <span className="text-xs text-gray-500">Từ khóa thiếu: </span>
                          <div className="flex flex-wrap gap-1 mt-1">
                            {keyPoint.unmatchedKeywords.map((keyword, idx) => (
                              <span 
                                key={idx}
                                className="text-xs px-2 py-0.5 rounded-full bg-red-200 text-red-800"
                              >
                                {keyword}
                              </span>
                            ))}
                          </div>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}

      {/* Detailed Explanation */}
      {showExplanation && (correctExplanation || reasoningSteps || examples || formulas || imageUrl || scoringRubric) && (
        <div className="border-t border-gray-200 pt-6">
          <h4 className="text-sm font-medium text-gray-500 mb-4">Giải thích chi tiết</h4>
          <DetailedExplanation
            correctExplanation={correctExplanation}
            reasoningSteps={reasoningSteps}
            examples={examples}
            formulas={formulas}
            imageUrl={imageUrl}
            scoringRubric={scoringRubric}
          />
        </div>
      )}
    </div>
  );
};

export default ShortAnswerFeedback;
