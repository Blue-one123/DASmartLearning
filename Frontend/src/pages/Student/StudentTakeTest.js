import { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  ClockIcon,
  CheckCircleIcon,
  ExclamationTriangleIcon,
  ArrowLeftIcon,
  ArrowRightIcon,
  PaperAirplaneIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';

const StudentTakeTest = () => {
  const { testId } = useParams();
  const navigate = useNavigate();
  
  const [test, setTest] = useState(null);
  const [loading, setLoading] = useState(true);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [answers, setAnswers] = useState({});
  const [timeLeft, setTimeLeft] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [showConfirmSubmit, setShowConfirmSubmit] = useState(false);

  useEffect(() => {
    fetchTest();
  }, [testId]);

  // Timer countdown
  useEffect(() => {
    if (timeLeft === null || timeLeft <= 0) return;

    const timer = setInterval(() => {
      setTimeLeft((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          handleAutoSubmit();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => clearInterval(timer);
  }, [timeLeft]);

  const fetchTest = async () => {
    try {
      setLoading(true);
      const response = await api.get(`/student/tests/${testId}/take`);
      const testData = response.data.data;
      setTest(testData);
      
      // Set timer based on duration
      if (testData.duration) {
        setTimeLeft(testData.duration * 60); // Convert minutes to seconds
      }
    } catch (error) {
      console.error('Error fetching test:', error);
      toast.error(error.response?.data?.message || 'Không thể tải bài kiểm tra');
      navigate('/student/classrooms');
    } finally {
      setLoading(false);
    }
  };

  const handleAnswerChange = (questionId, answer) => {
    // Ensure questionId is always a number for consistent key storage
    const qId = typeof questionId === 'string' ? parseInt(questionId) : questionId;
    console.log('handleAnswerChange - questionId:', qId, 'answer:', answer);
    setAnswers((prev) => ({
      ...prev,
      [qId]: answer,
    }));
  };

  const handleAutoSubmit = useCallback(() => {
    toast.error('Hết thời gian! Bài làm đang được nộp tự động...');
    handleSubmit(true);
  }, [answers]);

  const handleSubmit = async (isAutoSubmit = false) => {
    if (!isAutoSubmit && !showConfirmSubmit) {
      setShowConfirmSubmit(true);
      return;
    }

    try {
      setSubmitting(true);
      
      // Format answers for submission - include ALL questions, even unanswered ones
      // This ensures we track which questions were not answered
      const formattedAnswers = test.questions?.map((question) => {
        // Ensure question.id is a number for consistent lookup
        const qId = typeof question.id === 'string' ? parseInt(question.id) : question.id;
        const answer = answers[qId];
        console.log('Formatting answer for question', qId, '- answer:', answer, '- type:', typeof answer);
        
        // For MCQ, answer is the option ID (number)
        if (typeof answer === 'number') {
          return {
            questionId: qId,
            selectedOptionId: answer,
            textAnswer: null,
            finalAnswer: null,
          };
        }
        
        // For short answer, answer is an object with textAnswer and finalAnswer
        if (typeof answer === 'object' && answer !== null) {
          return {
            questionId: qId,
            selectedOptionId: null,
            textAnswer: answer.textAnswer || null,
            finalAnswer: answer.finalAnswer || null,
          };
        }
        
        // Unanswered question
        return {
          questionId: qId,
          selectedOptionId: null,
          textAnswer: null,
          finalAnswer: null,
        };
      }) || [];
      
      console.log('Submitting answers:', formattedAnswers);

      const response = await api.post('/student/submit-test', {
        testId: parseInt(testId),
        answers: formattedAnswers,
      });

      toast.success('Nộp bài thành công!');
      
      // Navigate to results page with result data
      if (response.data.data) {
        navigate(`/student/test-result/${response.data.data.submissionId}`, {
          state: { result: response.data.data }
        });
      } else {
        navigate('/student/classrooms');
      }
    } catch (error) {
      console.error('Error submitting test:', error);
      toast.error(error.response?.data?.message || 'Không thể nộp bài');
    } finally {
      setSubmitting(false);
      setShowConfirmSubmit(false);
    }
  };

  const formatTime = (seconds) => {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
  };

  const getAnsweredCount = () => {
    return Object.entries(answers).filter(([_, answer]) => {
      // For MCQ, answer is a number (option ID)
      if (typeof answer === 'number') return true;
      // For short answer, check if finalAnswer is filled
      if (typeof answer === 'object' && answer !== null) {
        return answer.finalAnswer && answer.finalAnswer.trim() !== '';
      }
      return false;
    }).length;
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  if (!test) {
    return (
      <div className="text-center py-12">
        <p className="text-gray-500">Không tìm thấy bài kiểm tra</p>
      </div>
    );
  }

  const currentQuestion = test.questions?.[currentQuestionIndex];
  const totalQuestions = test.questions?.length || 0;

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* Header */}
      <div className="card sticky top-0 z-10 bg-white">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-xl font-bold text-gray-900">{test.title}</h1>
            <p className="text-sm text-gray-500">{test.subject?.name}</p>
          </div>
          <div className="flex items-center gap-4">
            {/* Timer */}
            <div className={`flex items-center gap-2 px-4 py-2 rounded-lg ${
              timeLeft && timeLeft < 300 ? 'bg-red-100 text-red-700' : 'bg-blue-100 text-blue-700'
            }`}>
              <ClockIcon className="w-5 h-5" />
              <span className="font-mono font-bold text-lg">
                {timeLeft !== null ? formatTime(timeLeft) : '--:--'}
              </span>
            </div>
            
            {/* Progress */}
            <div className="text-sm text-gray-600">
              <span className="font-semibold text-primary-600">{getAnsweredCount()}</span>
              /{totalQuestions} câu đã trả lời
            </div>
          </div>
        </div>
      </div>

      {/* Question Navigation */}
      <div className="card">
        <h3 className="text-sm font-medium text-gray-700 mb-3">Danh sách câu hỏi</h3>
        <div className="flex flex-wrap gap-2">
          {test.questions?.map((q, index) => {
            const qId = typeof q.id === 'string' ? parseInt(q.id) : q.id;
            const answer = answers[qId];
            // Check if answered: for MCQ it's a number, for short answer check finalAnswer
            const hasAnswer = typeof answer === 'number' || 
              (typeof answer === 'object' && answer !== null && answer.finalAnswer && answer.finalAnswer.trim() !== '');
            return (
              <button
                key={qId}
                onClick={() => setCurrentQuestionIndex(index)}
                className={`w-10 h-10 rounded-lg font-medium text-sm transition-colors ${
                  index === currentQuestionIndex
                    ? 'bg-primary-600 text-white'
                    : hasAnswer
                    ? 'bg-green-100 text-green-700 border-2 border-green-500'
                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                }`}
              >
                {index + 1}
              </button>
            );
          })}
        </div>
      </div>

      {/* Current Question */}
      {currentQuestion && (
        <div className="card">
          <div className="flex items-start justify-between mb-4">
            <span className="px-3 py-1 bg-primary-100 text-primary-700 rounded-full text-sm font-medium">
              Câu {currentQuestionIndex + 1}/{totalQuestions}
            </span>
            <span className="text-sm text-gray-500">
              {currentQuestion.points} điểm
            </span>
          </div>

          {/* Question Content */}
          <div className="mb-6">
            <p className="text-lg text-gray-900 whitespace-pre-wrap">
              {currentQuestion.content}
            </p>
            {currentQuestion.imageUrl && (
              <img
                src={currentQuestion.imageUrl}
                alt="Question"
                className="mt-4 max-w-full rounded-lg"
              />
            )}
          </div>

          {/* Answer Options */}
          {currentQuestion.type === 'MULTIPLE_CHOICE' && currentQuestion.options && (
            <div className="space-y-3">
              {currentQuestion.options.map((option) => {
                // Ensure IDs are numbers for consistent comparison
                const optionId = typeof option.id === 'string' ? parseInt(option.id) : option.id;
                const questionId = typeof currentQuestion.id === 'string' ? parseInt(currentQuestion.id) : currentQuestion.id;
                const selectedAnswer = answers[questionId];
                const isSelected = selectedAnswer === optionId;
                return (
                <label
                  key={optionId}
                  className={`flex items-start gap-3 p-4 border-2 rounded-lg cursor-pointer transition-colors ${
                    isSelected
                      ? 'border-primary-500 bg-primary-50'
                      : 'border-gray-200 hover:border-gray-300'
                  }`}
                >
                  <input
                    type="radio"
                    name={`question-${questionId}`}
                    checked={isSelected}
                    onChange={() => handleAnswerChange(questionId, optionId)}
                    className="mt-1"
                  />
                  <div>
                    <span className="font-medium text-gray-700 mr-2">
                      {option.optionLabel}.
                    </span>
                    <span className="text-gray-900">{option.content}</span>
                  </div>
                </label>
              );
              })}
            </div>
          )}

          {/* Short Answer */}
          {currentQuestion.type === 'SHORT_ANSWER' && (() => {
            const questionId = typeof currentQuestion.id === 'string' ? parseInt(currentQuestion.id) : currentQuestion.id;
            const currentAnswer = answers[questionId] || { textAnswer: '', finalAnswer: '' };
            return (
              <div className="space-y-4">
                {/* Solution/Work area */}
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Lời giải (trình bày cách làm)
                  </label>
                  <textarea
                    value={currentAnswer.textAnswer || ''}
                    onChange={(e) => handleAnswerChange(questionId, { 
                      ...currentAnswer, 
                      textAnswer: e.target.value 
                    })}
                    placeholder="Trình bày lời giải của bạn..."
                    className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 min-h-32"
                  />
                </div>
                
                {/* Final Answer box */}
                <div className="p-4 bg-yellow-50 border-2 border-yellow-300 rounded-lg">
                  <label className="block text-sm font-medium text-yellow-800 mb-2">
                    📝 Đáp số <span className="text-red-500">*</span>
                  </label>
                  <p className="text-xs text-yellow-700 mb-2">
                    Nhập đáp số cuối cùng của bạn. Hệ thống sẽ chấm điểm dựa trên đáp số này.
                  </p>
                  <input
                    type="text"
                    value={currentAnswer.finalAnswer || ''}
                    onChange={(e) => handleAnswerChange(questionId, { 
                      ...currentAnswer, 
                      finalAnswer: e.target.value 
                    })}
                    placeholder="Ví dụ: 9, x=5, 25cm², ..."
                    className="w-full px-4 py-3 border-2 border-yellow-400 rounded-lg focus:ring-2 focus:ring-yellow-500 focus:border-yellow-500 bg-white font-medium text-lg"
                  />
                </div>
              </div>
            );
          })()}

          {/* Navigation Buttons */}
          <div className="flex items-center justify-between mt-6 pt-6 border-t border-gray-200">
            <button
              onClick={() => setCurrentQuestionIndex((prev) => Math.max(0, prev - 1))}
              disabled={currentQuestionIndex === 0}
              className="flex items-center gap-2 px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <ArrowLeftIcon className="w-5 h-5" />
              <span>Câu trước</span>
            </button>

            {currentQuestionIndex < totalQuestions - 1 ? (
              <button
                onClick={() => setCurrentQuestionIndex((prev) => Math.min(totalQuestions - 1, prev + 1))}
                className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
              >
                <span>Câu tiếp</span>
                <ArrowRightIcon className="w-5 h-5" />
              </button>
            ) : (
              <button
                onClick={() => handleSubmit()}
                disabled={submitting}
                className="flex items-center gap-2 px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors disabled:opacity-50"
              >
                <PaperAirplaneIcon className="w-5 h-5" />
                <span>Nộp bài</span>
              </button>
            )}
          </div>
        </div>
      )}

      {/* Submit Button (always visible) */}
      <div className="card bg-gray-50">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2 text-gray-600">
            <CheckCircleIcon className="w-5 h-5 text-green-500" />
            <span>
              Đã trả lời <span className="font-semibold">{getAnsweredCount()}</span>/{totalQuestions} câu
            </span>
          </div>
          <button
            onClick={() => handleSubmit()}
            disabled={submitting}
            className="flex items-center gap-2 px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors disabled:opacity-50"
          >
            <PaperAirplaneIcon className="w-5 h-5" />
            <span>{submitting ? 'Đang nộp...' : 'Nộp bài'}</span>
          </button>
        </div>
      </div>

      {/* Confirm Submit Modal */}
      {showConfirmSubmit && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg w-full max-w-md p-6">
            <div className="flex items-center gap-3 mb-4">
              <ExclamationTriangleIcon className="w-8 h-8 text-yellow-500" />
              <h3 className="text-lg font-semibold text-gray-900">Xác nhận nộp bài</h3>
            </div>
            
            <p className="text-gray-600 mb-4">
              Bạn đã trả lời <span className="font-semibold text-primary-600">{getAnsweredCount()}</span>/{totalQuestions} câu hỏi.
              {getAnsweredCount() < totalQuestions && (
                <span className="text-red-600 block mt-2">
                  Còn {totalQuestions - getAnsweredCount()} câu chưa trả lời!
                </span>
              )}
            </p>
            
            <p className="text-gray-600 mb-6">
              Bạn có chắc chắn muốn nộp bài không?
            </p>

            <div className="flex justify-end gap-3">
              <button
                onClick={() => setShowConfirmSubmit(false)}
                className="px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg transition-colors"
              >
                Tiếp tục làm bài
              </button>
              <button
                onClick={() => handleSubmit(true)}
                disabled={submitting}
                className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors disabled:opacity-50"
              >
                {submitting ? 'Đang nộp...' : 'Nộp bài'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default StudentTakeTest;
