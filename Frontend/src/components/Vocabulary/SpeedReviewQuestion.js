import React, { useState, useEffect } from 'react';
import { CheckCircleIcon, XCircleIcon } from '@heroicons/react/24/solid';
import { ClockIcon } from '@heroicons/react/24/outline';

const SpeedReviewQuestion = ({ question, onAnswer }) => {
  const [timeLeft, setTimeLeft] = useState(question.maxTime || 5);
  const [selectedAnswer, setSelectedAnswer] = useState(null);
  const [showFeedback, setShowFeedback] = useState(false);
  const [isCorrect, setIsCorrect] = useState(false);

  useEffect(() => {
    if (timeLeft > 0 && !showFeedback) {
      const timer = setTimeout(() => {
        setTimeLeft(timeLeft - 1);
      }, 1000);
      return () => clearTimeout(timer);
    } else if (timeLeft === 0 && !showFeedback) {
      // Time's up - auto submit as wrong
      handleAnswer(false);
    }
  }, [timeLeft, showFeedback]);

  const handleAnswer = (answer) => {
    if (showFeedback) return;
    
    setSelectedAnswer(answer);
    
    // Check if answer is correct
    // For speed review, we show word and meaning, user says if it's correct match
    const correct = answer === true; // Assuming the pair shown is always correct
    setIsCorrect(correct);
    setShowFeedback(true);
    
    // Submit answer
    setTimeout(() => {
      onAnswer(answer ? 'true' : 'false');
    }, 1000);
  };

  const getTimeColor = () => {
    if (timeLeft > 3) return 'text-green-600';
    if (timeLeft > 1) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getTimeBarColor = () => {
    if (timeLeft > 3) return 'bg-green-500';
    if (timeLeft > 1) return 'bg-yellow-500';
    return 'bg-red-500';
  };

  const timePercentage = ((timeLeft / (question.maxTime || 5)) * 100);

  return (
    <div className="card">
      {/* Question Header */}
      <div className="mb-6">
        <div className="inline-block px-3 py-1 bg-orange-100 text-orange-700 rounded-full text-sm font-medium mb-4">
          Ôn tập nhanh
        </div>
        
        <h2 className="text-2xl font-bold text-gray-900 mb-4">
          Từ này có nghĩa đúng không?
        </h2>
      </div>

      {/* Timer */}
      <div className="mb-6">
        <div className="flex items-center justify-between text-sm text-gray-600 mb-2">
          <span className="flex items-center">
            <ClockIcon className="w-4 h-4 mr-1" />
            Thời gian còn lại
          </span>
          <span className={`font-bold text-lg ${getTimeColor()}`}>
            {timeLeft}s
          </span>
        </div>
        <div className="w-full bg-gray-200 rounded-full h-2">
          <div
            className={`h-2 rounded-full transition-all duration-1000 ${getTimeBarColor()}`}
            style={{ width: `${timePercentage}%` }}
          ></div>
        </div>
      </div>

      {/* Word Display */}
      <div className="mb-8 p-8 bg-gradient-to-br from-blue-50 to-purple-50 rounded-lg">
        <div className="text-center space-y-4">
          <div className="text-4xl font-bold text-gray-900">
            {question.vocabulary.word}
          </div>
          {question.vocabulary.phonetic && (
            <div className="text-lg text-gray-600 italic">
              /{question.vocabulary.phonetic}/
            </div>
          )}
          <div className="pt-4 border-t border-gray-300">
            <div className="text-sm text-gray-500 mb-1">Nghĩa</div>
            <div className="text-2xl font-semibold text-gray-900">
              {question.vocabulary.meaningVi}
            </div>
          </div>
        </div>
      </div>

      {/* Answer Buttons */}
      {!showFeedback ? (
        <div className="grid grid-cols-2 gap-4">
          <button
            onClick={() => handleAnswer(true)}
            className="py-6 px-8 bg-green-500 hover:bg-green-600 text-white rounded-lg font-bold text-xl transition-all hover:scale-105 shadow-lg"
          >
            ✓ Đúng
          </button>
          <button
            onClick={() => handleAnswer(false)}
            className="py-6 px-8 bg-red-500 hover:bg-red-600 text-white rounded-lg font-bold text-xl transition-all hover:scale-105 shadow-lg"
          >
            ✗ Sai
          </button>
        </div>
      ) : (
        /* Feedback */
        <div className={`p-4 rounded-lg ${
          isCorrect ? 'bg-green-50 border border-green-200' : 'bg-red-50 border border-red-200'
        }`}>
          <div className="flex items-center justify-center space-x-3">
            {isCorrect ? (
              <>
                <CheckCircleIcon className="w-8 h-8 text-green-600" />
                <span className="text-xl font-semibold text-green-900">
                  Chính xác! 🎉
                </span>
              </>
            ) : (
              <>
                <XCircleIcon className="w-8 h-8 text-red-600" />
                <span className="text-xl font-semibold text-red-900">
                  {timeLeft === 0 ? 'Hết giờ!' : 'Chưa đúng'}
                </span>
              </>
            )}
          </div>
        </div>
      )}

      {/* Instructions */}
      {!showFeedback && (
        <div className="mt-6 text-center text-sm text-gray-500">
          Trả lời nhanh trước khi hết giờ!
        </div>
      )}
    </div>
  );
};

export default SpeedReviewQuestion;
