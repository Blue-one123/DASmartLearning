import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { 
  BookOpenIcon, 
  ClipboardDocumentListIcon,
  UserGroupIcon,
  ChartBarIcon,
  SparklesIcon
} from '@heroicons/react/24/outline';
import { Bar } from 'react-chartjs-2';
import '../../utils/chartConfig'; // Import Chart.js configuration
import teacherService from '../../services/teacherService';
import toast from 'react-hot-toast';

const TeacherDashboard = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState({
    totalClasses: 0,
    totalTests: 0,
    totalStudents: 0,
    avgScore: 0,
  });
  const [recentTests, setRecentTests] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (user?.id) {
      fetchDashboardData();
    }
  }, [user]);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      const [statsData, testsData] = await Promise.all([
        teacherService.getDashboardStats(user.id),
        teacherService.getMyTests(user.id),
      ]);

      setStats(statsData);
      setRecentTests(testsData.data?.slice(0, 5) || []);
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
      toast.error('Không thể tải dữ liệu dashboard');
    } finally {
      setLoading(false);
    }
  };

  const statCards = [
    {
      title: 'Lớp học',
      value: stats.totalClasses,
      icon: BookOpenIcon,
      color: 'bg-blue-500',
    },
    {
      title: 'Bài kiểm tra',
      value: stats.totalTests,
      icon: ClipboardDocumentListIcon,
      color: 'bg-green-500',
    },
    {
      title: 'Học sinh',
      value: stats.totalStudents,
      icon: UserGroupIcon,
      color: 'bg-purple-500',
    },
    {
      title: 'Điểm TB',
      value: stats.avgScore,
      icon: ChartBarIcon,
      color: 'bg-orange-500',
    },
  ];

  const chartData = {
    labels: ['Lớp 4A', 'Lớp 4B', 'Lớp 5A'],
    datasets: [
      {
        label: 'Điểm trung bình',
        data: [8.5, 7.8, 9.2],
        backgroundColor: 'rgba(59, 130, 246, 0.8)',
      },
    ],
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
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">
            Xin chào, {user?.fullName}! 👋
          </h1>
          <p className="text-gray-600 mt-1">Chào mừng trở lại với Smart Learning</p>
        </div>
        <button className="btn-primary flex items-center space-x-2">
          <SparklesIcon className="w-5 h-5" />
          <span>AI Trợ giúp</span>
        </button>
      </div>

      {/* Stat Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {statCards.map((stat, index) => (
          <div key={index} className="card hover:shadow-lg transition-shadow">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-gray-600 mb-1">{stat.title}</p>
                <p className="text-3xl font-bold text-gray-900">{stat.value}</p>
              </div>
              <div className={`${stat.color} p-4 rounded-xl`}>
                <stat.icon className="w-8 h-8 text-white" />
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Charts and Recent Tests */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Điểm trung bình theo lớp
          </h3>
          <Bar 
            key="teacher-dashboard-chart"
            data={chartData} 
            options={{ 
              responsive: true,
              maintainAspectRatio: true,
            }} 
          />
        </div>

        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Bài kiểm tra gần đây
          </h3>
          <div className="space-y-3">
            {recentTests.length > 0 ? (
              recentTests.map((test) => (
                <div key={test.id} className="p-3 bg-gray-50 rounded-lg hover:bg-gray-100 transition-colors">
                  <p className="font-medium text-gray-900">{test.title}</p>
                  <div className="flex items-center justify-between mt-2">
                    <span className="text-xs text-gray-500">{test.grade} - {test.subject?.name}</span>
                    <span className={`badge ${
                      test.status === 'PUBLISHED' ? 'badge-success' : 'badge-warning'
                    }`}>
                      {test.status === 'PUBLISHED' ? 'Đã phát hành' : 'Nháp'}
                    </span>
                  </div>
                </div>
              ))
            ) : (
              <p className="text-gray-500 text-center py-8">Chưa có bài kiểm tra nào</p>
            )}
          </div>
        </div>
      </div>

      {/* AI Suggestions */}
      <div className="card bg-gradient-to-r from-primary-50 to-secondary-50 border-primary-200">
        <div className="flex items-start space-x-4">
          <div className="p-3 bg-white rounded-lg">
            <SparklesIcon className="w-6 h-6 text-primary-600" />
          </div>
          <div className="flex-1">
            <h3 className="text-lg font-semibold text-gray-900 mb-2">
              Gợi ý từ AI
            </h3>
            <p className="text-gray-700 mb-3">
              Học sinh trong lớp 4A đang gặp khó khăn với chủ đề "Phép chia". 
              Bạn có thể tạo thêm bài tập ôn luyện hoặc tổ chức buổi học bù.
            </p>
            <button className="text-primary-600 hover:text-primary-700 font-medium text-sm">
              Xem chi tiết →
            </button>
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <button className="card hover:shadow-lg transition-shadow text-left">
          <div className="flex items-center space-x-3">
            <div className="p-3 bg-blue-100 rounded-lg">
              <ClipboardDocumentListIcon className="w-6 h-6 text-blue-600" />
            </div>
            <div>
              <p className="font-semibold text-gray-900">Tạo bài kiểm tra</p>
              <p className="text-sm text-gray-500">Tạo bài kiểm tra mới</p>
            </div>
          </div>
        </button>

        <button className="card hover:shadow-lg transition-shadow text-left">
          <div className="flex items-center space-x-3">
            <div className="p-3 bg-green-100 rounded-lg">
              <BookOpenIcon className="w-6 h-6 text-green-600" />
            </div>
            <div>
              <p className="font-semibold text-gray-900">Thêm câu hỏi</p>
              <p className="text-sm text-gray-500">Ngân hàng câu hỏi</p>
            </div>
          </div>
        </button>

        <button className="card hover:shadow-lg transition-shadow text-left">
          <div className="flex items-center space-x-3">
            <div className="p-3 bg-purple-100 rounded-lg">
              <SparklesIcon className="w-6 h-6 text-purple-600" />
            </div>
            <div>
              <p className="font-semibold text-gray-900">AI sinh đề</p>
              <p className="text-sm text-gray-500">Tạo đề tự động</p>
            </div>
          </div>
        </button>
      </div>
    </div>
  );
};

export default TeacherDashboard;
