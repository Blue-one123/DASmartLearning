import { 
  CheckCircleIcon, 
  XCircleIcon,
  ArrowRightIcon
} from '@heroicons/react/24/solid';

/**
 * AnswerComparison - Component so sánh câu trả lời với đáp án
 * Requirements: 6.2, 7.2
 * Validates:
 *   - Property 26: Hiển thị feedback cho câu trả lời sai
 *   - Property 31: Cung cấp giải thích sau khi chấm
 */
const AnswerComparison = ({
  studentAnswer,
  correctAnswer,
  isCorrect,
  pointsEarned,
  maxPoints,
  matchPercentage,
  type = 'text', // 'text' | 'mcq'
  className = ''
}) => {
  const getScoreColor = () => {
    if (isCorrect) return 'text-green-600';
    if (pointsEarned > 0) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getScoreBgColor = () => {
    if (isCorrect) return 'bg-green-100';
    if (pointsEarned > 0) return 'bg-yellow-100';
    return 'bg-red-100';
  };

  const getPercentageColor = () => {
    if (matchPercentage >= 80) return 'text-green-600';
    if (matchPercentage >= 50) return 'text-yellow-600';
    return 'text-red-600';
  };

  return (
    <div className={`space-y-4 ${className}`}>
      {/* Score Summary */}
      <div className={`flex items-center justify-between p-4 rounded-lg ${getScoreBgColor()}`}>
        <div className="flex items-center gap-3">
          {isCorrect ? (
            <CheckCircleIcon className="w-8 h-8 text-green-600" />
          ) : (
            <XCircleIcon className="w-8 h-8 text-red-600" />
          )}
          <div>
            <p className={`text-lg font-bold ${getScoreColor()}`}>
              {isCorrect ? 'Chính xác!' : 'Chưa chính xác'}
            </p>
            {matchPercentage !== undefined && matchPercentage !== null && (
              <p className={`text-sm ${getPercentageColor()}`}>
                Độ khớp: {Math.round(matchPercentage)}%
              </p>
            )}
          </div>
        </div>
        <div className="text-right">
          <p className={`text-2xl font-bold ${getScoreColor()}`}>
            {pointsEarned ?? 0}/{maxPoints ?? 0}
          </p>
          <p className="text-sm text-gray-600">điểm</p>
        </div>
      </div>

      {/* Answer Comparison */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {/* Student Answer */}
        <div className={`rounded-lg p-4 border-2 ${
          isCorrect ? 'border-green-300 bg-green-50' : 'border-red-300 bg-red-50'
        }`}>
          <div className="flex items-center gap-2 mb-2">
            {isCorrect ? (
              <CheckCircleIcon className="w-5 h-5 text-green-600" />
            ) : (
              <XCircleIcon className="w-5 h-5 text-red-600" />
            )}
            <h4 className={`text-sm font-semibold ${
              isCorrect ? 'text-green-800' : 'text-red-800'
            }`}>
              Câu trả lời của bạn
            </h4>
          </div>
          <div className={`p-3 rounded ${
            isCorrect ? 'bg-green-100' : 'bg-red-100'
          }`}>
            {studentAnswer ? (
              <p className={`whitespace-pre-wrap ${
                isCorrect ? 'text-green-900' : 'text-red-900'
              }`}>
                {studentAnswer}
              </p>
            ) : (
              <p className="text-gray-500 italic">Không có câu trả lời</p>
            )}
          </div>
        </div>

        {/* Correct Answer */}
        <div className="rounded-lg p-4 border-2 border-green-300 bg-green-50">
          <div className="flex items-center gap-2 mb-2">
            <CheckCircleIcon className="w-5 h-5 text-green-600" />
            <h4 className="text-sm font-semibold text-green-800">
              Đáp án đúng
            </h4>
          </div>
          <div className="p-3 rounded bg-green-100">
            {correctAnswer ? (
              <p className="text-green-900 whitespace-pre-wrap">
                {correctAnswer}
              </p>
            ) : (
              <p className="text-gray-500 italic">Không có đáp án</p>
            )}
          </div>
        </div>
      </div>

      {/* Arrow indicator for mobile */}
      <div className="flex md:hidden justify-center">
        <ArrowRightIcon className="w-6 h-6 text-gray-400 rotate-90" />
      </div>
    </div>
  );
};

export default AnswerComparison;
