import { useState, useEffect } from 'react';
import {
  BookOpenIcon,
  ChartBarIcon,
  ExclamationTriangleIcon,
} from '@heroicons/react/24/outline';
import { Bar, Doughnut } from 'react-chartjs-2';
import statisticsService from '../../services/statisticsService';
import subjectService from '../../services/subjectService';
import toast from 'react-hot-toast';
import SkeletonLoader from '../Common/SkeletonLoader';

/**
 * TopicStatsChart - Biểu đồ thống kê theo chủ đề
 * Requirements: 8.3
 */
const TopicStatsChart = ({ topicId: propTopicId, subjectId: propSubjectId }) => {
  const [topicStats, setTopicStats] = useState(null);
  const [loading, setLoading] = useState(false);
  const [subjects, setSubjects] = useState([]);
  const [topics, setTopics] = useState([]);
  const [selectedSubject, setSelectedSubject] = useState(propSubjectId || '');
  const [selectedTopic, setSelectedTopic] = useState(propTopicId || '');

  useEffect(() => {
    fetchSubjects();
  }, []);

  useEffect(() => {
    if (selectedSubject) {
      fetchTopics(selectedSubject);
    } else {
      setTopics([]);
      setSelectedTopic('');
    }
  }, [selectedSubject]);

  useEffect(() => {
    if (selectedTopic) {
      fetchTopicStatistics(selectedTopic);
    } else {
      setTopicStats(null);
    }
  }, [selectedTopic]);

  const fetchSubjects = async () => {
    try {
      const response = await subjectService.getAllSubjects();
      setSubjects(response.data || []);
    } catch (error) {
      console.error('Error fetching subjects:', error);
    }
  };

  const fetchTopics = async (subjectId) => {
    try {
      const response = await subjectService.getSubjectTopics(subjectId);
      setTopics(response.data || []);
    } catch (error) {
      console.error('Error fetching topics:', error);
    }
  };

  const fetchTopicStatistics = async (topicId) => {
    try {
      setLoading(true);
      const response = await statisticsService.getTopicStatistics(topicId);
      setTopicStats(response.data);
    } catch (error) {
      console.error('Error fetching topic statistics:', error);
      toast.error(error.userMessage || 'Không thể tải thống kê chủ đề');
      setTopicStats(null);
    } finally {
      setLoading(false);
    }
  };

  // Prepare chart data for question statistics within topic
  const getQuestionStatsChartData = () => {
    if (!topicStats?.questionStatistics?.length) return null;

    const questions = topicStats.questionStatistics.slice(0, 10);
    return {
      labels: questions.map((q, i) => `Câu ${i + 1}`),
      datasets: [
        {
          label: 'Tỷ lệ sai (%)',
          data: questions.map(q => q.incorrectPercentage || 0),
          backgroundColor: questions.map(q => {
            const pct = q.incorrectPercentage || 0;
            if (pct <= 30) return 'rgba(34, 197, 94, 0.8)';
            if (pct <= 60) return 'rgba(245, 158, 11, 0.8)';
            return 'rgba(239, 68, 68, 0.8)';
          }),
          borderWidth: 1,
        },
      ],
    };
  };

  // Prepare doughnut chart for correct/incorrect ratio
  const getCorrectIncorrectData = () => {
    if (!topicStats) return null;

    return {
      labels: ['Trả lời đúng', 'Trả lời sai'],
      datasets: [
        {
          data: [
            topicStats.correctAttempts || 0,
            topicStats.incorrectAttempts || 0,
          ],
          backgroundColor: [
            'rgba(34, 197, 94, 0.8)',
            'rgba(239, 68, 68, 0.8)',
          ],
          borderColor: [
            'rgb(34, 197, 94)',
            'rgb(239, 68, 68)',
          ],
          borderWidth: 1,
        },
      ],
    };
  };

  const barChartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: false,
      },
      title: {
        display: true,
        text: 'Tỷ lệ trả lời sai theo câu hỏi',
        font: {
          size: 14,
          weight: 'bold',
        },
      },
      tooltip: {
        callbacks: {
          label: (context) => {
            const question = topicStats?.questionStatistics?.[context.dataIndex];
            return [
              `Tỷ lệ sai: ${context.raw.toFixed(1)}%`,
              `Tổng lượt: ${question?.totalAttempts || 0}`,
            ];
          },
        },
      },
    },
    scales: {
      y: {
        beginAtZero: true,
        max: 100,
        ticks: {
          callback: (value) => `${value}%`,
        },
      },
    },
  };

  const doughnutOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
      },
    },
  };

  return (
    <div className="space-y-6">
      {/* Topic Selection */}
      <div className="card">
        <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
          <BookOpenIcon className="w-5 h-5 text-primary-600" />
          Thống kê theo chủ đề
        </h3>
        
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Môn học
            </label>
            <select
              value={selectedSubject}
              onChange={(e) => setSelectedSubject(e.target.value)}
              className="input"
            >
              <option value="">-- Chọn môn học --</option>
              {subjects.map((subject) => (
                <option key={subject.id} value={subject.id}>
                  {subject.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Chủ đề
            </label>
            <select
              value={selectedTopic}
              onChange={(e) => setSelectedTopic(e.target.value)}
              className="input"
              disabled={!selectedSubject}
            >
              <option value="">-- Chọn chủ đề --</option>
              {topics.map((topic) => (
                <option key={topic.id} value={topic.id}>
                  {topic.name}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Loading State */}
      {loading && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <SkeletonLoader type="chart" count={2} />
        </div>
      )}

      {/* No Topic Selected */}
      {!loading && !selectedTopic && (
        <div className="card text-center py-12">
          <ChartBarIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
          <p className="text-gray-500">Vui lòng chọn chủ đề để xem thống kê</p>
        </div>
      )}

      {/* Topic Statistics */}
      {!loading && topicStats && (
        <>
          {/* Summary Stats */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            <div className="card bg-blue-50 border-blue-200">
              <p className="text-sm text-blue-600 font-medium">Tổng câu hỏi</p>
              <p className="text-2xl font-bold text-blue-900">
                {topicStats.totalQuestions || 0}
              </p>
            </div>
            <div className="card bg-purple-50 border-purple-200">
              <p className="text-sm text-purple-600 font-medium">Tổng lượt trả lời</p>
              <p className="text-2xl font-bold text-purple-900">
                {topicStats.totalAttempts || 0}
              </p>
            </div>
            <div className="card bg-green-50 border-green-200">
              <p className="text-sm text-green-600 font-medium">Trả lời đúng</p>
              <p className="text-2xl font-bold text-green-900">
                {topicStats.correctAttempts || 0}
              </p>
            </div>
            <div className="card bg-red-50 border-red-200">
              <p className="text-sm text-red-600 font-medium">Tỷ lệ sai TB</p>
              <p className="text-2xl font-bold text-red-900">
                {(topicStats.averageIncorrectPercentage || 0).toFixed(1)}%
              </p>
            </div>
          </div>

          {/* Charts */}
          {topicStats.totalAttempts > 0 ? (
            <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
              {/* Correct/Incorrect Ratio */}
              <div className="card">
                <h4 className="text-md font-semibold text-gray-900 mb-4">
                  Tỷ lệ đúng/sai
                </h4>
                <div className="h-64">
                  <Doughnut data={getCorrectIncorrectData()} options={doughnutOptions} />
                </div>
              </div>

              {/* Question Stats Bar Chart */}
              {topicStats.questionStatistics?.length > 0 && (
                <div className="card">
                  <div className="h-72">
                    <Bar data={getQuestionStatsChartData()} options={barChartOptions} />
                  </div>
                </div>
              )}
            </div>
          ) : (
            <div className="card text-center py-8">
              <ExclamationTriangleIcon className="w-12 h-12 mx-auto text-yellow-400 mb-3" />
              <p className="text-gray-500">Chưa có dữ liệu trả lời cho chủ đề này</p>
            </div>
          )}

          {/* Question Details Table */}
          {topicStats.questionStatistics?.length > 0 && (
            <div className="card">
              <h4 className="text-md font-semibold text-gray-900 mb-4">
                Chi tiết câu hỏi trong chủ đề
              </h4>
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Câu hỏi
                      </th>
                      <th className="px-4 py-3 text-center text-xs font-medium text-gray-500 uppercase">
                        Độ khó
                      </th>
                      <th className="px-4 py-3 text-center text-xs font-medium text-gray-500 uppercase">
                        Lượt trả lời
                      </th>
                      <th className="px-4 py-3 text-center text-xs font-medium text-gray-500 uppercase">
                        Tỷ lệ sai
                      </th>
                    </tr>
                  </thead>
                  <tbody className="bg-white divide-y divide-gray-200">
                    {topicStats.questionStatistics.map((q, index) => (
                      <tr key={q.questionId || index} className="hover:bg-gray-50">
                        <td className="px-4 py-3 text-sm text-gray-900">
                          <div className="max-w-md truncate">
                            {q.questionContent || `Câu hỏi #${q.questionId}`}
                          </div>
                        </td>
                        <td className="px-4 py-3 text-center">
                          <span className={`inline-flex px-2 py-1 text-xs font-medium rounded-full ${
                            q.difficulty === 'EASY' ? 'bg-green-100 text-green-800' :
                            q.difficulty === 'MEDIUM' ? 'bg-yellow-100 text-yellow-800' :
                            'bg-red-100 text-red-800'
                          }`}>
                            {q.difficulty === 'EASY' ? 'Dễ' :
                             q.difficulty === 'MEDIUM' ? 'TB' : 'Khó'}
                          </span>
                        </td>
                        <td className="px-4 py-3 text-center text-sm text-gray-600">
                          {q.totalAttempts || 0}
                        </td>
                        <td className="px-4 py-3 text-center">
                          <span className={`font-medium ${
                            (q.incorrectPercentage || 0) <= 30 ? 'text-green-600' :
                            (q.incorrectPercentage || 0) <= 60 ? 'text-yellow-600' :
                            'text-red-600'
                          }`}>
                            {(q.incorrectPercentage || 0).toFixed(1)}%
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default TopicStatsChart;
