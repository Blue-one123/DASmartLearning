import React from 'react';
import { 
  TrophyIcon, 
  CheckCircleIcon, 
  XCircleIcon,
  ClockIcon,
  FireIcon,
} from '@heroicons/react/24/solid';
import { ArrowRightIcon } from '@heroicons/react/24/outline';

const SessionSummary = ({ result, onContinue, onFinish, onReviewMore, sessionId }) => {
  if (!result) return null;

  const scorePercentage = (result.correctAnswers / result.totalQuestions) * 100;
  
  const getScoreColor = () => {
    if (scorePercentage >= 80) return 'text-green-600';
    if (scorePercentage >= 60) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getScoreBgColor = () => {
    if (scorePercentage >= 80) return 'from-green-400 to-green-600';
    if (scorePercentage >= 60) return 'from-yellow-400 to-yellow-600';
    return 'from-red-400 to-red-600';
  };

  const getScoreMessage = () => {
    if (scorePercentage >= 80) return 'Xuất sắc! 🎉';
    if (scorePercentage >= 60) return 'Tốt lắm! 👍';
    return 'Cố gắng lên! 💪';
  };

  const getScoreEmoji = () => {
    if (scorePercentage >= 80) return '🏆';
    if (scorePercentage >= 60) return '⭐';
    return '📚';
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      {/* Header */}
      <div className={`card bg-gradient-to-r ${getScoreBgColor()} text-white`}>
        <div className="text-center">
          <div className="text-6xl mb-4">{getScoreEmoji()}</div>
          <h1 className="text-3xl font-bold mb-2">
            {getScoreMessage()}
          </h1>
          <p className="text-white opacity-90">
            Bạn đã hoàn thành phiên ôn tập
          </p>
        </div>
      </div>

      {/* Score Card */}
      <div className="card">
        <div className="text-center mb-6">
          <div className={`text-6xl font-bold mb-2 ${getScoreColor()}`}>
            {result.score?.toFixed(1) || scorePercentage.toFixed(1)}%
          </div>
          <div className="text-gray-600">Điểm số của bạn</div>
        </div>

        {/* Stats Grid */}
        <div className="grid grid-cols-3 gap-4 mb-6">
          <div className="text-center p-4 bg-blue-50 rounded-lg">
            <div className="text-2xl font-bold text-blue-600">
              {result.totalQuestions}
            </div>
            <div className="text-sm text-gray-600 mt-1">Tổng câu</div>
          </div>
          <div className="text-center p-4 bg-green-50 rounded-lg">
            <div className="text-2xl font-bold text-green-600">
              {result.correctAnswers}
            </div>
            <div className="text-sm text-gray-600 mt-1">Đúng</div>
          </div>
          <div className="text-center p-4 bg-red-50 rounded-lg">
            <div className="text-2xl font-bold text-red-600">
              {result.wrongAnswers}
            </div>
            <div className="text-sm text-gray-600 mt-1">Sai</div>
          </div>
        </div>

        {/* Progress Bar */}
        <div className="mb-4">
          <div className="flex items-center justify-between text-sm text-gray-600 mb-2">
            <span>Tỷ lệ chính xác</span>
            <span>{scorePercentage.toFixed(1)}%</span>
          </div>
          <div className="w-full bg-gray-200 rounded-full h-3">
            <div
              className={`bg-gradient-to-r ${getScoreBgColor()} h-3 rounded-full transition-all duration-500`}
              style={{ width: `${scorePercentage}%` }}
            ></div>
          </div>
        </div>
      </div>

      {/* Question Results */}
      {result.questionResults && result.questionResults.length > 0 && (
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Chi tiết câu trả lời
          </h3>
          <div className="space-y-3 max-h-96 overflow-y-auto">
            {result.questionResults.map((question, index) => (
              <div
                key={index}
                className={`p-4 rounded-lg border-2 ${
                  question.isCorrect
                    ? 'bg-green-50 border-green-200'
                    : 'bg-red-50 border-red-200'
                }`}
              >
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <div className="flex items-center space-x-2 mb-2">
                      {question.isCorrect ? (
                        <CheckCircleIcon className="w-5 h-5 text-green-600" />
                      ) : (
                        <XCircleIcon className="w-5 h-5 text-red-600" />
                      )}
                      <span className="font-semibold text-gray-900">
                        Câu {index + 1}: {question.word}
                      </span>
                    </div>
                    <div className="text-sm text-gray-700 ml-7">
                      <div>Nghĩa: {question.meaning}</div>
                      {!question.isCorrect && question.userAnswer && (
                        <div className="mt-1 text-red-700">
                          Câu trả lời của bạn: {question.userAnswer}
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Next Review Info */}
      {result.nextReviewInfo && (
        <div className="card bg-purple-50 border-purple-200">
          <div className="flex items-start space-x-3">
            <ClockIcon className="w-6 h-6 text-purple-600 flex-shrink-0 mt-1" />
            <div>
              <h4 className="font-semibold text-gray-900 mb-1">
                Lịch ôn tập tiếp theo
              </h4>
              <p className="text-sm text-gray-700">
                {result.nextReviewInfo.wordsToReview > 0 ? (
                  <>
                    Bạn có <span className="font-semibold">{result.nextReviewInfo.wordsToReview} từ</span> cần 
                    ôn tập vào <span className="font-semibold">{result.nextReviewInfo.nextReviewDate}</span>
                  </>
                ) : (
                  'Tuyệt vời! Bạn không có từ nào cần ôn tập trong thời gian tới.'
                )}
              </p>
            </div>
          </div>
        </div>
      )}

      {/* Streak Info */}
      <div className="card bg-gradient-to-r from-orange-50 to-yellow-50 border-orange-200">
        <div className="flex items-center justify-between">
          <div className="flex items-center space-x-3">
            <FireIcon className="w-8 h-8 text-orange-500" />
            <div>
              <div className="font-semibold text-gray-900">Chuỗi ngày học</div>
              <div className="text-sm text-gray-600">Tiếp tục phát huy!</div>
            </div>
          </div>
          <div className="text-3xl font-bold text-orange-600">
            {result.streak || 0} 🔥
          </div>
        </div>
      </div>

      {/* Action Buttons */}
      <div className="space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <button
            onClick={onContinue}
            className="btn-primary py-4 text-lg flex items-center justify-center space-x-2"
          >
            <span>Tự đánh giá</span>
            <ArrowRightIcon className="w-5 h-5" />
          </button>
          <button
            onClick={onFinish}
            className="btn-outline py-4 text-lg"
          >
            Hoàn thành
          </button>
        </div>
        
        {/* Review More Button */}
        {onReviewMore && sessionId && (
          <button
            onClick={() => onReviewMore(sessionId)}
            className="w-full btn-secondary py-4 text-lg flex items-center justify-center space-x-2 bg-gradient-to-r from-purple-500 to-pink-500 text-white hover:from-purple-600 hover:to-pink-600"
          >
            <FireIcon className="w-5 h-5" />
            <span>Ôn thêm</span>
          </button>
        )}
      </div>

      {/* Motivational Message */}
      <div className="card bg-blue-50 border-blue-200">
        <div className="flex items-start space-x-3">
          <TrophyIcon className="w-6 h-6 text-blue-600 flex-shrink-0 mt-1" />
          <div>
            <h4 className="font-semibold text-gray-900 mb-1">
              Tiếp tục phát huy! 💪
            </h4>
            <p className="text-sm text-gray-700">
              {scorePercentage >= 80 
                ? 'Bạn đang làm rất tốt! Hãy tiếp tục duy trì phong độ này.'
                : scorePercentage >= 60
                ? 'Bạn đang tiến bộ! Hãy ôn tập thêm để cải thiện điểm số.'
                : 'Đừng nản lòng! Mỗi lần ôn tập đều giúp bạn tiến bộ hơn.'}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SessionSummary;
