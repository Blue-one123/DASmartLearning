import { useState, useEffect } from 'react';
import {
  ChartBarIcon,
  QuestionMarkCircleIcon,
  CheckCircleIcon,
  XCircleIcon,
} from '@heroicons/react/24/outline';
import { Bar, Doughnut } from 'react-chartjs-2';
import statisticsService from '../../services/statisticsService';
import toast from 'react-hot-toast';
import StatsCard from '../Teacher/StatsCard';
import SkeletonLoader from '../Common/SkeletonLoader';
import MostMissedQuestions from './MostMissedQuestions';

/**
 * QuestionStatsDashboard - Dashboard hiển thị thống kê tổng quan câu hỏi
 * Requirements: 8.2
 */
const QuestionStatsDashboard = () => {
  const [statistics, setStatistics] = useState([]);
  const [loading, setLoading] = useState(true);
  const [summaryStats, setSummaryStats] = useState({
    totalQuestions: 0,
    totalAttempts: 0,
    avgIncorrectPercentage: 0,
    questionsWithAttempts: 0,
  });

  useEffect(() => {
    fetchStatistics();
  }, []);

  const fetchStatistics = async () => {
    try {
      setLoading(true);
      const response = await statisticsService.getAllQuestionStatistics();
      const data = response.data || [];
      setStatistics(data);
      calculateSummary(data);
    } catch (error) {
      console.error('Error fetching statistics:', error);
      toast.error(error.userMessage || 'Không thể tải thống kê câu hỏi');
    } finally {
      setLoading(false);
    }
  };

  const calculateSummary = (data) => {
    const totalQuestions = data.length;
    const questionsWithAttempts = data.filter(q => q.totalAttempts > 0).length;
    const totalAttempts = data.reduce((sum, q) => sum + (q.totalAttempts || 0), 0);
    const avgIncorrectPercentage = questionsWithAttempts > 0
      ? data.reduce((sum, q) => sum + (q.incorrectPercentage || 0), 0) / questionsWithAttempts
      : 0;

    setSummaryStats({
      totalQuestions,
      totalAttempts,
      avgIncorrectPercentage: avgIncorrectPercentage.toFixed(1),
      questionsWithAttempts,
    });
  };


  // Prepare difficulty distribution data
  const getDifficultyDistribution = () => {
    const distribution = { EASY: 0, MEDIUM: 0, HARD: 0 };
    statistics.forEach(q => {
      if (q.difficulty && distribution.hasOwnProperty(q.difficulty)) {
        distribution[q.difficulty]++;
      }
    });
    return distribution;
  };

  const difficultyData = {
    labels: ['Dễ', 'Trung bình', 'Khó'],
    datasets: [
      {
        data: Object.values(getDifficultyDistribution()),
        backgroundColor: [
          'rgba(34, 197, 94, 0.8)',
          'rgba(245, 158, 11, 0.8)',
          'rgba(239, 68, 68, 0.8)',
        ],
        borderColor: [
          'rgb(34, 197, 94)',
          'rgb(245, 158, 11)',
          'rgb(239, 68, 68)',
        ],
        borderWidth: 1,
      },
    ],
  };

  // Prepare incorrect percentage distribution
  const getIncorrectDistribution = () => {
    const distribution = {
      '0-20%': 0,
      '21-40%': 0,
      '41-60%': 0,
      '61-80%': 0,
      '81-100%': 0,
    };
    statistics.forEach(q => {
      const pct = q.incorrectPercentage || 0;
      if (pct <= 20) distribution['0-20%']++;
      else if (pct <= 40) distribution['21-40%']++;
      else if (pct <= 60) distribution['41-60%']++;
      else if (pct <= 80) distribution['61-80%']++;
      else distribution['81-100%']++;
    });
    return distribution;
  };

  const incorrectDistributionData = {
    labels: ['0-20%', '21-40%', '41-60%', '61-80%', '81-100%'],
    datasets: [
      {
        label: 'Số câu hỏi',
        data: Object.values(getIncorrectDistribution()),
        backgroundColor: [
          'rgba(34, 197, 94, 0.8)',
          'rgba(59, 130, 246, 0.8)',
          'rgba(245, 158, 11, 0.8)',
          'rgba(249, 115, 22, 0.8)',
          'rgba(239, 68, 68, 0.8)',
        ],
        borderColor: [
          'rgb(34, 197, 94)',
          'rgb(59, 130, 246)',
          'rgb(245, 158, 11)',
          'rgb(249, 115, 22)',
          'rgb(239, 68, 68)',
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
        position: 'bottom',
      },
    },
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
        text: 'Phân bố tỷ lệ trả lời sai',
        font: {
          size: 14,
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

  if (loading) {
    return (
      <div className="space-y-6">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <SkeletonLoader type="stats-card" count={4} />
        </div>
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <SkeletonLoader type="chart" count={2} />
        </div>
        <SkeletonLoader type="card" count={1} />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Summary Stats Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatsCard
          icon={QuestionMarkCircleIcon}
          label="Tổng câu hỏi"
          value={summaryStats.totalQuestions}
          colorVariant="blue"
        />
        <StatsCard
          icon={ChartBarIcon}
          label="Tổng lượt trả lời"
          value={summaryStats.totalAttempts}
          colorVariant="purple"
        />
        <StatsCard
          icon={XCircleIcon}
          label="Tỷ lệ sai TB"
          value={`${summaryStats.avgIncorrectPercentage}%`}
          colorVariant="red"
        />
        <StatsCard
          icon={CheckCircleIcon}
          label="Câu hỏi có dữ liệu"
          value={summaryStats.questionsWithAttempts}
          colorVariant="green"
        />
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Difficulty Distribution */}
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Phân bố theo độ khó
          </h3>
          <div className="h-64">
            <Doughnut data={difficultyData} options={chartOptions} />
          </div>
        </div>

        {/* Incorrect Percentage Distribution */}
        <div className="card">
          <div className="h-72">
            <Bar data={incorrectDistributionData} options={barChartOptions} />
          </div>
        </div>
      </div>

      {/* Most Missed Questions */}
      <MostMissedQuestions />
    </div>
  );
};

export default QuestionStatsDashboard;
