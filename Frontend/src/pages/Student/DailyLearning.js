import React, { useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  ArrowLeftIcon,
  CheckCircleIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import learningService from '../../services/learningService';
import WordCard from '../../components/Vocabulary/WordCard';
import DifficultyRating from '../../components/Vocabulary/DifficultyRating';

const DailyLearning = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const { levelId, topicId } = location.state || {};

  const [loading, setLoading] = useState(true);
  const [words, setWords] = useState([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [completedWords, setCompletedWords] = useState([]);

  useEffect(() => {
    if (!levelId || !topicId) {
      toast.error('Thiếu thông tin cấp độ hoặc chủ đề');
      navigate('/student/vocabulary');
      return;
    }
    fetchDailyWords();
  }, [levelId, topicId, user]);

  const fetchDailyWords = async () => {
    try {
      setLoading(true);
      const data = await learningService.getDailyLearningWords({
        levelId,
        topicId,
        count: 25
      });
      if (data.length === 0) {
        toast.success('Bạn đã học hết từ trong chủ đề này!');
        navigate('/student/vocabulary');
        return;
      }
      setWords(data);
    } catch (error) {
      console.error('Error fetching daily words:', error);
      toast.error('Không thể tải danh sách từ vựng');
      navigate('/student/vocabulary');
    } finally {
      setLoading(false);
    }
  };

  const handleDifficultyRating = async (difficulty) => {
    const currentWord = words[currentIndex];
    
    try {
      await learningService.recordLearning({
        vocabularyId: currentWord.id,
        userDifficulty: difficulty
      });
      
      setCompletedWords([...completedWords, currentWord.id]);
      
      if (currentIndex < words.length - 1) {
        setCurrentIndex(currentIndex + 1);
      } else {
        // Completed all words
        toast.success('Chúc mừng! Bạn đã hoàn thành 25 từ hôm nay! 🎉');
        navigate('/student/vocabulary');
      }
    } catch (error) {
      console.error('Error recording learning:', error);
      toast.error('Không thể lưu tiến độ học tập');
    }
  };

  const handleBack = () => {
    if (completedWords.length > 0) {
      const confirmLeave = window.confirm(
        'Bạn đã học được ' + completedWords.length + ' từ. Bạn có chắc muốn thoát?'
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

  if (words.length === 0) {
    return (
      <div className="text-center py-12">
        <CheckCircleIcon className="w-16 h-16 mx-auto mb-4 text-green-500" />
        <h2 className="text-2xl font-bold text-gray-900 mb-2">
          Hoàn thành!
        </h2>
        <p className="text-gray-600 mb-4">
          Bạn đã học hết từ trong chủ đề này
        </p>
        <button onClick={() => navigate('/student/vocabulary')} className="btn-primary">
          Quay lại
        </button>
      </div>
    );
  }

  const currentWord = words[currentIndex];
  const progress = ((currentIndex + 1) / words.length) * 100;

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
        <div className="text-sm font-medium text-gray-600">
          {currentIndex + 1} / {words.length}
        </div>
      </div>

      {/* Progress Bar */}
      <div className="card">
        <div className="flex items-center justify-between text-sm text-gray-600 mb-2">
          <span>Tiến độ học tập</span>
          <span>{Math.round(progress)}%</span>
        </div>
        <div className="w-full bg-gray-200 rounded-full h-3">
          <div
            className="bg-gradient-to-r from-blue-500 to-purple-500 h-3 rounded-full transition-all duration-500"
            style={{ width: `${progress}%` }}
          ></div>
        </div>
      </div>

      {/* Word Card */}
      <WordCard word={currentWord} />

      {/* Difficulty Rating */}
      <div className="card">
        <h3 className="text-lg font-semibold text-gray-900 mb-4 text-center">
          Từ này khó như thế nào với bạn?
        </h3>
        <DifficultyRating onRate={handleDifficultyRating} />
      </div>

      {/* Tips */}
      <div className="card bg-blue-50 border-blue-200">
        <div className="flex items-start space-x-3">
          <div className="text-2xl">💡</div>
          <div>
            <h4 className="font-semibold text-gray-900 mb-1">Mẹo học tập</h4>
            <p className="text-sm text-gray-700">
              Đánh giá độ khó giúp hệ thống lên lịch ôn tập phù hợp. 
              Từ khó sẽ được ôn tập thường xuyên hơn!
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default DailyLearning;
