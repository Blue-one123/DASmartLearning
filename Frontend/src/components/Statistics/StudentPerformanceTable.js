import { useState, useEffect } from 'react';
import {
  UserIcon,
  MagnifyingGlassIcon,
  ChartBarIcon,
  CheckCircleIcon,
  XCircleIcon,
  AcademicCapIcon,
} from '@heroicons/react/24/outline';
import { Doughnut } from 'react-chartjs-2';
import statisticsService from '../../services/statisticsService';
import toast from 'react-hot-toast';
import SkeletonLoader from '../Common/SkeletonLoader';

/**
 * StudentPerformanceTable - Bảng hiệu suất học sinh
 * Requirements: 8.4
 */
const StudentPerformanceTable = ({ studentId: propStudentId }) => {
  const [studentStats, setStudentStats] = useState(null);
  const [loading, setLoading] = useState(false);
  const [searchId, setSearchId] = useState(propStudentId || '');
  const [inputId, setInputId] = useState(propStudentId || '');

  useEffect(() => {
    if (propStudentId) {
      fetchStudentStatistics(propStudentId);
    }
  }, [propStudentId]);

  const fetchStudentStatistics = async (studentId) => {
    if (!studentId) return;
    
    try {
      setLoading(true);
      const response = await statisticsService.getStudentStatistics(studentId);
      setStudentStats(response.data);
      setSearchId(studentId);
    } catch (error) {
      console.error('Error fetching student statistics:', error);
      toast.error(error.userMessage || 'Không thể tải thống kê học sinh');
      setStudentStats(null);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    if (inputId.trim()) {
      fetchStudentStatistics(inputId.trim());
    }
  };

  // Prepare doughnut chart data
  const getPerformanceChartData = () => {
    if (!studentStats) return null;

    return {
      labels: ['Trả lời đúng', 'Trả lời sai'],
      datasets: [
        {
          data: [
            studentStats.correctAnswers || 0,
            studentStats.incorrectAnswers || 0,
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

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
      },
    },
  };

  // Get difficulty badge color
  const getDifficultyBadge = (difficulty) => {
    const styles = {
      EASY: 'bg-green-100 text-green-800',
      MEDIUM: 'bg-yellow-100 text-yellow-800',
      HARD: 'bg-red-100 text-red-800',
    };
    const labels = {
      EASY: 'Dễ',
      MEDIUM: 'TB',
      HARD: 'Khó',
    };
    return (
      <span className={`inline-flex px-2 py-1 text-xs font-medium rounded-full ${styles[difficulty] || 'bg-gray-100 text-gray-800'}`}>
        {labels[difficulty] || difficulty}
      </span>
    );
  };

  return (
    <div className="space-y-6">
      {/* Search Form */}
      <div className="card">
        <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
          <UserIcon className="w-5 h-5 text-primary-600" />
          Thống kê theo học sinh
        </h3>
        
        <form onSubmit={handleSearch} className="flex gap-3">
          <div className="flex-1">
            <input
              type="text"
              value={inputId}
              onChange={(e) => setInputId(e.target.value)}
              placeholder="Nhập ID học sinh..."
              className="input"
            />
          </div>
          <button
            type="submit"
            disabled={loading || !inputId.trim()}
            className="btn btn-primary flex items-center gap-2"
          >
            <MagnifyingGlassIcon className="w-5 h-5" />
            Tìm kiếm
          </button>
        </form>
      </div>

      {/* Loading State */}
      {loading && (
        <div className="space-y-4">
          <SkeletonLoader type="stats-card" count={4} />
          <SkeletonLoader type="chart" count={1} />
        </div>
      )}

      {/* No Student Selected */}
      {!loading && !studentStats && !searchId && (
        <div className="card text-center py-12">
          <AcademicCapIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
          <p className="text-gray-500">Nhập ID học sinh để xem thống kê</p>
        </div>
      )}

      {/* Student Statistics */}
      {!loading && studentStats && (
        <>
          {/* Student Info Header */}
          <div className="card bg-gradient-to-r from-primary-50 to-blue-50 border-primary-200">
            <div className="flex items-center gap-4">
              <div className="w-16 h-16 bg-primary-500 rounded-full flex items-center justify-center">
                <UserIcon className="w-8 h-8 text-white" />
              </div>
              <div>
                <h3 className="text-xl font-bold text-gray-900">
                  {studentStats.studentName || 'Học sinh'}
                </h3>
                <p className="text-gray-600">
                  Mã học sinh: {studentStats.studentCode || studentStats.studentId}
                </p>
              </div>
            </div>
          </div>

          {/* Summary Stats */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            <div className="card bg-blue-50 border-blue-200">
              <div className="flex items-center gap-3">
                <ChartBarIcon className="w-8 h-8 text-blue-500" />
                <div>
                  <p className="text-sm text-blue-600 font-medium">Tổng câu trả lời</p>
                  <p className="text-2xl font-bold text-blue-900">
                    {studentStats.totalQuestionsAnswered || 0}
                  </p>
                </div>
              </div>
            </div>
            <div className="card bg-green-50 border-green-200">
              <div className="flex items-center gap-3">
                <CheckCircleIcon className="w-8 h-8 text-green-500" />
                <div>
                  <p className="text-sm text-green-600 font-medium">Trả lời đúng</p>
                  <p className="text-2xl font-bold text-green-900">
                    {studentStats.correctAnswers || 0}
                  </p>
                </div>
              </div>
            </div>
            <div className="card bg-red-50 border-red-200">
              <div className="flex items-center gap-3">
                <XCircleIcon className="w-8 h-8 text-red-500" />
                <div>
                  <p className="text-sm text-red-600 font-medium">Trả lời sai</p>
                  <p className="text-2xl font-bold text-red-900">
                    {studentStats.incorrectAnswers || 0}
                  </p>
                </div>
              </div>
            </div>
            <div className="card bg-purple-50 border-purple-200">
              <div className="flex items-center gap-3">
                <AcademicCapIcon className="w-8 h-8 text-purple-500" />
                <div>
                  <p className="text-sm text-purple-600 font-medium">Tỷ lệ đúng</p>
                  <p className="text-2xl font-bold text-purple-900">
                    {(studentStats.correctPercentage || 0).toFixed(1)}%
                  </p>
                </div>
              </div>
            </div>
          </div>

          {/* Performance Chart */}
          {studentStats.totalQuestionsAnswered > 0 && (
            <div className="card">
              <h4 className="text-md font-semibold text-gray-900 mb-4">
                Biểu đồ hiệu suất
              </h4>
              <div className="h-64 max-w-sm mx-auto">
                <Doughnut data={getPerformanceChartData()} options={chartOptions} />
              </div>
            </div>
          )}

          {/* Incorrect Questions Table */}
          {studentStats.incorrectQuestions?.length > 0 && (
            <div className="card">
              <h4 className="text-md font-semibold text-gray-900 mb-4 flex items-center gap-2">
                <XCircleIcon className="w-5 h-5 text-red-500" />
                Câu hỏi trả lời sai ({studentStats.incorrectQuestions.length})
              </h4>
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Câu hỏi
                      </th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Môn học
                      </th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Chủ đề
                      </th>
                      <th className="px-4 py-3 text-center text-xs font-medium text-gray-500 uppercase">
                        Độ khó
                      </th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Câu trả lời
                      </th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                        Đáp án đúng
                      </th>
                    </tr>
                  </thead>
                  <tbody className="bg-white divide-y divide-gray-200">
                    {studentStats.incorrectQuestions.map((q, index) => (
                      <tr key={q.questionId || index} className="hover:bg-gray-50">
                        <td className="px-4 py-3 text-sm text-gray-900">
                          <div className="max-w-xs truncate" title={q.questionContent}>
                            {q.questionContent || `Câu hỏi #${q.questionId}`}
                          </div>
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-600">
                          {q.subjectName || '-'}
                        </td>
                        <td className="px-4 py-3 text-sm text-gray-600">
                          {q.topicName || '-'}
                        </td>
                        <td className="px-4 py-3 text-center">
                          {getDifficultyBadge(q.difficulty)}
                        </td>
                        <td className="px-4 py-3 text-sm text-red-600">
                          <div className="max-w-xs truncate" title={q.studentAnswer}>
                            {q.studentAnswer || '-'}
                          </div>
                        </td>
                        <td className="px-4 py-3 text-sm text-green-600">
                          <div className="max-w-xs truncate" title={q.correctAnswer}>
                            {q.correctAnswer || '-'}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* No Incorrect Questions */}
          {studentStats.incorrectQuestions?.length === 0 && studentStats.totalQuestionsAnswered > 0 && (
            <div className="card text-center py-8 bg-green-50 border-green-200">
              <CheckCircleIcon className="w-12 h-12 mx-auto text-green-500 mb-3" />
              <p className="text-green-700 font-medium">
                Học sinh này chưa có câu trả lời sai nào!
              </p>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default StudentPerformanceTable;
