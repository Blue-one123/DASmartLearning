import React, { useState, useEffect } from 'react';
import { CheckCircleIcon } from '@heroicons/react/24/solid';
import { AcademicCapIcon } from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import learningService from '../../services/learningService';

const LevelSelector = ({ selectedLevel, onSelectLevel }) => {
  const [levels, setLevels] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchLevels();
  }, []);

  const fetchLevels = async () => {
    try {
      setLoading(true);
      const data = await learningService.getActiveLevels();
      setLevels(data);
    } catch (error) {
      console.error('Error fetching levels:', error);
      toast.error('Không thể tải danh sách cấp độ');
    } finally {
      setLoading(false);
    }
  };

  const getLevelIcon = (code) => {
    const icons = {
      'CAP1': '🎓',
      'CAP2': '📚',
      'TOEIC': '🏆'
    };
    return icons[code] || '📖';
  };

  const getLevelColor = (code) => {
    const colors = {
      'CAP1': 'from-blue-400 to-blue-600',
      'CAP2': 'from-green-400 to-green-600',
      'TOEIC': 'from-purple-400 to-purple-600'
    };
    return colors[code] || 'from-gray-400 to-gray-600';
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-8">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  if (levels.length === 0) {
    return (
      <div className="text-center py-8 text-gray-500">
        <AcademicCapIcon className="w-12 h-12 mx-auto mb-2 text-gray-400" />
        <p>Chưa có cấp độ nào</p>
      </div>
    );
  }

  return (
    <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
      {levels.map((level) => {
        const isSelected = selectedLevel?.id === level.id;
        return (
          <div
            key={level.id}
            onClick={() => onSelectLevel(level)}
            className={`relative p-6 rounded-xl cursor-pointer transition-all duration-200 ${
              isSelected
                ? 'ring-4 ring-primary-500 shadow-lg scale-105'
                : 'hover:shadow-md hover:scale-102 border-2 border-gray-200'
            }`}
          >
            {/* Selected Indicator */}
            {isSelected && (
              <div className="absolute top-3 right-3">
                <CheckCircleIcon className="w-6 h-6 text-primary-600" />
              </div>
            )}

            {/* Level Icon */}
            <div className={`w-16 h-16 mx-auto mb-4 rounded-full bg-gradient-to-br ${getLevelColor(level.code)} flex items-center justify-center text-3xl`}>
              {getLevelIcon(level.code)}
            </div>

            {/* Level Info */}
            <div className="text-center">
              <h3 className="text-lg font-bold text-gray-900 mb-1">
                {level.name}
              </h3>
              <p className="text-sm text-gray-600 mb-3">
                {level.description}
              </p>
              {level.topicCount !== undefined && (
                <div className="text-xs text-gray-500">
                  {level.topicCount} chủ đề • {level.vocabularyCount || 0} từ
                </div>
              )}
            </div>

            {/* Selection Button */}
            <div className="mt-4">
              <button
                className={`w-full py-2 px-4 rounded-lg font-medium transition-colors ${
                  isSelected
                    ? 'bg-primary-600 text-white'
                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                }`}
              >
                {isSelected ? 'Đã chọn' : 'Chọn cấp độ'}
              </button>
            </div>
          </div>
        );
      })}
    </div>
  );
};

export default LevelSelector;
