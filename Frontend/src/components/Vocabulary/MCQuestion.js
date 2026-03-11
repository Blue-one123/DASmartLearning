import React, { useState, useEffect } from 'react';
import { CheckCircleIcon, XCircleIcon } from '@heroicons/react/24/solid';
import { SpeakerWaveIcon } from '@heroicons/react/24/outline';

const MCQuestion = ({ question, onAnswer }) => {
  const [selectedOption, setSelectedOption] = useState(null);
  const [showFeedback, setShowFeedback] = useState(false);
  const [isCorrect, setIsCorrect] = useState(false);

  // Reset state when question changes
  useEffect(() => {
    setSelectedOption(null);
    setShowFeedback(false);
    setIsCorrect(false);
  }, [question.id]);

  const handleOptionSelect = (option) => {
    if (showFeedback) return; // Prevent changing answer after submission
    
    setSelectedOption(option);
    setShowFeedback(true);
    
    // Check if answer is correct
    const correct = option.isCorrect || option.value === question.vocabulary.word;
    setIsCorrect(correct);
    
    // Wait a bit for feedback, then submit
    setTimeout(() => {
      onAnswer(option.value);
    }, 1500);
  };

  const getQuestionText = () => {
    if (question.type === 'MC_MEANING') {
      return `Nghĩa của từ "${question.vocabulary.word}" là gì?`;
    } else if (question.type === 'VI_TO_EN') {
      return `Từ tiếng Anh nào có nghĩa là "${question.vocabulary.meaningVi}"?`;
    } else if (question.type === 'NEGATIVE_RECOGNITION') {
      return `Từ nào KHÔNG có nghĩa là "${question.vocabulary.meaningVi}"?`;
    }
    return 'Chọn đáp án đúng';
  };

  const getOptionLabel = (index) => {
    return String.fromCharCode(65 + index); // A, B, C, D
  };

  return (
    <div className="card">
      {/* Question Header */}
      <div className="mb-6">
        <div className="inline-block px-3 py-1 bg-purple-100 text-purple-700 rounded-full text-sm font-medium mb-4">
          {question.type === 'MC_MEANING' && 'Chọn nghĩa đúng'}
          {question.type === 'VI_TO_EN' && 'Nghĩa sang từ'}
          {question.type === 'NEGATIVE_RECOGNITION' && 'Chọn từ sai'}
        </div>
        
        <h2 className="text-2xl font-bold text-gray-900 mb-4">
          {getQuestionText()}
        </h2>

        {/* Show word for MC_MEANING */}
        {question.type === 'MC_MEANING' && (
          <div className="flex items-center justify-center space-x-4 p-6 bg-blue-50 rounded-lg">
            <div className="text-4xl font-bold text-blue-900">
              {question.vocabulary.word}
            </div>
            {question.vocabulary.phonetic && (
              <div className="text-lg text-gray-600 italic">
                /{question.vocabulary.phonetic}/
              </div>
            )}
            {question.vocabulary.audioUrl && (
              <button
                onClick={() => {
                  const audio = new Audio(question.vocabulary.audioUrl);
                  audio.play();
                }}
                className="p-2 bg-blue-500 text-white rounded-full hover:bg-blue-600 transition-colors"
              >
                <SpeakerWaveIcon className="w-5 h-5" />
              </button>
            )}
          </div>
        )}
      </div>

      {/* Options */}
      <div className="space-y-3">
        {question.options && question.options.map((option, index) => {
          const isSelected = selectedOption?.value === option.value;
          const isCorrectOption = option.isCorrect || option.value === question.vocabulary.word;
          
          let optionClass = 'border-2 border-gray-200 hover:border-primary-300 hover:bg-gray-50';
          
          if (showFeedback) {
            if (isSelected) {
              optionClass = isCorrect
                ? 'border-2 border-green-500 bg-green-50'
                : 'border-2 border-red-500 bg-red-50';
            } else if (isCorrectOption && !isCorrect) {
              optionClass = 'border-2 border-green-500 bg-green-50';
            }
          }

          return (
            <button
              key={index}
              onClick={() => handleOptionSelect(option)}
              disabled={showFeedback}
              className={`w-full p-4 rounded-lg text-left transition-all ${optionClass} ${
                showFeedback ? 'cursor-not-allowed' : 'cursor-pointer'
              }`}
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center space-x-4 flex-1">
                  <div className={`w-8 h-8 rounded-full flex items-center justify-center font-bold ${
                    showFeedback && isSelected
                      ? isCorrect
                        ? 'bg-green-500 text-white'
                        : 'bg-red-500 text-white'
                      : 'bg-gray-200 text-gray-700'
                  }`}>
                    {getOptionLabel(index)}
                  </div>
                  <div className="text-lg text-gray-900">
                    {option.value}
                  </div>
                </div>
                
                {showFeedback && (
                  <div>
                    {isSelected && isCorrect && (
                      <CheckCircleIcon className="w-6 h-6 text-green-600" />
                    )}
                    {isSelected && !isCorrect && (
                      <XCircleIcon className="w-6 h-6 text-red-600" />
                    )}
                    {!isSelected && isCorrectOption && !isCorrect && (
                      <CheckCircleIcon className="w-6 h-6 text-green-600" />
                    )}
                  </div>
                )}
              </div>
            </button>
          );
        })}
      </div>

      {/* Feedback */}
      {showFeedback && (
        <div className={`mt-6 p-4 rounded-lg ${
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
                {isCorrect ? 'Chính xác! 🎉' : 'Chưa đúng'}
              </div>
              {!isCorrect && (
                <div className="text-sm text-gray-700">
                  Đáp án đúng: <span className="font-semibold">
                    {question.type === 'MC_MEANING' 
                      ? question.vocabulary.meaningVi 
                      : question.vocabulary.word}
                  </span>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default MCQuestion;
