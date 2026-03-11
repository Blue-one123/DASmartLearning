import React, { useState } from 'react';
import { CheckCircleIcon, QuestionMarkCircleIcon, XCircleIcon } from '@heroicons/react/24/solid';
import { useAuth } from '../../context/AuthContext';
import toast from 'react-hot-toast';
import reviewService from '../../services/reviewService';

const SelfAssessment = ({ sessionResult, onComplete }) => {
  const { user } = useAuth();
  const [currentIndex, setCurrentIndex] = useState(0);
  const [assessments, setAssessments] = useState([]);
  const [submitting, setSubmitting] = useState(false);

  const assessmentOptions = [
    {
      value: 'remembered',
      label: 'Đã nhớ',
      description: 'Tôi đã nhớ từ này rồi',
      icon: CheckCircleIcon,
      color: 'green',
      bgColor: 'bg-green-50',
      hoverColor: 'hover:bg-green-100',
      borderColor: 'border-green-500',
      textColor: 'text-green-700',
      iconColor: 'text-green-600',
    },
    {
      value: 'unsure',
      label: 'Chưa chắc',
      description: 'Cần ôn tập thêm',
      icon: QuestionMarkCircleIcon,
      color: 'yellow',
      bgColor: 'bg-yellow-50',
      hoverColor: 'hover:bg-yellow-100',
      borderColor: 'border-yellow-500',
      textColor: 'text-yellow-700',
      iconColor: 'text-yellow-600',
    },
    {
      value: 'forgot',
      label: 'Chưa nhớ',
      description: 'Tôi chưa nhớ từ này',
      icon: XCircleIcon,
      color: 'red',
      bgColor: 'bg-red-50',
      hoverColor: 'hover:bg-red-100',
      borderColor: 'border-red-500',
      textColor: 'text-red-700',
      iconColor: 'text-red-600',
    },
  ];

  const handleAssessment = async (assessment) => {
    const currentWord = sessionResult.questionResults[currentIndex];
    
    try {
      // Submit self-assessment
      await reviewService.selfAssess({
        vocabularyId: currentWord.vocabularyId,
        assessment: assessment,
      });
      
      setAssessments([...assessments, { vocabularyId: currentWord.vocabularyId, assessment }]);
      
      // Move to next word or complete
      if (currentIndex < sessionResult.questionResults.length - 1) {
        setCurrentIndex(currentIndex + 1);
      } else {
        // All assessments completed
        toast.success('Cảm ơn bạn đã đánh giá!');
        onComplete();
      }
    } catch (error) {
      console.error('Error submitting self-assessment:', error);
      toast.error('Không thể gửi đánh giá');
    }
  };

  if (!sessionResult || !sessionResult.questionResults || sessionResult.questionResults.length === 0) {
    return null;
  }

  const currentWord = sessionResult.questionResults[currentIndex];
  const progress = ((currentIndex + 1) / sessionResult.questionResults.length) * 100;

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      {/* Header */}
      <div className="card bg-gradient-to-r from-purple-500 to-pink-500 text-white">
        <div className="text-center">
          <h1 className="text-3xl font-bold mb-2">
            Tự đánh giá 🤔
          </h1>
          <p className="text-purple-100">
            Hãy cho chúng tôi biết bạn nhớ các từ này như thế nào
          </p>
        </div>
      </div>

      {/* Progress */}
      <div className="card">
        <div className="flex items-center justify-between text-sm text-gray-600 mb-2">
          <span>Tiến độ đánh giá</span>
          <span>{currentIndex + 1} / {sessionResult.questionResults.length}</span>
        </div>
        <div className="w-full bg-gray-200 rounded-full h-3">
          <div
            className="bg-gradient-to-r from-purple-500 to-pink-500 h-3 rounded-full transition-all duration-500"
            style={{ width: `${progress}%` }}
          ></div>
        </div>
      </div>

      {/* Word Display */}
      <div className="card">
        <div className="text-center space-y-4 mb-6">
          <div className="text-4xl font-bold text-gray-900">
            {currentWord.word}
          </div>
          {currentWord.phonetic && (
            <div className="text-lg text-gray-600 italic">
              /{currentWord.phonetic}/
            </div>
          )}
          <div className="pt-4 border-t border-gray-200">
            <div className="text-sm text-gray-500 mb-1">Nghĩa</div>
            <div className="text-2xl font-semibold text-gray-900">
              {currentWord.meaning}
            </div>
          </div>
          
          {/* Show if user got it right or wrong */}
          <div className={`inline-block px-4 py-2 rounded-full text-sm font-medium ${
            currentWord.isCorrect
              ? 'bg-green-100 text-green-700'
              : 'bg-red-100 text-red-700'
          }`}>
            {currentWord.isCorrect ? '✓ Bạn đã trả lời đúng' : '✗ Bạn đã trả lời sai'}
          </div>
        </div>

        {/* Assessment Question */}
        <div className="mb-6">
          <h3 className="text-xl font-semibold text-gray-900 text-center mb-6">
            Bây giờ bạn có nhớ từ này không?
          </h3>
          
          {/* Assessment Options */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {assessmentOptions.map((option) => {
              const Icon = option.icon;
              
              return (
                <button
                  key={option.value}
                  onClick={() => handleAssessment(option.value)}
                  disabled={submitting}
                  className={`p-6 rounded-xl border-2 transition-all duration-200 ${
                    option.bgColor
                  } border-transparent ${option.hoverColor} hover:scale-105 hover:shadow-md ${
                    submitting ? 'opacity-50 cursor-not-allowed' : ''
                  }`}
                >
                  <div className="flex flex-col items-center space-y-3">
                    <Icon className={`w-12 h-12 ${option.iconColor}`} />
                    <div className="text-center">
                      <div className={`font-bold ${option.textColor} text-lg mb-1`}>
                        {option.label}
                      </div>
                      <div className="text-xs text-gray-600">
                        {option.description}
                      </div>
                    </div>
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        {/* Info */}
        <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
          <div className="flex items-start space-x-2">
            <div className="text-xl">💡</div>
            <div className="text-sm text-gray-700">
              <span className="font-semibold">Mẹo:</span> Đánh giá trung thực giúp hệ thống 
              lên lịch ôn tập phù hợp hơn. Từ bạn chưa nhớ sẽ được ôn tập thường xuyên hơn!
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SelfAssessment;
