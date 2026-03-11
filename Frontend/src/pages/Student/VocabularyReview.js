import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  BookOpenIcon,
  AcademicCapIcon,
  ChartBarIcon,
  PlayIcon,
  ClockIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import learningService from '../../services/learningService';
import reviewService from '../../services/reviewService';
import LevelSelector from '../../components/Vocabulary/LevelSelector';
import TopicSelector from '../../components/Vocabulary/TopicSelector';

const VocabularyReview = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [selectedLevel, setSelectedLevel] = useState(null);
  const [selectedTopic, setSelectedTopic] = useState(null);
  const [progress, setProgress] = useState(null);
  const [wordsForReview, setWordsForReview] = useState(0);

  useEffect(() => {
    setLoading(false);
  }, []);

  useEffect(() => {
    if (selectedLevel && selectedTopic && user?.id) {
      fetchProgress();
      fetchWordsForReview();
    }
  }, [selectedLevel, selectedTopic, user]);

  const fetchProgress = async () => {
    try {
      const data = await learningService.getLearningProgress({
        levelId: selectedLevel.id,
        topicId: selectedTopic.id
      });
      setProgress(data);
    } catch (error) {
      console.error('Error fetching progress:', error);
    }
  };

  const fetchWordsForReview = async () => {
    try {
      const words = await reviewService.getWordsForReview(20);
      setWordsForReview(words.length);
    } catch (error) {
      console.error('Error fetching words for review:', error);
      setWordsForReview(0);
    }
  };

  const handleStartLearning = () => {
    if (!selectedLevel || !selectedTopic) {
      toast.error('Vui lòng chọn cấp độ và chủ đề');
      return;
    }
    navigate('/student/vocabulary/daily-learning', {
      state: { levelId: selectedLevel.id, topicId: selectedTopic.id }
    });
  };

  const handleStartReview = () => {
    if (!selectedLevel || !selectedTopic) {
      toast.error('Vui lòng chọn cấp độ và chủ đề');
      return;
    }
    // Backend will check if there are words to review
    navigate('/student/vocabulary/review-session', {
      state: { levelId: selectedLevel.id, topicId: selectedTopic.id }
    });
  };

  const handleViewProgress = () => {
    navigate('/student/vocabulary/progress');
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="card bg-gradient-to-r from-blue-500 to-purple-500 text-white">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold mb-2">
              Ôn tập Từ vựng 📚
            </h1>
            <p className="text-blue-100">
              Học 25 từ mới mỗi ngày và ôn tập thông minh
            </p>
          </div>
          <BookOpenIcon className="w-16 h-16 text-white opacity-50" />
        </div>
      </div>

      {/* Level Selection */}
      <div className="card">
        <h2 className="text-xl font-semibold text-gray-900 mb-4 flex items-center">
          <AcademicCapIcon className="w-6 h-6 mr-2 text-primary-600" />
          Chọn cấp độ
        </h2>
        <LevelSelector
          selectedLevel={selectedLevel}
          onSelectLevel={setSelectedLevel}
        />
      </div>

      {/* Topic Selection */}
      {selectedLevel && (
        <div className="card">
          <h2 className="text-xl font-semibold text-gray-900 mb-4 flex items-center">
            <BookOpenIcon className="w-6 h-6 mr-2 text-primary-600" />
            Chọn chủ đề
          </h2>
          <TopicSelector
            levelId={selectedLevel.id}
            selectedTopic={selectedTopic}
            onSelectTopic={setSelectedTopic}
          />
        </div>
      )}

      {/* Progress Overview */}
      {selectedLevel && selectedTopic && progress && (
        <div className="card">
          <h2 className="text-xl font-semibold text-gray-900 mb-4 flex items-center">
            <ChartBarIcon className="w-6 h-6 mr-2 text-primary-600" />
            Tiến độ học tập
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div className="p-4 bg-blue-50 rounded-lg">
              <div className="text-sm text-gray-600 mb-1">Tổng số từ</div>
              <div className="text-2xl font-bold text-blue-600">
                {progress.totalWords || 0}
              </div>
            </div>
            <div className="p-4 bg-green-50 rounded-lg">
              <div className="text-sm text-gray-600 mb-1">Đã học</div>
              <div className="text-2xl font-bold text-green-600">
                {progress.learnedWords || 0}
              </div>
            </div>
            <div className="p-4 bg-purple-50 rounded-lg">
              <div className="text-sm text-gray-600 mb-1">Đã thành thạo</div>
              <div className="text-2xl font-bold text-purple-600">
                {progress.masteredWords || 0}
              </div>
            </div>
          </div>
          <div className="mt-4">
            <div className="flex items-center justify-between text-sm text-gray-600 mb-2">
              <span>Tiến độ</span>
              <span>{progress.progressPercentage?.toFixed(1) || 0}%</span>
            </div>
            <div className="w-full bg-gray-200 rounded-full h-3">
              <div
                className="bg-gradient-to-r from-blue-500 to-purple-500 h-3 rounded-full transition-all duration-500"
                style={{ width: `${progress.progressPercentage || 0}%` }}
              ></div>
            </div>
          </div>
        </div>
      )}

      {/* Action Buttons */}
      {selectedLevel && selectedTopic && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {/* Start Learning */}
          <div className="card hover:shadow-lg transition-shadow cursor-pointer" onClick={handleStartLearning}>
            <div className="flex items-start space-x-4">
              <div className="p-3 bg-blue-100 rounded-lg">
                <PlayIcon className="w-8 h-8 text-blue-600" />
              </div>
              <div className="flex-1">
                <h3 className="text-lg font-semibold text-gray-900 mb-1">
                  Học từ mới
                </h3>
                <p className="text-sm text-gray-600 mb-3">
                  Học 25 từ mới mỗi ngày với hình ảnh và phát âm
                </p>
                <button className="btn-primary w-full">
                  Bắt đầu học
                </button>
              </div>
            </div>
          </div>

          {/* Start Review */}
          <div className="card hover:shadow-lg transition-shadow cursor-pointer" onClick={handleStartReview}>
            <div className="flex items-start space-x-4">
              <div className="p-3 bg-purple-100 rounded-lg">
                <ClockIcon className="w-8 h-8 text-purple-600" />
              </div>
              <div className="flex-1">
                <h3 className="text-lg font-semibold text-gray-900 mb-1">
                  Ôn tập
                </h3>
                <p className="text-sm text-gray-600 mb-3">
                  {wordsForReview > 0 
                    ? `${wordsForReview} từ cần ôn tập hôm nay`
                    : 'Chưa có từ nào cần ôn tập'}
                </p>
                <button 
                  className="w-full btn-secondary"
                >
                  Bắt đầu ôn tập
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* View Progress Button */}
      {selectedLevel && selectedTopic && (
        <div className="card bg-gradient-to-r from-green-50 to-blue-50 border-green-200">
          <div className="flex items-center justify-between">
            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-1">
                Xem chi tiết tiến độ
              </h3>
              <p className="text-sm text-gray-600">
                Theo dõi tiến độ học tập và mức độ thành thạo của bạn
              </p>
            </div>
            <button onClick={handleViewProgress} className="btn-outline">
              Xem chi tiết
            </button>
          </div>
        </div>
      )}

      {/* Instructions */}
      {!selectedLevel && (
        <div className="card bg-blue-50 border-blue-200">
          <div className="flex items-start space-x-3">
            <BookOpenIcon className="w-6 h-6 text-blue-600 flex-shrink-0 mt-1" />
            <div>
              <h3 className="font-semibold text-gray-900 mb-2">
                Hướng dẫn sử dụng
              </h3>
              <ol className="list-decimal list-inside space-y-1 text-sm text-gray-700">
                <li>Chọn cấp độ phù hợp với trình độ của bạn</li>
                <li>Chọn chủ đề bạn muốn học</li>
                <li>Bắt đầu học 25 từ mới hoặc ôn tập từ đã học</li>
                <li>Hệ thống sẽ tự động lên lịch ôn tập thông minh</li>
              </ol>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default VocabularyReview;
