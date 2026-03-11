import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { 
  TrophyIcon,
  FireIcon,
  ChartBarIcon,
  SparklesIcon,
  ClipboardDocumentListIcon
} from '@heroicons/react/24/outline';
import { Line } from 'react-chartjs-2';
import '../../utils/chartConfig'; // Import Chart.js configuration
import studentService from '../../services/studentService';
import toast from 'react-hot-toast';

const StudentDashboard = () => {
  const { user } = useAuth();
  const [studentData, setStudentData] = useState(null);
  const [availableTests, setAvailableTests] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (user?.id) {
      fetchStudentData();
    }
  }, [user]);

  const fetchStudentData = async () => {
    try {
      setLoading(true);
      const [dashboardStats, tests] = await Promise.all([
        studentService.getDashboardStats(user.id),
        studentService.getAvailableTests(user.id),
      ]);

      setStudentData(dashboardStats.profile);
      setStats(dashboardStats);
      setAvailableTests(tests.data || []);
    } catch (error) {
      console.error('Error fetching student data:', error);
      toast.error('Không thể tải dữ liệu học sinh');
    } finally {
      setLoading(false);
    }
  };

  const progressData = {
    labels: ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'],
    datasets: [
      {
        label: 'Điểm số',
        data: [7, 8, 7.5, 9, 8.5, 9.5, 10],
        borderColor: 'rgb(59, 130, 246)',
        backgroundColor: 'rgba(59, 130, 246, 0.1)',
        tension: 0.4,
        fill: true,
      },
    ],
  };

  const badges = [
    { name: 'Nhà Toán Học', icon: '🧮', earned: true },
    { name: 'Chiến Binh Chính Tả', icon: '✍️', earned: true },
    { name: 'Học Sinh Siêng Năng', icon: '🔥', earned: false },
    { name: 'Bạn Thân Thiện', icon: '🤝', earned: false },
  ];

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Welcome Section */}
      <div className="card bg-gradient-to-r from-primary-500 to-secondary-500 text-white">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold mb-2">
              Xin chào, {user?.fullName}! 🎉
            </h1>
            <p className="text-primary-100">
              Hôm nay bạn đã sẵn sàng học chưa?
            </p>
          </div>
          <div className="text-right">
            <div className="text-4xl font-bold">Level {studentData?.level || 1}</div>
            <div className="text-sm text-primary-100">{studentData?.totalXP || 0} XP</div>
          </div>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="card">
          <div className="flex items-center space-x-4">
            <div className="p-4 bg-yellow-100 rounded-xl">
              <TrophyIcon className="w-8 h-8 text-yellow-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Huy hiệu</p>
              <p className="text-2xl font-bold text-gray-900">
                {badges.filter(b => b.earned).length}/{badges.length}
              </p>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="flex items-center space-x-4">
            <div className="p-4 bg-orange-100 rounded-xl">
              <FireIcon className="w-8 h-8 text-orange-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Chuỗi ngày học</p>
              <p className="text-2xl font-bold text-gray-900">
                {studentData?.streak || 0} ngày 🔥
              </p>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="flex items-center space-x-4">
            <div className="p-4 bg-green-100 rounded-xl">
              <ChartBarIcon className="w-8 h-8 text-green-600" />
            </div>
            <div>
              <p className="text-sm text-gray-600">Điểm trung bình</p>
              <p className="text-2xl font-bold text-gray-900">{stats?.avgScore || 0}/10</p>
            </div>
          </div>
        </div>
      </div>

      {/* Progress Chart and Badges */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Tiến độ học tập tuần này
          </h3>
          <Line 
            key="student-progress-chart"
            data={progressData} 
            options={{ 
              responsive: true,
              maintainAspectRatio: true,
            }} 
          />
        </div>

        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Huy hiệu của bạn
          </h3>
          <div className="grid grid-cols-2 gap-3">
            {badges.map((badge, index) => (
              <div
                key={index}
                className={`p-4 rounded-lg text-center transition-all ${
                  badge.earned
                    ? 'bg-gradient-to-br from-yellow-100 to-orange-100 border-2 border-yellow-400'
                    : 'bg-gray-100 opacity-50'
                }`}
              >
                <div className="text-3xl mb-2">{badge.icon}</div>
                <p className="text-xs font-medium text-gray-700">{badge.name}</p>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* AI Learning Assistant */}
      <div className="card bg-gradient-to-r from-purple-50 to-pink-50 border-purple-200">
        <div className="flex items-start space-x-4">
          <div className="p-3 bg-white rounded-lg">
            <SparklesIcon className="w-6 h-6 text-purple-600" />
          </div>
          <div className="flex-1">
            <h3 className="text-lg font-semibold text-gray-900 mb-2">
              Trợ lý AI của bạn
            </h3>
            <p className="text-gray-700 mb-3">
              Bạn đang làm rất tốt! Tuy nhiên, mình nhận thấy bạn cần ôn lại phần "Phép chia" 
              trong môn Toán. Hãy làm thêm 3 bài tập để cải thiện nhé! 💪
            </p>
            <button className="btn-primary text-sm">
              Xem lộ trình học
            </button>
          </div>
        </div>
      </div>

      {/* Available Tests */}
      <div className="card">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-lg font-semibold text-gray-900">
            Bài kiểm tra có sẵn
          </h3>
          <button className="text-primary-600 hover:text-primary-700 text-sm font-medium">
            Xem tất cả →
          </button>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {availableTests.length > 0 ? (
            availableTests.slice(0, 4).map((test) => (
              <div key={test.id} className="p-4 border border-gray-200 rounded-lg hover:border-primary-300 hover:shadow-md transition-all">
                <div className="flex items-start justify-between mb-2">
                  <div className="flex-1">
                    <h4 className="font-semibold text-gray-900">{test.title}</h4>
                    <p className="text-sm text-gray-500 mt-1">
                      {test.subject?.name} • {test.duration} phút
                    </p>
                  </div>
                  <ClipboardDocumentListIcon className="w-5 h-5 text-gray-400" />
                </div>
                <div className="flex items-center justify-between mt-3">
                  <span className="text-xs text-gray-500">
                    {test.totalPoints} điểm
                  </span>
                  <button className="px-4 py-1.5 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 transition-colors">
                    Làm bài
                  </button>
                </div>
              </div>
            ))
          ) : (
            <div className="col-span-2 text-center py-8 text-gray-500">
              Chưa có bài kiểm tra nào
            </div>
          )}
        </div>
      </div>

      {/* Learning Streak Calendar */}
      <div className="card">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">
          Lịch học tập
        </h3>
        <div className="grid grid-cols-7 gap-2">
          {['CN', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7'].map((day, index) => (
            <div key={index} className="text-center">
              <div className="text-xs text-gray-500 mb-2">{day}</div>
              <div className={`w-full h-10 rounded-lg ${
                index < 5 ? 'bg-green-500' : 'bg-gray-200'
              }`}></div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default StudentDashboard;
