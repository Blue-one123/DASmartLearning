import React, { useState, useEffect } from 'react';
import { 
  UserGroupIcon, 
  AcademicCapIcon, 
  BookOpenIcon,
  ChartBarIcon 
} from '@heroicons/react/24/outline';
import { Line, Doughnut } from 'react-chartjs-2';
import '../../utils/chartConfig'; // Import Chart.js configuration
import adminService from '../../services/adminService';
import toast from 'react-hot-toast';

const AdminDashboard = () => {
  const [stats, setStats] = useState({
    totalUsers: 0,
    totalTeachers: 0,
    totalStudents: 0,
    totalClasses: 0,
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      setLoading(true);
      const data = await adminService.getSystemStats();
      setStats(data);
    } catch (error) {
      console.error('Error fetching stats:', error);
      toast.error('Không thể tải dữ liệu thống kê');
    } finally {
      setLoading(false);
    }
  };

  const statCards = [
    {
      title: 'Tổng người dùng',
      value: stats.totalUsers,
      icon: UserGroupIcon,
      color: 'bg-blue-500',
      change: '+12%',
    },
    {
      title: 'Giáo viên',
      value: stats.totalTeachers,
      icon: AcademicCapIcon,
      color: 'bg-green-500',
      change: '+5%',
    },
    {
      title: 'Học sinh',
      value: stats.totalStudents,
      icon: UserGroupIcon,
      color: 'bg-purple-500',
      change: '+18%',
    },
    {
      title: 'Lớp học',
      value: stats.totalClasses,
      icon: BookOpenIcon,
      color: 'bg-orange-500',
      change: '+3%',
    },
  ];

  const lineChartData = {
    labels: ['T1', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'T8', 'T9', 'T10', 'T11', 'T12'],
    datasets: [
      {
        label: 'Học sinh mới',
        data: [12, 19, 15, 25, 22, 30, 28, 35, 32, 40, 38, 45],
        borderColor: 'rgb(59, 130, 246)',
        backgroundColor: 'rgba(59, 130, 246, 0.1)',
        tension: 0.4,
      },
    ],
  };

  const doughnutData = {
    labels: ['Toán', 'Tiếng Việt', 'Tiếng Anh', 'Khác'],
    datasets: [
      {
        data: [35, 30, 25, 10],
        backgroundColor: [
          'rgba(59, 130, 246, 0.8)',
          'rgba(16, 185, 129, 0.8)',
          'rgba(245, 158, 11, 0.8)',
          'rgba(139, 92, 246, 0.8)',
        ],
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
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Dashboard Quản trị</h1>
        <p className="text-gray-600 mt-1">Tổng quan hệ thống học tập</p>
      </div>

      {/* Stat Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {statCards.map((stat, index) => (
          <div key={index} className="card hover:shadow-lg transition-shadow">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-gray-600 mb-1">{stat.title}</p>
                <p className="text-3xl font-bold text-gray-900">{stat.value}</p>
                <p className="text-sm text-green-600 mt-2">{stat.change} so với tháng trước</p>
              </div>
              <div className={`${stat.color} p-4 rounded-xl`}>
                <stat.icon className="w-8 h-8 text-white" />
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Tăng trưởng học sinh
          </h3>
          <Line 
            key="admin-line-chart"
            data={lineChartData} 
            options={{ 
              responsive: true, 
              maintainAspectRatio: true 
            }} 
          />
        </div>

        <div className="card">
          <h3 className="text-lg font-semibold text-gray-900 mb-4">
            Phân bổ môn học
          </h3>
          <Doughnut 
            key="admin-doughnut-chart"
            data={doughnutData} 
            options={{ 
              responsive: true, 
              maintainAspectRatio: true 
            }} 
          />
        </div>
      </div>

      {/* Recent Activities */}
      <div className="card">
        <h3 className="text-lg font-semibold text-gray-900 mb-4">
          Hoạt động gần đây
        </h3>
        <div className="space-y-4">
          {[1, 2, 3, 4, 5].map((item) => (
            <div key={item} className="flex items-center space-x-4 p-3 hover:bg-gray-50 rounded-lg">
              <div className="w-10 h-10 bg-primary-100 rounded-full flex items-center justify-center">
                <ChartBarIcon className="w-5 h-5 text-primary-600" />
              </div>
              <div className="flex-1">
                <p className="text-sm font-medium text-gray-900">
                  Giáo viên Nguyễn Thị Lan đã tạo bài kiểm tra mới
                </p>
                <p className="text-xs text-gray-500">5 phút trước</p>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
