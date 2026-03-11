import { useState, useEffect } from 'react';
import {
  UserGroupIcon,
  AcademicCapIcon,
  ChartBarIcon,
  CheckCircleIcon,
} from '@heroicons/react/24/outline';
import { Bar } from 'react-chartjs-2';
import teacherService from '../../services/teacherService';
import toast from 'react-hot-toast';
import StatsCard from './StatsCard';
import SkeletonLoader from '../Common/SkeletonLoader';

const StatisticsTab = ({ classroomId }) => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (classroomId) {
      fetchStats();
    }
  }, [classroomId]);

  const fetchStats = async () => {
    try {
      setLoading(true);
      const response = await teacherService.getClassroomStats(classroomId);
      setStats(response.data);
    } catch (error) {
      console.error('Error fetching stats:', error);
      
      // Handle specific error cases
      let errorMessage = 'Không thể tải thống kê';
      
      if (error.response?.status === 404) {
        errorMessage = 'Không tìm thấy lớp học';
      } else if (error.response?.status === 403) {
        errorMessage = 'Bạn không có quyền xem thống kê của lớp này';
      } else if (error.userMessage) {
        errorMessage = error.userMessage;
      }
      
      toast.error(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="space-y-6">
        {/* Stats Cards Skeleton */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <SkeletonLoader type="stats-card" count={4} />
        </div>
        {/* Chart Skeleton */}
        <SkeletonLoader type="chart" count={1} />
        {/* Additional Stats Skeleton */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <SkeletonLoader type="card" count={2} />
        </div>
      </div>
    );
  }

  if (!stats) {
    return (
      <div className="text-center py-12">
        <ChartBarIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
        <p className="text-gray-500">Không có dữ liệu thống kê</p>
      </div>
    );
  }

  // Prepare score distribution chart data
  const scoreDistributionData = {
    labels: ['0-20', '21-40', '41-60', '61-80', '81-100'],
    datasets: [
      {
        label: 'Số học sinh',
        data: [
          stats.scoreDistribution?.['0-20'] || 0,
          stats.scoreDistribution?.['21-40'] || 0,
          stats.scoreDistribution?.['41-60'] || 0,
          stats.scoreDistribution?.['61-80'] || 0,
          stats.scoreDistribution?.['81-100'] || 0,
        ],
        backgroundColor: [
          'rgba(239, 68, 68, 0.8)',
          'rgba(249, 115, 22, 0.8)',
          'rgba(245, 158, 11, 0.8)',
          'rgba(34, 197, 94, 0.8)',
          'rgba(59, 130, 246, 0.8)',
        ],
        borderColor: [
          'rgb(239, 68, 68)',
          'rgb(249, 115, 22)',
          'rgb(245, 158, 11)',
          'rgb(34, 197, 94)',
          'rgb(59, 130, 246)',
        ],
        borderWidth: 1,
      },
    ],
  };

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: false,
      },
      title: {
        display: true,
        text: 'Phân bố điểm số',
        font: {
          size: 16,
          weight: 'bold',
        },
      },
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: {
          stepSize: 1,
        },
      },
    },
  };

  return (
    <div className="space-y-6">
      {/* Key Metrics Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatsCard
          icon={UserGroupIcon}
          label="Tổng học sinh"
          value={stats.totalStudents || 0}
          colorVariant="blue"
        />
        <StatsCard
          icon={AcademicCapIcon}
          label="Điểm trung bình"
          value={stats.avgScore ? stats.avgScore.toFixed(1) : 'N/A'}
          colorVariant="green"
        />
        <StatsCard
          icon={ChartBarIcon}
          label="Tổng bài kiểm tra"
          value={stats.totalTests || 0}
          colorVariant="purple"
        />
        <StatsCard
          icon={CheckCircleIcon}
          label="Tỷ lệ hoàn thành"
          value={stats.completionRate ? `${stats.completionRate.toFixed(0)}%` : 'N/A'}
          colorVariant="orange"
        />
      </div>

      {/* Score Distribution Chart */}
      <div className="card">
        <div className="h-80">
          <Bar data={scoreDistributionData} options={chartOptions} />
        </div>
      </div>

      {/* Additional Stats */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Thống kê chi tiết
          </h3>
          <div className="space-y-3">
            <div className="flex items-center justify-between py-2 border-b border-gray-200">
              <span className="text-gray-600">Học sinh xuất sắc (≥80)</span>
              <span className="font-semibold text-green-600">
                {(stats.scoreDistribution?.['81-100'] || 0)} học sinh
              </span>
            </div>
            <div className="flex items-center justify-between py-2 border-b border-gray-200">
              <span className="text-gray-600">Học sinh khá (60-79)</span>
              <span className="font-semibold text-blue-600">
                {(stats.scoreDistribution?.['61-80'] || 0)} học sinh
              </span>
            </div>
            <div className="flex items-center justify-between py-2 border-b border-gray-200">
              <span className="text-gray-600">Học sinh trung bình (40-59)</span>
              <span className="font-semibold text-yellow-600">
                {(stats.scoreDistribution?.['41-60'] || 0)} học sinh
              </span>
            </div>
            <div className="flex items-center justify-between py-2">
              <span className="text-gray-600">Học sinh cần cải thiện (&lt;40)</span>
              <span className="font-semibold text-red-600">
                {((stats.scoreDistribution?.['0-20'] || 0) +
                  (stats.scoreDistribution?.['21-40'] || 0))}{' '}
                học sinh
              </span>
            </div>
          </div>
        </div>

        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Hiệu suất lớp học
          </h3>
          <div className="space-y-4">
            <div>
              <div className="flex items-center justify-between mb-2">
                <span className="text-sm text-gray-600">Tỷ lệ hoàn thành bài tập</span>
                <span className="text-sm font-semibold">
                  {stats.completionRate ? `${stats.completionRate.toFixed(0)}%` : 'N/A'}
                </span>
              </div>
              <div className="w-full bg-gray-200 rounded-full h-2">
                <div
                  className="bg-primary-600 h-2 rounded-full transition-all"
                  style={{ width: `${stats.completionRate || 0}%` }}
                ></div>
              </div>
            </div>

            <div>
              <div className="flex items-center justify-between mb-2">
                <span className="text-sm text-gray-600">Điểm trung bình</span>
                <span className="text-sm font-semibold">
                  {stats.avgScore ? `${stats.avgScore.toFixed(1)}/10` : 'N/A'}
                </span>
              </div>
              <div className="w-full bg-gray-200 rounded-full h-2">
                <div
                  className="bg-green-600 h-2 rounded-full transition-all"
                  style={{ width: `${(stats.avgScore || 0) * 10}%` }}
                ></div>
              </div>
            </div>

            <div className="mt-6 p-4 bg-blue-50 rounded-lg">
              <p className="text-sm text-blue-800">
                <strong>Gợi ý:</strong> Lớp học đang có hiệu suất{' '}
                {stats.avgScore >= 8
                  ? 'xuất sắc'
                  : stats.avgScore >= 6.5
                  ? 'tốt'
                  : stats.avgScore >= 5
                  ? 'trung bình'
                  : 'cần cải thiện'}
                . {stats.avgScore < 6.5 && 'Hãy tập trung hỗ trợ các em học sinh cần cải thiện.'}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default StatisticsTab;
