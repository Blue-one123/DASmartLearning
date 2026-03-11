import React, { useState } from 'react';
import { CheckCircleIcon, XCircleIcon } from '@heroicons/react/24/solid';
import { ArrowRightIcon } from '@heroicons/react/24/outline';

const MatchingQuestion = ({ question, onAnswer }) => {
  const [selectedLeft, setSelectedLeft] = useState(null);
  const [selectedRight, setSelectedRight] = useState(null);
  const [matches, setMatches] = useState([]);
  const [showFeedback, setShowFeedback] = useState(false);
  const [isCorrect, setIsCorrect] = useState(false);

  const handleLeftClick = (item) => {
    if (showFeedback) return;
    if (matches.some(m => m.left === item.id)) return; // Already matched
    setSelectedLeft(item);
  };

  const handleRightClick = (item) => {
    if (showFeedback) return;
    if (matches.some(m => m.right === item.id)) return; // Already matched
    
    if (selectedLeft) {
      // Create a match
      const newMatches = [...matches, { left: selectedLeft.id, right: item.id }];
      setMatches(newMatches);
      setSelectedLeft(null);
      
      // Check if all pairs are matched
      if (newMatches.length === question.pairs.length) {
        checkAnswers(newMatches);
      }
    } else {
      setSelectedRight(item);
    }
  };

  const checkAnswers = (finalMatches) => {
    // Check if all matches are correct
    const allCorrect = finalMatches.every(match => {
      const pair = question.pairs.find(p => p.leftId === match.left);
      return pair && pair.rightId === match.right;
    });
    
    setIsCorrect(allCorrect);
    setShowFeedback(true);
    
    // Submit answer
    setTimeout(() => {
      onAnswer(JSON.stringify(finalMatches));
    }, 2000);
  };

  const isMatched = (id, side) => {
    return matches.some(m => side === 'left' ? m.left === id : m.right === id);
  };

  const getMatchedPair = (id, side) => {
    return matches.find(m => side === 'left' ? m.left === id : m.right === id);
  };

  const isCorrectMatch = (leftId, rightId) => {
    const pair = question.pairs.find(p => p.leftId === leftId);
    return pair && pair.rightId === rightId;
  };

  return (
    <div className="card">
      {/* Question Header */}
      <div className="mb-6">
        <div className="inline-block px-3 py-1 bg-green-100 text-green-700 rounded-full text-sm font-medium mb-4">
          Ghép cặp
        </div>
        
        <h2 className="text-2xl font-bold text-gray-900 mb-2">
          Ghép từ với nghĩa tương ứng
        </h2>
        <p className="text-gray-600">
          Nhấn vào một từ bên trái, sau đó nhấn vào nghĩa tương ứng bên phải
        </p>
      </div>

      {/* Matching Grid */}
      <div className="grid grid-cols-2 gap-4 mb-6">
        {/* Left Column */}
        <div className="space-y-2">
          <div className="text-sm font-medium text-gray-600 mb-3">Từ tiếng Anh</div>
          {question.leftColumn && question.leftColumn.map((item) => {
            const matched = isMatched(item.id, 'left');
            const selected = selectedLeft?.id === item.id;
            const matchedPair = getMatchedPair(item.id, 'left');
            const correct = showFeedback && matchedPair && isCorrectMatch(item.id, matchedPair.right);
            
            return (
              <button
                key={item.id}
                onClick={() => handleLeftClick(item)}
                disabled={matched || showFeedback}
                className={`w-full p-4 rounded-lg text-left transition-all ${
                  matched
                    ? showFeedback
                      ? correct
                        ? 'bg-green-50 border-2 border-green-500'
                        : 'bg-red-50 border-2 border-red-500'
                      : 'bg-gray-100 border-2 border-gray-300'
                    : selected
                    ? 'bg-primary-100 border-2 border-primary-500 shadow-md'
                    : 'bg-white border-2 border-gray-200 hover:border-primary-300 hover:shadow-sm'
                } ${matched || showFeedback ? 'cursor-not-allowed' : 'cursor-pointer'}`}
              >
                <div className="flex items-center justify-between">
                  <span className="font-medium text-gray-900">{item.value}</span>
                  {matched && showFeedback && (
                    correct ? (
                      <CheckCircleIcon className="w-5 h-5 text-green-600" />
                    ) : (
                      <XCircleIcon className="w-5 h-5 text-red-600" />
                    )
                  )}
                  {selected && !matched && (
                    <ArrowRightIcon className="w-5 h-5 text-primary-600 animate-pulse" />
                  )}
                </div>
              </button>
            );
          })}
        </div>

        {/* Right Column */}
        <div className="space-y-2">
          <div className="text-sm font-medium text-gray-600 mb-3">Nghĩa tiếng Việt</div>
          {question.rightColumn && question.rightColumn.map((item) => {
            const matched = isMatched(item.id, 'right');
            const selected = selectedRight?.id === item.id;
            const matchedPair = getMatchedPair(item.id, 'right');
            const correct = showFeedback && matchedPair && isCorrectMatch(matchedPair.left, item.id);
            
            return (
              <button
                key={item.id}
                onClick={() => handleRightClick(item)}
                disabled={matched || showFeedback}
                className={`w-full p-4 rounded-lg text-left transition-all ${
                  matched
                    ? showFeedback
                      ? correct
                        ? 'bg-green-50 border-2 border-green-500'
                        : 'bg-red-50 border-2 border-red-500'
                      : 'bg-gray-100 border-2 border-gray-300'
                    : selected
                    ? 'bg-primary-100 border-2 border-primary-500 shadow-md'
                    : 'bg-white border-2 border-gray-200 hover:border-primary-300 hover:shadow-sm'
                } ${matched || showFeedback ? 'cursor-not-allowed' : 'cursor-pointer'}`}
              >
                <div className="flex items-center justify-between">
                  <span className="text-gray-900">{item.value}</span>
                  {matched && showFeedback && (
                    correct ? (
                      <CheckCircleIcon className="w-5 h-5 text-green-600" />
                    ) : (
                      <XCircleIcon className="w-5 h-5 text-red-600" />
                    )
                  )}
                </div>
              </button>
            );
          })}
        </div>
      </div>

      {/* Progress */}
      {!showFeedback && (
        <div className="text-center text-sm text-gray-600">
          Đã ghép: {matches.length} / {question.pairs?.length || 0}
        </div>
      )}

      {/* Feedback */}
      {showFeedback && (
        <div className={`p-4 rounded-lg ${
          isCorrect ? 'bg-green-50 border border-green-200' : 'bg-red-50 border border-red-200'
        }`}>
          <div className="flex items-start space-x-3">
            {isCorrect ? (
              <CheckCircleIcon className="w-6 h-6 text-green-600 flex-shrink-0 mt-0.5" />
            ) : (
              <XCircleIcon className="w-6 h-6 text-red-600 flex-shrink-0 mt-0.5" />
            )}
            <div>
              <div className={`font-semibold mb-1 ${
                isCorrect ? 'text-green-900' : 'text-red-900'
              }`}>
                {isCorrect ? 'Hoàn hảo! Tất cả đều đúng! 🎉' : 'Có một số cặp chưa đúng'}
              </div>
              {!isCorrect && (
                <div className="text-sm text-gray-700">
                  Hãy xem lại các cặp được đánh dấu đỏ
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default MatchingQuestion;
