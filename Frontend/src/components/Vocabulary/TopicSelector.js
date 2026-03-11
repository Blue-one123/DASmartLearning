import React, { useState, useEffect } from 'react';
import { CheckCircleIcon } from '@heroicons/react/24/solid';
import { BookOpenIcon } from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import learningService from '../../services/learningService';
import { useAuth } from '../../context/AuthContext';

const TopicSelector = ({ levelId, selectedTopic, onSelectTopic }) => {
  const { user } = useAuth();
  const [topics, setTopics] = useState([]);
  const [loading, setLoading] = useState(true);
  const [topicProgress, setTopicProgress] = useState({});

  useEffect(() => {
    if (levelId) {
      fetchTopics();
    }
  }, [levelId]);

  const fetchTopics = async () => {
    try {
      setLoading(true);
      const data = await learningService.getActiveTopicsByLevel(levelId);
      setTopics(data);
      
      // Fetch progress for each topic
      if (user?.id) {
        const progressPromises = data.map(topic =>
          learningService.getLearningProgress(user.id, levelId, topic.id)
            .then(progress => ({ topicId: topic.id, progress }))
            .catch(() => ({ topicId: topic.id, progress: null }))
        );
        const progressResults = await Promise.all(progressPromises);
        const progressMap = {};
        progressResults.forEach(({ topicId, progress }) => {
          progressMap[topicId] = progress;
        });
        setTopicProgress(progressMap);
      }
    } catch (error) {
      console.error('Error fetching topics:', error);
      toast.error('Không thể tải danh sách chủ đề');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-8">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  if (topics.length === 0) {
    return (
      <div className="text-center py-8 text-gray-500">
        <BookOpenIcon className="w-12 h-12 mx-auto mb-2 text-gray-400" />
        <p>Chưa có chủ đề nào cho cấp độ này</p>
      </div>
    );
  }

  return (
    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
      {topics.map((topic) => {
        const isSelected = selectedTopic?.id === topic.id;
        const progress = topicProgress[topic.id];
        const progressPercentage = progress?.progressPercentage || 0;

        return (
          <div
            key={topic.id}
            onClick={() => onSelectTopic(topic)}
            className={`relative rounded-xl cursor-pointer transition-all duration-200 overflow-hidden ${
              isSelected
                ? 'ring-4 ring-primary-500 shadow-lg scale-105'
                : 'hover:shadow-md hover:scale-102 border-2 border-gray-200'
            }`}
          >
            {/* Selected Indicator */}
            {isSelected && (
              <div className="absolute top-3 right-3 z-10">
                <CheckCircleIcon className="w-6 h-6 text-primary-600 bg-white rounded-full" />
              </div>
            )}

            {/* Topic Image */}
            {topic.imageUrl ? (
              <div className="h-32 bg-gray-200 overflow-hidden">
                <img
                  src={topic.imageUrl}
                  alt={topic.name}
                  className="w-full h-full object-cover"
                  onError={(e) => {
                    e.target.style.display = 'none';
                    e.target.parentElement.innerHTML = '<div class="w-full h-full flex items-center justify-center bg-gradient-to-br from-blue-400 to-purple-400 text-white text-4xl">📚</div>';
                  }}
                />
              </div>
            ) : (
              <div className="h-32 bg-gradient-to-br from-blue-400 to-purple-400 flex items-center justify-center text-white text-4xl">
                📚
              </div>
            )}

            {/* Topic Info */}
            <div className="p-4">
              <h3 className="text-lg font-bold text-gray-900 mb-1">
                {topic.name}
              </h3>
              {topic.description && (
                <p className="text-sm text-gray-600 mb-3 line-clamp-2">
                  {topic.description}
                </p>
              )}

              {/* Vocabulary Count */}
              {topic.vocabularyCount !== undefined && (
                <div className="text-xs text-gray-500 mb-3">
                  {topic.vocabularyCount} từ vựng
                </div>
              )}

              {/* Progress Bar */}
              {progress && (
                <div className="mb-3">
                  <div className="flex items-center justify-between text-xs text-gray-600 mb-1">
                    <span>Tiến độ</span>
                    <span>{progressPercentage.toFixed(0)}%</span>
                  </div>
                  <div className="w-full bg-gray-200 rounded-full h-2">
                    <div
                      className="bg-gradient-to-r from-green-400 to-blue-500 h-2 rounded-full transition-all duration-500"
                      style={{ width: `${progressPercentage}%` }}
                    ></div>
                  </div>
                  <div className="flex items-center justify-between text-xs text-gray-500 mt-1">
                    <span>{progress.learnedWords || 0} đã học</span>
                    <span>{progress.masteredWords || 0} thành thạo</span>
                  </div>
                </div>
              )}

              {/* Selection Button */}
              <button
                className={`w-full py-2 px-4 rounded-lg font-medium transition-colors text-sm ${
                  isSelected
                    ? 'bg-primary-600 text-white'
                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                }`}
              >
                {isSelected ? 'Đã chọn' : 'Chọn chủ đề'}
              </button>
            </div>
          </div>
        );
      })}
    </div>
  );
};

export default TopicSelector;
