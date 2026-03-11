import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { 
  CheckCircleIcon, 
  XCircleIcon,
  ChevronDownIcon,
  ChevronUpIcon,
  ArrowLeftIcon,
  ClockIcon,
  TrophyIcon,
  DocumentTextIcon
} from '@heroicons/react/24/outline';
import { MCQFeedback, ShortAnswerFeedback } from '../../components/Feedback';
import { useAuth } from '../../context/AuthContext';
import studentService from '../../services/studentService';
import toast from 'react-hot-toast';

/**
 * TestResult - Page hiển thị kết quả bài kiểm tra với detailed feedback
 * Requirements: 6.4, 6.5
 * Validates:
 *   - Property 28: Hiển thị media trong giải thích
 *   - Property 29: Cung cấp giải thích sau khi hoàn thành test
 */
const TestResult = () => {
  const { submissionId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [submission, setSubmission] = useState(null);
  const [loading, setLoading] = useState(true);
  const [expandedQuestions, setExpandedQuestions] = useState({});
  const [showAllExplanations, setShowAllExplanations] = useState(false);

  useEffect(() => {
    if (submissionId) {
      fetchSubmissionDetail();
    }
  }, [submissionId]);

  const fetchSubmissionDetail = async () => {
    try {
      setLoading(true);
      const response = await studentService.getSubmissionDetail(submissionId);
      setSubmission(response.data);
      
      // Auto-expand incorrect answers
      if (response.data?.answers) {
        const incorrectExpanded = {};
        response.data.answers.forEach((answer, index) => {
          if (!answer.correct) {
            incorrectExpanded[index] = true;
          }
        });
        setExpandedQuestions(incorrectExpanded);
      }
    } catch (error) {
      console.error('Error fetching submission:', error);
      toast.error('Không thể tải kết quả bài kiểm tra');
    } finally {
      setLoading(false);
    }
  };

  const toggleQuestion = (index) => {
    setExpandedQuestions(prev => ({
      ...prev,
      [index]: !prev[index]
    }));
  };

  const toggleAllExplanations = () => {
    const newState = !showAllExplanations;
    setShowAllExplanations(newState);
    
    if (submission?.answers) {
      const newExpanded = {};
      submission.answers.forEach((_, index) => {
        newExpanded[index] = newState;
      });
      setExpandedQuestions(newExpanded);
    }
  };

  const getScoreColor = (score, maxScore) => {
    const percentage = (score / maxScore) * 100;
    if (percentage >= 80) return 'text-green-600';
    if (percentage >= 50) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getScoreBgColor = (score, maxScore) => {
    const percentage = (score / maxScore) * 100;
    if (percentage >= 80) return 'bg-green-100';
    if (percentage >= 50) return 'bg-yellow-100';
    return 'bg-red-100';
  };

  const getGradeText = (score, maxScore) => {
    const percentage = (score / maxScore) * 100;
    if (percentage >= 90) return 'Xuất sắc!';
    if (percentage >= 80) return 'Giỏi!';
    if (percentage >= 70) return 'Khá!';
    if (percentage >= 50) return 'Trung bình';
    return 'Cần cố gắng hơn';
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  if (!submission) {
    return (
      <div className="text-center py-12">
        <DocumentTextIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
        <p className="text-gray-500 mb-4">Không tìm thấy kết quả bài kiểm tra</p>
        <button
          onClick={() => navigate('/student/tests')}
          className="btn-primary"
        >
          Quay lại danh sách bài kiểm tra
        </button>
      </div>
    );
  }

  const { test, score, maxScore, completedAt, answers = [] } = submission;
  const correctCount = answers.filter(a => a.correct).length;
  const incorrectCount = answers.length - correctCount;

  return (
    <div className="space-y-6 max-w-4xl mx-auto">
      {/* Back Button */}
      <button
        onClick={() => navigate('/student/tests')}
        className="flex items-center text-gray-600 hover:text-gray-900 transition-colors"
      >
        <ArrowLeftIcon className="w-5 h-5 mr-2" />
        Quay lại danh sách bài kiểm tra
      </button>

      {/* Result Summary Card */}
      <div className={`card ${getScoreBgColor(score, maxScore)}`}>
        <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <div className="flex items-center gap-4">
            <div className={`p-4 rounded-full ${
              score / maxScore >= 0.5 ? 'bg-green-200' : 'bg-red-200'
            }`}>
              {score / maxScore >= 0.5 ? (
                <TrophyIcon className="w-10 h-10 text-green-600" />
              ) : (
                <DocumentTextIcon className="w-10 h-10 text-red-600" />
              )}
            </div>
            <div>
              <h1 className="text-2xl font-bold text-gray-900">
                {test?.title || 'Kết quả bài kiểm tra'}
              </h1>
              <p className={`text-lg font-semibold ${getScoreColor(score, maxScore)}`}>
                {getGradeText(score, maxScore)}
              </p>
            </div>
          </div>
          
          <div className="text-center md:text-right">
            <p className={`text-4xl font-bold ${getScoreColor(score, maxScore)}`}>
              {score?.toFixed(1) || 0}/{maxScore || 0}
            </p>
            <p className="text-sm text-gray-600">điểm</p>
          </div>
        </div>

        {/* Stats Row */}
        <div className="grid grid-cols-3 gap-4 mt-6 pt-6 border-t border-gray-200">
          <div className="text-center">
            <div className="flex items-center justify-center gap-2 mb-1">
              <CheckCircleIcon className="w-5 h-5 text-green-600" />
              <span className="text-2xl font-bold text-green-600">{correctCount}</span>
            </div>
            <p className="text-sm text-gray-600">Câu đúng</p>
          </div>
          <div className="text-center">
            <div className="flex items-center justify-center gap-2 mb-1">
              <XCircleIcon className="w-5 h-5 text-red-600" />
              <span className="text-2xl font-bold text-red-600">{incorrectCount}</span>
            </div>
            <p className="text-sm text-gray-600">Câu sai</p>
          </div>
          <div className="text-center">
            <div className="flex items-center justify-center gap-2 mb-1">
              <ClockIcon className="w-5 h-5 text-gray-600" />
              <span className="text-sm font-medium text-gray-700">
                {completedAt ? new Date(completedAt).toLocaleString('vi-VN') : 'N/A'}
              </span>
            </div>
            <p className="text-sm text-gray-600">Thời gian nộp</p>
          </div>
        </div>
      </div>

      {/* Toggle All Explanations */}
      <div className="flex justify-end">
        <button
          onClick={toggleAllExplanations}
          className="flex items-center gap-2 px-4 py-2 text-sm font-medium text-primary-600 hover:text-primary-700 hover:bg-primary-50 rounded-lg transition-colors"
        >
          {showAllExplanations ? (
            <>
              <ChevronUpIcon className="w-4 h-4" />
              Ẩn tất cả giải thích
            </>
          ) : (
            <>
              <ChevronDownIcon className="w-4 h-4" />
              Hiện tất cả giải thích
            </>
          )}
        </button>
      </div>

      {/* Questions with Feedback */}
      <div className="space-y-4">
        <h2 className="text-xl font-semibold text-gray-900">
          Chi tiết câu trả lời ({answers.length} câu)
        </h2>
        
        {answers.map((answer, index) => (
          <QuestionFeedbackCard
            key={index}
            index={index}
            answer={answer}
            isExpanded={expandedQuestions[index] || false}
            onToggle={() => toggleQuestion(index)}
          />
        ))}
      </div>

      {/* Study Recommendations */}
      {incorrectCount > 0 && (
        <div className="card bg-gradient-to-r from-blue-50 to-purple-50 border-blue-200">
          <h3 className="text-lg font-semibold text-gray-900 mb-3">
            💡 Gợi ý học tập
          </h3>
          <p className="text-gray-700 mb-4">
            Bạn đã trả lời sai {incorrectCount} câu. Hãy xem lại giải thích chi tiết 
            để hiểu rõ hơn về các khái niệm này. Việc học từ lỗi sai sẽ giúp bạn 
            tiến bộ nhanh hơn!
          </p>
          <div className="flex flex-wrap gap-2">
            <button
              onClick={() => {
                const incorrectExpanded = {};
                answers.forEach((a, i) => {
                  if (!a.correct) incorrectExpanded[i] = true;
                });
                setExpandedQuestions(incorrectExpanded);
              }}
              className="btn-primary text-sm"
            >
              Xem các câu sai
            </button>
          </div>
        </div>
      )}
    </div>
  );
};


/**
 * QuestionFeedbackCard - Component hiển thị feedback cho từng câu hỏi
 * Supports both MCQ and Short Answer questions
 */
const QuestionFeedbackCard = ({ index, answer, isExpanded, onToggle }) => {
  const {
    questionId,
    questionType,
    questionContent,
    correct,
    pointsEarned,
    maxPoints,
    // MCQ specific
    selectedOptions,
    correctOptions,
    allOptions,
    // Short Answer specific
    studentAnswer,
    modelAnswer,
    matchPercentage,
    keyPointsFeedback,
    totalKeyPoints,
    matchedKeyPointsCount,
    // Common detailed explanation
    correctExplanation,
    reasoningSteps,
    examples,
    formulas,
    imageUrl,
    scoringRubric
  } = answer;

  const isMCQ = questionType === 'MCQ' || questionType === 'MULTIPLE_CHOICE';

  // Build feedback object for components
  const mcqFeedback = isMCQ ? {
    questionId,
    questionContent,
    correct,
    pointsEarned,
    maxPoints,
    selectedOptions,
    correctOptions,
    allOptions: allOptions || [],
    correctExplanation,
    imageUrl,
    formulas,
    examples
  } : null;

  const shortAnswerFeedback = !isMCQ ? {
    questionId,
    questionContent,
    studentAnswer,
    modelAnswer,
    pointsEarned,
    maxPoints,
    matchPercentage,
    keyPointsFeedback: keyPointsFeedback || [],
    totalKeyPoints,
    matchedKeyPointsCount,
    correctExplanation,
    reasoningSteps,
    examples,
    formulas,
    imageUrl,
    scoringRubric
  } : null;

  return (
    <div className={`card border-2 transition-all ${
      correct 
        ? 'border-green-200 hover:border-green-300' 
        : 'border-red-200 hover:border-red-300'
    }`}>
      {/* Question Header - Always Visible */}
      <button
        onClick={onToggle}
        className="w-full flex items-center justify-between text-left"
      >
        <div className="flex items-center gap-3">
          {/* Question Number */}
          <span className={`flex-shrink-0 w-10 h-10 flex items-center justify-center rounded-full font-bold ${
            correct 
              ? 'bg-green-100 text-green-700' 
              : 'bg-red-100 text-red-700'
          }`}>
            {index + 1}
          </span>
          
          {/* Question Info */}
          <div>
            <div className="flex items-center gap-2">
              {correct ? (
                <CheckCircleIcon className="w-5 h-5 text-green-600" />
              ) : (
                <XCircleIcon className="w-5 h-5 text-red-600" />
              )}
              <span className={`font-medium ${correct ? 'text-green-700' : 'text-red-700'}`}>
                {correct ? 'Đúng' : 'Sai'}
              </span>
              <span className="text-sm text-gray-500">
                • {isMCQ ? 'Trắc nghiệm' : 'Tự luận'}
              </span>
            </div>
            <p className="text-gray-700 mt-1 line-clamp-2">
              {questionContent || `Câu hỏi #${questionId}`}
            </p>
          </div>
        </div>

        {/* Score and Expand Icon */}
        <div className="flex items-center gap-4">
          <span className={`font-bold ${correct ? 'text-green-600' : 'text-red-600'}`}>
            {pointsEarned ?? 0}/{maxPoints ?? 0}
          </span>
          {isExpanded ? (
            <ChevronUpIcon className="w-5 h-5 text-gray-400" />
          ) : (
            <ChevronDownIcon className="w-5 h-5 text-gray-400" />
          )}
        </div>
      </button>

      {/* Expanded Content - Detailed Feedback */}
      {isExpanded && (
        <div className="mt-4 pt-4 border-t border-gray-200">
          {isMCQ ? (
            <MCQFeedback 
              feedback={mcqFeedback}
              showExplanation={true}
            />
          ) : (
            <ShortAnswerFeedback 
              feedback={shortAnswerFeedback}
              showExplanation={true}
            />
          )}
        </div>
      )}
    </div>
  );
};

export default TestResult;
