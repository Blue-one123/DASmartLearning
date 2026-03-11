import React, { useState, useEffect } from 'react';
import vocabularyService from '../../services/vocabularyService';
import { Bar, Pie } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement
} from 'chart.js';

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement
);

const VocabularyStatistics = () => {
  const [statistics, setStatistics] = useState(null);
  const [difficultWords, setDifficultWords] = useState([]);
  const [topicStats, setTopicStats] = useState([]);
  const [levels, setLevels] = useState([]);
  const [topics, setTopics] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  const [filters, setFilters] = useState({
    levelId: '',
    topicId: '',
    startDate: '',
    endDate: ''
  });

  useEffect(() => {
    loadLevelsAndTopics();
  }, []);

  useEffect(() => {
    loadStatistics();
  }, [filters]);

  const loadLevelsAndTopics = async () => {
    try {
      const [levelsRes, topicsRes] = await Promise.all([
        vocabularyService.getLevels(),
        vocabularyService.getTopics()
      ]);
      setLevels(levelsRes || []);
      setTopics(topicsRes || []);
    } catch (err) {
      console.error('Error loading levels/topics:', err);
    }
  };

  const loadStatistics = async () => {
    try {
      setLoading(true);
      const params = {};
      if (filters.levelId) params.levelId = filters.levelId;
      if (filters.topicId) params.topicId = filters.topicId;
      if (filters.startDate) params.startDate = filters.startDate;
      if (filters.endDate) params.endDate = filters.endDate;

      const [statsRes, difficultRes, topicStatsRes] = await Promise.all([
        vocabularyService.getVocabularyStatistics(params),
        vocabularyService.getDifficultWords(params),
        vocabularyService.getTopicStatistics(params)
      ]);

      setStatistics(statsRes || {});
      setDifficultWords(Array.isArray(difficultRes) ? difficultRes : []);
      setTopicStats(Array.isArray(topicStatsRes) ? topicStatsRes : []);
      setError(null);
    } catch (err) {
      console.error('Error loading statistics:', err);
      setError('Không thể tải thống kê: ' + (err.userMessage || err.message));
      // Set empty defaults on error
      setStatistics({});
      setDifficultWords([]);
      setTopicStats([]);
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (field, value) => {
    setFilters({ ...filters, [field]: value });
  };

  const getFilteredTopics = () => {
    if (!filters.levelId) return topics;
    return topics.filter(t => t.levelId === parseInt(filters.levelId));
  };

  // Chart data for difficult words
  const difficultWordsChartData = difficultWords && difficultWords.length > 0 ? {
    labels: difficultWords.slice(0, 10).map(w => w.word),
    datasets: [
      {
        label: 'Số lần sai',
        data: difficultWords.slice(0, 10).map(w => w.wrongCount),
        backgroundColor: 'rgba(239, 68, 68, 0.5)',
        borderColor: 'rgba(239, 68, 68, 1)',
        borderWidth: 1
      }
    ]
  } : null;

  // Chart data for topic statistics
  const topicStatsChartData = topicStats && topicStats.length > 0 ? {
    labels: topicStats.map(t => t.topicName),
    datasets: [
      {
        label: 'Tổng từ',
        data: topicStats.map(t => t.totalWords),
        backgroundColor: 'rgba(59, 130, 246, 0.5)',
        borderColor: 'rgba(59, 130, 246, 1)',
        borderWidth: 1
      },
      {
        label: 'Từ đã học',
        data: topicStats.map(t => t.learnedWords),
        backgroundColor: 'rgba(34, 197, 94, 0.5)',
        borderColor: 'rgba(34, 197, 94, 1)',
        borderWidth: 1
      }
    ]
  } : null;

  // Chart data for status distribution
  const statusDistributionData = statistics ? {
    labels: ['DRAFT', 'REVIEW', 'ACTIVE', 'ARCHIVED'],
    datasets: [
      {
        data: [
          statistics.draftCount || 0,
          statistics.reviewCount || 0,
          statistics.activeCount || 0,
          statistics.archivedCount || 0
        ],
        backgroundColor: [
          'rgba(156, 163, 175, 0.5)',
          'rgba(251, 191, 36, 0.5)',
          'rgba(34, 197, 94, 0.5)',
          'rgba(107, 114, 128, 0.5)'
        ],
        borderColor: [
          'rgba(156, 163, 175, 1)',
          'rgba(251, 191, 36, 1)',
          'rgba(34, 197, 94, 1)',
          'rgba(107, 114, 128, 1)'
        ],
        borderWidth: 1
      }
    ]
  } : null;

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'top'
      }
    }
  };

  if (loading && !statistics) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-500"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h2 className="text-2xl font-bold text-gray-900">Thống kê Từ vựng</h2>
        <p className="text-gray-600 mt-1">Phân tích và báo cáo về từ vựng</p>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg">
          {error}
        </div>
      )}

      {/* Filters */}
      <div className="bg-white rounded-lg shadow p-6">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">Bộ lọc</h3>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Cấp độ
            </label>
            <select
              value={filters.levelId}
              onChange={(e) => handleFilterChange('levelId', e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="">Tất cả</option>
              {levels.map((level) => (
                <option key={level.id} value={level.id}>
                  {level.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Chủ đề
            </label>
            <select
              value={filters.topicId}
              onChange={(e) => handleFilterChange('topicId', e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              disabled={!filters.levelId}
            >
              <option value="">Tất cả</option>
              {getFilteredTopics().map((topic) => (
                <option key={topic.id} value={topic.id}>
                  {topic.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Từ ngày
            </label>
            <input
              type="date"
              value={filters.startDate}
              onChange={(e) => handleFilterChange('startDate', e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Đến ngày
            </label>
            <input
              type="date"
              value={filters.endDate}
              onChange={(e) => handleFilterChange('endDate', e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
        </div>
      </div>

      {/* Summary Cards */}
      {statistics && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          <div className="bg-white rounded-lg shadow p-6">
            <div className="flex items-center">
              <div className="flex-shrink-0 bg-blue-500 rounded-md p-3">
                <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
                </svg>
              </div>
              <div className="ml-5 w-0 flex-1">
                <dl>
                  <dt className="text-sm font-medium text-gray-500 truncate">Tổng từ vựng</dt>
                  <dd className="text-2xl font-semibold text-gray-900">{statistics.totalWords || 0}</dd>
                </dl>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <div className="flex items-center">
              <div className="flex-shrink-0 bg-green-500 rounded-md p-3">
                <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
              <div className="ml-5 w-0 flex-1">
                <dl>
                  <dt className="text-sm font-medium text-gray-500 truncate">Từ hoạt động</dt>
                  <dd className="text-2xl font-semibold text-gray-900">{statistics.activeCount || 0}</dd>
                </dl>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <div className="flex items-center">
              <div className="flex-shrink-0 bg-yellow-500 rounded-md p-3">
                <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
              <div className="ml-5 w-0 flex-1">
                <dl>
                  <dt className="text-sm font-medium text-gray-500 truncate">Đang duyệt</dt>
                  <dd className="text-2xl font-semibold text-gray-900">{statistics.reviewCount || 0}</dd>
                </dl>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <div className="flex items-center">
              <div className="flex-shrink-0 bg-red-500 rounded-md p-3">
                <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                </svg>
              </div>
              <div className="ml-5 w-0 flex-1">
                <dl>
                  <dt className="text-sm font-medium text-gray-500 truncate">Từ khó</dt>
                  <dd className="text-2xl font-semibold text-gray-900">{difficultWords?.length || 0}</dd>
                </dl>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Status Distribution */}
        {statusDistributionData && (
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Phân bố trạng thái</h3>
            <div style={{ height: '300px' }}>
              <Pie data={statusDistributionData} options={chartOptions} />
            </div>
          </div>
        )}

        {/* Difficult Words */}
        {difficultWordsChartData && (
          <div className="bg-white rounded-lg shadow p-6">
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Top 10 từ khó nhất</h3>
            <div style={{ height: '300px' }}>
              <Bar data={difficultWordsChartData} options={chartOptions} />
            </div>
          </div>
        )}
      </div>

      {/* Topic Statistics */}
      {topicStatsChartData && (
        <div className="bg-white rounded-lg shadow p-6">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">Thống kê theo chủ đề</h3>
          <div style={{ height: '400px' }}>
            <Bar data={topicStatsChartData} options={chartOptions} />
          </div>
        </div>
      )}

      {/* Difficult Words Table */}
      {difficultWords && difficultWords.length > 0 && (
        <div className="bg-white rounded-lg shadow overflow-hidden">
          <div className="px-6 py-4 border-b border-gray-200">
            <h3 className="text-lg font-semibold text-gray-900">Danh sách từ khó</h3>
          </div>
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Từ
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Nghĩa
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Chủ đề
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Số lần sai
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Tỷ lệ sai
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {difficultWords.slice(0, 20).map((word, index) => (
                <tr key={index} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="text-sm font-medium text-gray-900">{word.word}</div>
                  </td>
                  <td className="px-6 py-4">
                    <div className="text-sm text-gray-900">{word.meaningVi}</div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="text-sm text-gray-900">{word.topicName}</div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="text-sm text-gray-900">{word.wrongCount}</div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="text-sm text-gray-900">
                      {word.totalAttempts > 0 
                        ? `${((word.wrongCount / word.totalAttempts) * 100).toFixed(1)}%`
                        : 'N/A'}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default VocabularyStatistics;
