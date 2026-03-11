import { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  ArrowLeftIcon,
  ClockIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import reviewService from '../../services/reviewService';
import MCQuestion from '../../components/Vocabulary/MCQuestion';
import ListenWriteQuestion from '../../components/Vocabulary/ListenWriteQuestion';
import MatchingQuestion from '../../components/Vocabulary/MatchingQuestion';
import SpeedReviewQuestion from '../../components/Vocabulary/SpeedReviewQuestion';
import SessionSummary from '../../components/Vocabulary/SessionSummary';
import SelfAssessment from '../../components/Vocabulary/SelfAssessment';

const ReviewSession = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const { levelId, topicId } = location.state || {};

  const [loading, setLoading] = useState(true);
  const [session, setSession] = useState(null);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [answers, setAnswers] = useState([]);
  const [showSummary, setShowSummary] = useState(false);
  const [showSelfAssessment, setShowSelfAssessment] = useState(false);
  const [sessionResult, setSessionResult] = useState(null);
  const [isReviewingMore, setIsReviewingMore] = useState(false);

  useEffect(() => {
    if (!levelId || !topicId) {
      toast.error('Thiếu thông tin cấp độ hoặc chủ đề');
      navigate('/student/vocabulary');
      return;
    }
    createReviewSession();
  }, [levelId, topicId, user]);

  const createReviewSession = async () => {
    try {
      setLoading(true);
      // Backend will automatically get words due for review
      // We only pass wordCount, not levelId/topicId
      const data = await reviewService.createReviewSession({
        wordCount: 10,
      });
      
      if (!data.questions || data.questions.length === 0) {
        toast.info('Không có từ nào cần ôn tập');
        navigate('/student/vocabulary');
        return;
      }
      
      setSession(data);
    } catch (error) {
      console.error('Error creating review session:', error);
      toast.error('Không thể tạo phiên ôn tập');
      navigate('/student/vocabulary');
    } finally {
      setLoading(false);
    }
  };

  const handleAnswer = async (answer) => {
    const currentQuestion = session.questions[currentQuestionIndex];
    
    try {
      const result = await reviewService.submitAnswer({
        sessionId: session.id,
        vocabularyId: currentQuestion.vocabulary.id,
        practiceType: currentQuestion.type,
        questionId: currentQuestion.id,
        answer: answer,
      });
      
      setAnswers([...answers, {
        question: currentQuestion,
        userAnswer: answer,
        isCorrect: result.isCorrect,
        correctAnswer: result.correctAnswer,
      }]);
      
      // Move to next question or show summary
      if (currentQuestionIndex < session.questions.length - 1) {
        setCurrentQuestionIndex(currentQuestionIndex + 1);
      } else {
        // Session completed
        completeSession();
      }
    } catch (error) {
      console.error('Error submitting answer:', error);
      toast.error('Không thể gửi câu trả lời');
    }
  };

  const completeSession = async () => {
    try {
      const result = await reviewService.completeSession(session.id);
      setSessionResult(result);
      setShowSummary(true);
    } catch (error) {
      console.error('Error completing session:', error);
      toast.error('Không thể hoàn thành phiên ôn tập');
    }
  };

  const handleSelfAssessmentComplete = () => {
    setShowSelfAssessment(false);
    navigate('/student/vocabulary');
  };

  const handleReviewMore = async (previousSessionId) => {
    console.log('=== REVIEW MORE DEBUG ===');
    console.log('Previous Session ID:', previousSessionId);
    console.log('Current Session object:', session);
    
    try {
      setIsReviewingMore(true);
      toast.loading('Đang tải từ cần ôn thêm...', { id: 'review-more' });
      
      console.log('Calling reviewService.reviewMore with sessionId:', previousSessionId);
      const data = await reviewService.reviewMore(previousSessionId, 30);
      console.log('Review More Response:', data);
      
      if (!data || !data.questions || data.questions.length === 0) {
        console.log('No more words to review');
        toast.success('Không còn từ nào cần ôn thêm! Bạn đã hoàn thành tốt lắm! 🎉', { id: 'review-more' });
        return;
      }
      
      console.log(`Loaded ${data.questions.length} words for review more`);
      
      // Reset state for new session
      setSession(data);
      setCurrentQuestionIndex(0);
      setAnswers([]);
      setShowSummary(false);
      setShowSelfAssessment(false);
      setSessionResult(null);
      
      toast.success(`Đã tải ${data.questions.length} từ cần ôn thêm`, { id: 'review-more' });
    } catch (error) {
      console.error('=== REVIEW MORE ERROR ===');
      console.error('Error object:', error);
      console.error('Error response:', error.response);
      console.error('Error message:', error.message);
      console.error('Error userMessage:', error.userMessage);
      toast.error(error.userMessage || 'Không thể tải từ cần ôn thêm', { id: 'review-more' });
    } finally {
      setIsReviewingMore(false);
    }
  };

  const handleBack = () => {
    if (answers.length > 0) {
      const confirmLeave = window.confirm(
        'Bạn đã trả lời ' + answers.length + ' câu. Bạn có chắc muốn thoát?'
      );
      if (!confirmLeave) return;
    }
    navigate('/student/vocabulary');
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  if (showSummary && sessionResult) {
    if (showSelfAssessment) {
      return (
        <SelfAssessment
          sessionResult={sessionResult}
          onComplete={handleSelfAssessmentComplete}
        />
      );
    }
    
    return (
      <SessionSummary
        result={sessionResult}
        sessionId={session?.id}
        onContinue={() => setShowSelfAssessment(true)}
        onFinish={() => navigate('/student/vocabulary')}
        onReviewMore={handleReviewMore}
      />
    );
  }

  if (!session || !session.questions || session.questions.length === 0) {
    return (
      <div className="text-center py-12">
        <p className="text-gray-600 mb-4">Không có câu hỏi nào</p>
        <button onClick={() => navigate('/student/vocabulary')} className="btn-primary">
          Quay lại
        </button>
      </div>
    );
  }

  const currentQuestion = session.questions[currentQuestionIndex];
  const progress = ((currentQuestionIndex + 1) / session.questions.length) * 100;

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <button
          onClick={handleBack}
          className="flex items-center text-gray-600 hover:text-gray-900"
        >
          <ArrowLeftIcon className="w-5 h-5 mr-2" />
          Quay lại
        </button>
        <div className="flex items-center space-x-4">
          <div className="flex items-center text-gray-600">
            <ClockIcon className="w-5 h-5 mr-1" />
            <span className="text-sm font-medium">
              {currentQuestionIndex + 1} / {session.questions.length}
            </span>
          </div>
        </div>
      </div>

      {/* Progress Bar */}
      <div className="card">
        <div className="flex items-center justify-between text-sm text-gray-600 mb-2">
          <span>Tiến độ ôn tập</span>
          <span>{Math.round(progress)}%</span>
        </div>
        <div className="w-full bg-gray-200 rounded-full h-3">
          <div
            className="bg-gradient-to-r from-purple-500 to-pink-500 h-3 rounded-full transition-all duration-500"
            style={{ width: `${progress}%` }}
          ></div>
        </div>
      </div>

      {/* Question */}
      <div>
        {currentQuestion.type === 'MC_MEANING' && (
          <MCQuestion key={currentQuestion.id} question={currentQuestion} onAnswer={handleAnswer} />
        )}
        {currentQuestion.type === 'VI_TO_EN' && (
          <MCQuestion key={currentQuestion.id} question={currentQuestion} onAnswer={handleAnswer} />
        )}
        {currentQuestion.type === 'LISTEN_WRITE' && (
          <ListenWriteQuestion key={currentQuestion.id} question={currentQuestion} onAnswer={handleAnswer} />
        )}
        {currentQuestion.type === 'FILL_BLANK' && (
          <ListenWriteQuestion key={currentQuestion.id} question={currentQuestion} onAnswer={handleAnswer} />
        )}
        {currentQuestion.type === 'MATCHING' && (
          <MatchingQuestion key={currentQuestion.id} question={currentQuestion} onAnswer={handleAnswer} />
        )}
        {currentQuestion.type === 'SPEED_REVIEW' && (
          <SpeedReviewQuestion key={currentQuestion.id} question={currentQuestion} onAnswer={handleAnswer} />
        )}
        {currentQuestion.type === 'NEGATIVE_RECOGNITION' && (
          <MCQuestion key={currentQuestion.id} question={currentQuestion} onAnswer={handleAnswer} />
        )}
      </div>
    </div>
  );
};

export default ReviewSession;
