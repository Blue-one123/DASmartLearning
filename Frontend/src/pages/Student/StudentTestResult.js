import { useState, useEffect } from 'react';
import { useParams, useNavigate, useLocation } from 'react-router-dom';
import {
  CheckCircleIcon,
  XCircleIcon,
  TrophyIcon,
  ChartBarIcon,
  LightBulbIcon,
  ArrowLeftIcon,
  ChevronDownIcon,
  ChevronUpIcon,
  AcademicCapIcon,
  ClockIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';

const StudentTestResult = () => {
  const { submissionId } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  
  const [result, setResult] = useState(location.state?.result || null);
  const [loading, setLoading] = useState(!location.state?.result);
  const [expandedQuestions, setExpandedQuestions] = useState({});

  useEffect(() => {
    if (!result && submissionId) {
      fetchResult();
    } else if (result) {
      // Auto-expand wrong answers
      const wrongExpanded = {};
      result.answers?.forEach((a, i) => {
        if (!a.isCorrect) wrongExpanded[i] = true;
      });
      setExpandedQuestions(wrongExpanded);
    }
  }, [submissionId, result]);

  const fetchResult = async () => {
    try {
      setLoading(true);
      const response = await api.get(`/student/submissions/${submissionId}/result`);
      console.log('Fetched result:', response.data.data);
      console.log('Answers:', response.data.data?.answers);
      setResult(response.data.data);
      
      // Auto-expand wrong answers
      const wrongExpanded = {};
      response.data.data?.answers?.forEach((a, i) => {
        console.log(`Answer ${i}:`, a);
        if (!a.isCorrect) wrongExpanded[i] = true;
      });
      setExpandedQuestions(wrongExpanded);
    } catch (error) {
      console.error('Error fetching result:', error);
      toast.error('Không thể tải kết quả');
    } finally {
      setLoading(false);
    }
  };

  const toggleQuestion = (index) => {
    setExpandedQuestions(prev => ({ ...prev, [index]: !prev[index] }));
  };

  const getScoreColor = (percentage) => {
    if (percentage >= 80) return 'text-green-600';
    if (percentage >= 50) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getScoreBg = (percentage) => {
    if (percentage >= 80) return 'bg-green-100';
    if (percentage >= 50) return 'bg-yellow-100';
    return 'bg-red-100';
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  const handleGoBack = () => {
    // Go back to previous page
    navigate(-1);
  };

  if (!result) {
    return (
      <div className="text-center py-12">
        <p className="text-gray-500">Không tìm thấy kết quả</p>
        <button onClick={handleGoBack} className="btn-primary mt-4">
          Quay lại
        </button>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* Back Button */}
      <button
        onClick={handleGoBack}
        className="flex items-center gap-2 text-gray-600 hover:text-gray-900"
      >
        <ArrowLeftIcon className="w-5 h-5" />
        <span>Quay lại</span>
      </button>

      {/* Score Summary Card */}
      <div className={`card ${getScoreBg(result.percentage)}`}>
        <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <div className="flex items-center gap-4">
            <div className={`p-4 rounded-full ${result.percentage >= 50 ? 'bg-green-200' : 'bg-red-200'}`}>
              <TrophyIcon className={`w-10 h-10 ${result.percentage >= 50 ? 'text-green-600' : 'text-red-600'}`} />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-gray-900">{result.test?.title}</h1>
              <p className={`text-lg font-semibold ${getScoreColor(result.percentage)}`}>
                {result.grade}
              </p>
              {result.test?.subjectName && (
                <p className="text-sm text-gray-500">{result.test.subjectName}</p>
              )}
            </div>
          </div>
          
          <div className="text-center md:text-right">
            <p className={`text-5xl font-bold ${getScoreColor(result.percentage)}`}>
              {result.percentage}%
            </p>
            <p className="text-gray-600">
              {result.score}/{result.totalPoints} điểm
            </p>
          </div>
        </div>

        {/* Stats Row */}
        <div className="grid grid-cols-3 gap-4 mt-6 pt-6 border-t border-gray-200">
          <div className="text-center">
            <div className="flex items-center justify-center gap-2 mb-1">
              <CheckCircleIcon className="w-6 h-6 text-green-600" />
              <span className="text-3xl font-bold text-green-600">{result.correctCount}</span>
            </div>
            <p className="text-sm text-gray-600">Câu đúng</p>
          </div>
          <div className="text-center">
            <div className="flex items-center justify-center gap-2 mb-1">
              <XCircleIcon className="w-6 h-6 text-red-600" />
              <span className="text-3xl font-bold text-red-600">{result.wrongCount}</span>
            </div>
            <p className="text-sm text-gray-600">Câu sai</p>
          </div>
          <div className="text-center">
            <div className="flex items-center justify-center gap-2 mb-1">
              <ClockIcon className="w-6 h-6 text-gray-600" />
              <span className="text-sm font-medium text-gray-700">
                {result.submittedAt ? new Date(result.submittedAt).toLocaleString('vi-VN') : 'N/A'}
              </span>
            </div>
            <p className="text-sm text-gray-600">Thời gian nộp</p>
          </div>
        </div>
      </div>

      {/* Analysis Section */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {/* Topic Analysis */}
        {result.topicAnalysis && result.topicAnalysis.length > 0 && (
          <div className="card">
            <div className="flex items-center gap-2 mb-4">
              <ChartBarIcon className="w-5 h-5 text-primary-600" />
              <h3 className="font-semibold text-gray-900">Phân tích theo chủ đề</h3>
            </div>
            <div className="space-y-3">
              {result.topicAnalysis.map((topic, index) => (
                <div key={index} className="flex items-center justify-between">
                  <span className="text-gray-700">{topic.name}</span>
                  <div className="flex items-center gap-2">
                    <div className="w-24 h-2 bg-gray-200 rounded-full overflow-hidden">
                      <div
                        className={`h-full ${topic.status === 'good' ? 'bg-green-500' : 'bg-red-500'}`}
                        style={{ width: `${topic.rate}%` }}
                      />
                    </div>
                    <span className={`text-sm font-medium ${topic.status === 'good' ? 'text-green-600' : 'text-red-600'}`}>
                      {topic.correct}/{topic.total}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Difficulty Analysis */}
        {result.difficultyAnalysis && result.difficultyAnalysis.length > 0 && (
          <div className="card">
            <div className="flex items-center gap-2 mb-4">
              <AcademicCapIcon className="w-5 h-5 text-purple-600" />
              <h3 className="font-semibold text-gray-900">Phân tích theo độ khó</h3>
            </div>
            <div className="space-y-3">
              {result.difficultyAnalysis.map((diff, index) => (
                <div key={index} className="flex items-center justify-between">
                  <span className="text-gray-700">{diff.label}</span>
                  <div className="flex items-center gap-2">
                    <div className="w-24 h-2 bg-gray-200 rounded-full overflow-hidden">
                      <div
                        className={`h-full ${diff.rate >= 60 ? 'bg-green-500' : 'bg-orange-500'}`}
                        style={{ width: `${diff.rate}%` }}
                      />
                    </div>
                    <span className="text-sm font-medium text-gray-600">
                      {diff.correct}/{diff.total}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Recommendations */}
      {result.recommendations && result.recommendations.length > 0 && (
        <div className="card bg-gradient-to-r from-blue-50 to-purple-50 border-blue-200">
          <div className="flex items-center gap-2 mb-4">
            <LightBulbIcon className="w-5 h-5 text-yellow-500" />
            <h3 className="font-semibold text-gray-900">Gợi ý học tập</h3>
          </div>
          <ul className="space-y-2">
            {result.recommendations.map((rec, index) => (
              <li key={index} className="flex items-start gap-2 text-gray-700">
                <CheckCircleIcon className="w-5 h-5 text-blue-500 flex-shrink-0 mt-0.5" />
                <span>{rec}</span>
              </li>
            ))}
          </ul>
        </div>
      )}

      {/* Detailed Answers */}
      <div className="card">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">
          Chi tiết câu trả lời ({result.answers?.length || 0} câu)
        </h3>
        <div className="space-y-4">
          {result.answers?.map((answer, index) => (
            <AnswerCard
              key={index}
              index={index}
              answer={answer}
              isExpanded={expandedQuestions[index]}
              onToggle={() => toggleQuestion(index)}
            />
          ))}
        </div>
      </div>
    </div>
  );
};

const AnswerCard = ({ index, answer, isExpanded, onToggle }) => {
  // Debug log
  console.log(`AnswerCard ${index}:`, {
    selectedAnswer: answer.selectedAnswer,
    selectedLabel: answer.selectedLabel,
    selectedOptionId: answer.selectedOptionId,
    isCorrect: answer.isCorrect
  });
  
  return (
    <div
      className={`border rounded-lg transition-all ${
        answer.isCorrect ? 'border-green-300 bg-green-50' : 'border-red-300 bg-red-50'
      }`}
    >
      {/* Header - Compact */}
      <button
        onClick={onToggle}
        className="w-full px-3 py-2 flex items-center justify-between text-left"
      >
        <div className="flex items-center gap-2 flex-1 min-w-0">
          <span
            className={`w-7 h-7 flex items-center justify-center rounded-full text-sm font-bold flex-shrink-0 ${
              answer.isCorrect ? 'bg-green-200 text-green-700' : 'bg-red-200 text-red-700'
            }`}
          >
            {index + 1}
          </span>
          {answer.isCorrect ? (
            <CheckCircleIcon className="w-5 h-5 text-green-600 flex-shrink-0" />
          ) : (
            <XCircleIcon className="w-5 h-5 text-red-600 flex-shrink-0" />
          )}
          <span
            className={`text-sm font-medium flex-shrink-0 ${
              answer.isCorrect ? 'text-green-700' : 'text-red-700'
            }`}
          >
            {answer.isCorrect ? 'Đúng' : 'Sai'}
          </span>
          <span className="text-sm text-gray-700 truncate">{answer.questionContent}</span>
        </div>
        <div className="flex items-center gap-2 flex-shrink-0 ml-2">
          <span
            className={`text-sm font-bold ${answer.isCorrect ? 'text-green-600' : 'text-red-600'}`}
          >
            {answer.pointsEarned || 0}/{answer.maxPoints || 0}
          </span>
          {isExpanded ? (
            <ChevronUpIcon className="w-4 h-4 text-gray-400" />
          ) : (
            <ChevronDownIcon className="w-4 h-4 text-gray-400" />
          )}
        </div>
      </button>

      {/* Expanded Content */}
      {isExpanded && (
        <div className="px-3 pb-3 border-t border-gray-200 pt-3 bg-white rounded-b-lg">
          {/* Question Content */}
          <p className="text-sm text-gray-800 mb-3">{answer.questionContent}</p>

          {/* Options for MCQ - Compact */}
          {answer.options && (
            <div className="space-y-1.5 mb-3">
              {answer.options.map((opt) => {
                // Check if this option was selected - compare IDs as numbers
                const selectedOptId = answer.selectedOptionId ? Number(answer.selectedOptionId) : null;
                const optId = opt.id ? Number(opt.id) : null;
                const isSelected = selectedOptId === optId || 
                                   answer.selectedLabel === opt.label || 
                                   answer.selectedAnswer === opt.content;
                return (
                  <div
                    key={opt.id}
                    className={`px-2 py-1.5 rounded text-sm flex items-center gap-2 ${
                      opt.isCorrect
                        ? 'bg-green-100 border border-green-400'
                        : isSelected
                          ? 'bg-red-100 border border-red-400'
                          : 'bg-gray-50 border border-gray-200'
                    }`}
                  >
                    <span className="font-medium text-gray-700">{opt.label}.</span>
                    <span className="text-gray-800 flex-1">{opt.content}</span>
                    {opt.isCorrect && (
                      <CheckCircleIcon className="w-4 h-4 text-green-600 flex-shrink-0" />
                    )}
                    {!opt.isCorrect && isSelected && (
                      <XCircleIcon className="w-4 h-4 text-red-600 flex-shrink-0" />
                    )}
                  </div>
                );
              })}
            </div>
          )}

          {/* Your Answer - Compact */}
          <div className="flex flex-wrap gap-2 text-sm mb-2">
            {/* For MCQ */}
            {answer.questionType === 'MULTIPLE_CHOICE' && (
              <>
                <div
                  className={`px-2 py-1 rounded ${answer.isCorrect ? 'bg-green-100' : 'bg-red-100'}`}
                >
                  <span className="text-gray-600">Bạn chọn: </span>
                  <span className={`font-medium ${answer.isCorrect ? 'text-green-700' : 'text-red-700'}`}>
                    {answer.selectedLabel && `${answer.selectedLabel}. `}
                    {answer.selectedAnswer || 'Không trả lời'}
                  </span>
                </div>
                {!answer.isCorrect && answer.correctAnswer && (
                  <div className="px-2 py-1 rounded bg-green-100">
                    <span className="text-gray-600">Đáp án: </span>
                    <span className="font-medium text-green-700">
                      {answer.correctLabel && `${answer.correctLabel}. `}
                      {answer.correctAnswer}
                    </span>
                  </div>
                )}
              </>
            )}
            
            {/* For Short Answer */}
            {answer.questionType === 'SHORT_ANSWER' && (
              <div className="w-full space-y-2">
                {/* Student's final answer */}
                <div
                  className={`px-2 py-1 rounded ${answer.isCorrect ? 'bg-green-100' : 'bg-red-100'}`}
                >
                  <span className="text-gray-600">Đáp số của bạn: </span>
                  <span className={`font-medium ${answer.isCorrect ? 'text-green-700' : 'text-red-700'}`}>
                    {answer.finalAnswer || 'Không trả lời'}
                  </span>
                  {answer.isCorrect && (
                    <span className="ml-2 text-green-600">✓ Đúng</span>
                  )}
                </div>
                
                {/* Expected answer */}
                {!answer.isCorrect && answer.expectedAnswer && (
                  <div className="px-2 py-1 rounded bg-green-100">
                    <span className="text-gray-600">Đáp số đúng: </span>
                    <span className="font-medium text-green-700">
                      {answer.expectedAnswer}
                    </span>
                  </div>
                )}
                
                {/* Student's solution/work with similarity score */}
                {answer.selectedAnswer && (
                  <div className="px-2 py-2 rounded bg-gray-100 mt-2">
                    <div className="flex items-center justify-between mb-2">
                      <span className="text-gray-600 font-medium">Lời giải của bạn:</span>
                      {answer.solutionScore !== null && answer.solutionScore !== undefined && (
                        <div className="flex items-center gap-2">
                          <span className="text-xs text-gray-500">Độ chính xác:</span>
                          <div className="flex items-center gap-1">
                            <div className="w-20 h-2 bg-gray-200 rounded-full overflow-hidden">
                              <div
                                className={`h-full ${
                                  answer.solutionScore >= 70 ? 'bg-green-500' :
                                  answer.solutionScore >= 40 ? 'bg-yellow-500' : 'bg-red-500'
                                }`}
                                style={{ width: `${answer.solutionScore}%` }}
                              />
                            </div>
                            <span className={`text-sm font-bold ${
                              answer.solutionScore >= 70 ? 'text-green-600' :
                              answer.solutionScore >= 40 ? 'text-yellow-600' : 'text-red-600'
                            }`}>
                              {answer.solutionScore}%
                            </span>
                          </div>
                        </div>
                      )}
                    </div>
                    <span className="text-gray-800 whitespace-pre-wrap">{answer.selectedAnswer}</span>
                  </div>
                )}
                
                {/* Sample solution */}
                {answer.correctAnswer && (
                  <div className="px-2 py-2 rounded bg-blue-50 mt-2">
                    <span className="text-blue-700 block mb-1 font-medium">📝 Lời giải mẫu:</span>
                    <span className="text-gray-800 whitespace-pre-wrap">{answer.correctAnswer}</span>
                  </div>
                )}
              </div>
            )}
          </div>

          {/* Explanation - Compact */}
          {answer.explanation && (
            <div className="px-2 py-1.5 bg-blue-50 rounded text-sm">
              <span className="text-blue-700">💡 </span>
              <span className="text-gray-700">{answer.explanation}</span>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default StudentTestResult;
