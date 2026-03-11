import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  ArrowLeftIcon,
  ChartBarIcon,
  TrophyIcon,
  FireIcon,
  ClockIcon,
} from '@heroicons/react/24/outline';
import { Doughnut, Bar } from 'react-chartjs-2';
import '../../utils/chartConfig';
import toast from 'react-hot-toast';
import learningService from '../../services/learningService';

const VocabularyProgress = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [levels, setLevels] = useState([]);
  const [selectedLevel, setSelectedLevel] = useState(null);
  const [progressData, setProgressData] = useState(null);
  const [masteryBreakdown, setMasteryBreakdown] = useState(null);

  useEffect(() => {
    fetchLevels();
  }, []);

  useEffect(() => {
    if (selectedLevel && user?.id) {
      fetchProgressData();
    }
  }, [selectedLevel, user]);

  const fetchLevels = async () => {
    try {
      setLoading(true);
      const data = await learningService.getActiveLevels();
      setLevels(data);
      if (data.length > 0) {
        setSelectedLevel(data[0]);
      }
    } catch (error) {
      console.error('Error fetching levels:', error);
      toast.error('Không thể tải danh sách cấp độ');
    } finally {
      setLoading(false);
    }
  };

  const fetchProgressData = async () => {
    try {
      // Fetch overall progress for the level
      const progress = await learningService.getLearningProgress(
        user.id,
        selectedLevel.id,
        null // null for all topics in level
      );
      setProgressData(progress);

      // Calculate mastery breakdown
      const breakdown = {
        new: progress.newWords || 0,
        learning: progress.learningWords || 0,
        reviewing: progress.reviewingWords || 0,
        mastered: progress.masteredWords || 0,
      };
      setMasteryBreakdown(breakdown);
    } catch (error) {
      console.error('Error fetching progress data:', error);
      toast.error('Không thể tải dữ liệu tiến độ');
    }
  };

  const getMasteryChartData = () => {
    if (!masteryBreakdown) return null;

    return {
      labels: ['Chưa học', 'Đang học', 'Đang ôn tập', 'Đã thành thạo'],
      datasets: [
        {
          data: [
            masteryBreakdown.new,
            masteryBreakdown.learning,
            masteryBreakdown.reviewing,
            masteryBreakdown.mastered,
          ],
          backgroundColor: [
            'rgba(156, 163, 175, 0.8)', // gray
            'rgba(59, 130, 246, 0.8)',  // blue
            'rgba(251, 191, 36, 0.8)',  // yellow
            'rgba(34, 197, 94, 0.8)',   // green
          ],
          borderColor: [
            'rgba(156, 163, 175, 1)',
            'rgba(59, 130, 246, 1)',
            'rgba(251, 191, 36, 1)',
            'rgba(34, 197, 94, 1)',
          ],
          borderWidth: 2,
        },
      ],
    };
  };

  const getTopicProgressChartData = () => {
    if (!progressData || !progressData.topicProgress) return null;

    return {
      labels: progressData.topicProgress.map(t => t.topicName),
      datasets: [
        {
          label: 'Đã học',
          data: progressData.topicProgress.map(t => t.learnedWords),
          backgroundColor: 'rgba(59, 130, 246, 0.8)',
        },
        {
          label: 'Đã thành thạo',
          data: progressData.topicProgress.map(t => t.masteredWords),
          backgroundColor: 'rgba(34, 197, 94, 0.8)',
        },
      ],
    };
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  const masteryChartData = getMasteryChartData();
  const topicChartData = getTopicProgressChartData();

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <button
          onClick={() => navigate('/student/vocabulary')}
          className="flex items-center text-gray-600 hover:text-gray-900"
        >
          <ArrowLeftIcon className="w-5 h-5 mr-2" />
          Quay lại
        </button>
        <h1 className="text-2xl font-bold text-gray-900">Tiến độ học tập</h1>
        <div className="w-24"></div> {/* Spacer for centering */}
      </div>

      {/* Level Selector */}
      <div className="card">
        <label className="block text-sm font-medium text-gray-700 mb-2">
          Chọn cấp độ
        </label>
        <select
          value={selectedLevel?.id || ''}
          onChange={(e) => {
            const level = levels.find(l => l.id === parseInt(e.target.value));
            setSelectedLevel(level);
          }}
          className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
        >
          {levels.map((level) => (
            <option key={level.id} value={level.id}>
              {level.name}
            </option>
          ))}
        </select>
      </div>

      {/* Overall Stats */}
      {progressData && (
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <div className="card">
            <div className="flex items-center space-x-3">
              <div className="p-3 bg-blue-100 rounded-lg">
                <ChartBarIcon className="w-6 h-6 text-blue-600" />
              </div>
              <div>
                <p className="text-sm text-gray-600">Tổng từ</p>
                <p className="text-2xl font-bold text-gray-900">
                  {progressData.totalWords || 0}
                </p>
              </div>
            </div>
          </div>

          <div className="card">
            <div className="flex items-center space-x-3">
              <div className="p-3 bg-green-100 rounded-lg">
                <TrophyIcon className="w-6 h-6 text-green-600" />
              </div>
              <div>
                <p className="text-sm text-gray-600">Đã học</p>
                <p className="text-2xl font-bold text-gray-900">
                  {progressData.learnedWords || 0}
                </p>
              </div>
            </div>
          </div>

          <div className="card">
            <div className="flex items-center space-x-3">
              <div className="p-3 bg-purple-100 rounded-lg">
                <FireIcon className="w-6 h-6 text-purple-600" />
              </div>
              <div>
                <p className="text-sm text-gray-600">Thành thạo</p>
                <p className="text-2xl font-bold text-gray-900">
                  {progressData.masteredWords || 0}
                </p>
              </div>
            </div>
          </div>

          <div className="card">
            <div className="flex items-center space-x-3">
              <div className="p-3 bg-yellow-100 rounded-lg">
                <ClockIcon className="w-6 h-6 text-yellow-600" />
              </div>
              <div>
                <p className="text-sm text-gray-600">Tiến độ</p>
                <p className="text-2xl font-bold text-gray-900">
                  {progressData.progressPercentage?.toFixed(0) || 0}%
                </p>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Progress Bar */}
      {progressData && (
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Tiến độ tổng quan
          </h3>
          <div className="mb-2">
            <div className="flex items-center justify-between text-sm text-gray-600 mb-2">
              <span>Hoàn thành</span>
              <span>{progressData.progressPercentage?.toFixed(1) || 0}%</span>
            </div>
            <div className="w-full bg-gray-200 rounded-full h-4">
              <div
                className="bg-gradient-to-r from-blue-500 to-purple-500 h-4 rounded-full transition-all duration-500"
                style={{ width: `${progressData.progressPercentage || 0}%` }}
              ></div>
            </div>
          </div>
        </div>
      )}

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Mastery Level Breakdown */}
        {masteryChartData && (
          <div className="card">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">
              Phân bố mức độ thành thạo
            </h3>
            <div className="h-64 flex items-center justify-center">
              <Doughnut
                data={masteryChartData}
                options={{
                  responsive: true,
                  maintainAspectRatio: true,
                  plugins: {
                    legend: {
                      position: 'bottom',
                    },
                  },
                }}
              />
            </div>
          </div>
        )}

        {/* Topic Progress */}
        {topicChartData && (
          <div className="card">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">
              Tiến độ theo chủ đề
            </h3>
            <div className="h-64">
              <Bar
                data={topicChartData}
                options={{
                  responsive: true,
                  maintainAspectRatio: true,
                  plugins: {
                    legend: {
                      position: 'bottom',
                    },
                  },
                  scales: {
                    y: {
                      beginAtZero: true,
                    },
                  },
                }}
              />
            </div>
          </div>
        )}
      </div>

      {/* Mastery Details */}
      {masteryBreakdown && (
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Chi tiết mức độ thành thạo
          </h3>
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
            <div className="p-4 bg-gray-50 rounded-lg">
              <div className="text-sm text-gray-600 mb-1">Chưa học</div>
              <div className="text-2xl font-bold text-gray-700">
                {masteryBreakdown.new}
              </div>
              <div className="text-xs text-gray-500 mt-1">
                Từ chưa bắt đầu học
              </div>
            </div>
            <div className="p-4 bg-blue-50 rounded-lg">
              <div className="text-sm text-gray-600 mb-1">Đang học</div>
              <div className="text-2xl font-bold text-blue-600">
                {masteryBreakdown.learning}
              </div>
              <div className="text-xs text-gray-500 mt-1">
                Từ mới học gần đây
              </div>
            </div>
            <div className="p-4 bg-yellow-50 rounded-lg">
              <div className="text-sm text-gray-600 mb-1">Đang ôn tập</div>
              <div className="text-2xl font-bold text-yellow-600">
                {masteryBreakdown.reviewing}
              </div>
              <div className="text-xs text-gray-500 mt-1">
                Từ đang được ôn tập
              </div>
            </div>
            <div className="p-4 bg-green-50 rounded-lg">
              <div className="text-sm text-gray-600 mb-1">Đã thành thạo</div>
              <div className="text-2xl font-bold text-green-600">
                {masteryBreakdown.mastered}
              </div>
              <div className="text-xs text-gray-500 mt-1">
                Từ đã nhớ vững
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Motivational Message */}
      <div className="card bg-gradient-to-r from-blue-50 to-purple-50 border-blue-200">
        <div className="flex items-start space-x-3">
          <div className="text-3xl">🎯</div>
          <div>
            <h4 className="font-semibold text-gray-900 mb-1">
              Tiếp tục phát huy!
            </h4>
            <p className="text-sm text-gray-700">
              {progressData && progressData.progressPercentage >= 80
                ? 'Bạn đang làm rất tốt! Hãy tiếp tục duy trì phong độ này.'
                : progressData && progressData.progressPercentage >= 50
                ? 'Bạn đang tiến bộ tốt! Hãy học thêm để đạt mục tiêu.'
                : 'Hãy bắt đầu học từ mới mỗi ngày để cải thiện tiến độ!'}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default VocabularyProgress;
