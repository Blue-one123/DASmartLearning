import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  HomeIcon,
  UserGroupIcon,
  AcademicCapIcon,
  ClipboardDocumentListIcon,
  ChartBarIcon,
  Cog6ToothIcon,
  BookOpenIcon,
  TrophyIcon,
  SparklesIcon,
  UserPlusIcon,
  VideoCameraIcon,
} from '@heroicons/react/24/outline';

const Sidebar = () => {
  const location = useLocation();
  const { user, isAdmin, isTeacher, isStudent } = useAuth();

  const adminMenuItems = [
    { name: 'Dashboard', path: '/admin', icon: HomeIcon },
    { name: 'Quản lý người dùng', path: '/admin/users', icon: UserGroupIcon },
    { name: 'Quản lý từ vựng', path: '/admin/vocabulary', icon: BookOpenIcon },
    { name: 'Quản lý câu hỏi', path: '/admin/questions', icon: ClipboardDocumentListIcon },
    { name: 'Quản lý môn học', path: '/admin/subjects', icon: AcademicCapIcon },
    { name: 'Quản lý lớp học', path: '/admin/classrooms', icon: UserGroupIcon },
    { name: 'Báo cáo', path: '/admin/reports', icon: ChartBarIcon },
    { name: 'Cấu hình', path: '/admin/settings', icon: Cog6ToothIcon },
  ];

  const teacherMenuItems = [
    { name: 'Dashboard', path: '/teacher', icon: HomeIcon },
    { name: 'Lớp học của tôi', path: '/teacher/classes', icon: BookOpenIcon },
    { name: 'Duyệt học sinh', path: '/teacher/enrollment-requests', icon: UserPlusIcon },
    { name: 'Môn học & Chủ đề', path: '/teacher/subjects', icon: AcademicCapIcon },
    { name: 'Bài giảng', path: '/teacher/lessons', icon: VideoCameraIcon },
    { name: 'Bài kiểm tra', path: '/teacher/tests', icon: ClipboardDocumentListIcon },
    { name: 'Ngân hàng câu hỏi', path: '/teacher/questions', icon: BookOpenIcon },
    { name: 'Thống kê câu hỏi', path: '/teacher/statistics', icon: ChartBarIcon },
    { name: 'AI Trợ giúp', path: '/teacher/ai-assistant', icon: SparklesIcon },
  ];

  const studentMenuItems = [
    { name: 'Dashboard', path: '/student', icon: HomeIcon },
    { name: 'Lớp học của tôi', path: '/student/classrooms', icon: UserGroupIcon },
    { name: 'Bài giảng', path: '/student/lessons', icon: VideoCameraIcon },
    { name: 'Ôn tập từ vựng', path: '/student/vocabulary', icon: BookOpenIcon },
    { name: 'Bài kiểm tra', path: '/student/tests', icon: ClipboardDocumentListIcon },
    { name: 'Kết quả', path: '/student/results', icon: ChartBarIcon },
    { name: 'Lộ trình học', path: '/student/learning-path', icon: BookOpenIcon },
    { name: 'Huy hiệu', path: '/student/badges', icon: TrophyIcon },
    { name: 'AI Trợ giúp', path: '/student/ai-tutor', icon: SparklesIcon },
  ];

  let menuItems = [];
  if (isAdmin()) menuItems = adminMenuItems;
  else if (isTeacher()) menuItems = teacherMenuItems;
  else if (isStudent()) menuItems = studentMenuItems;

  return (
    <div className="w-64 bg-white border-r border-gray-200 min-h-screen">
      <div className="p-6">
        <div className="flex items-center space-x-3">
          <div className="w-10 h-10 bg-gradient-to-br from-primary-500 to-secondary-500 rounded-lg flex items-center justify-center">
            <SparklesIcon className="w-6 h-6 text-white" />
          </div>
          <div>
            <h1 className="text-xl font-bold text-gray-900">Smart Learning</h1>
            <p className="text-xs text-gray-500">Học tập thông minh</p>
          </div>
        </div>
      </div>

      <nav className="px-4 space-y-1">
        {menuItems.map((item) => {
          // Check if current path matches exactly or is a sub-route
          const isActive = location.pathname === item.path || 
                          location.pathname.startsWith(item.path + '/');
          return (
            <Link
              key={item.path}
              to={item.path}
              className={`flex items-center space-x-3 px-4 py-3 rounded-lg transition-colors ${
                isActive
                  ? 'bg-primary-50 text-primary-700 font-medium'
                  : 'text-gray-700 hover:bg-gray-50'
              }`}
            >
              <item.icon className="w-5 h-5" />
              <span>{item.name}</span>
            </Link>
          );
        })}
      </nav>

      <div className="absolute bottom-0 w-64 p-4 border-t border-gray-200">
        <div className="flex items-center space-x-3 px-4 py-3">
          <div className="w-10 h-10 bg-gradient-to-br from-primary-400 to-secondary-400 rounded-full flex items-center justify-center text-white font-bold">
            {user?.fullName?.charAt(0)}
          </div>
          <div className="flex-1 min-w-0">
            <p className="text-sm font-medium text-gray-900 truncate">
              {user?.fullName}
            </p>
            <p className="text-xs text-gray-500 truncate">
              {user?.role === 'SUPER_ADMIN' && 'Quản trị viên'}
              {user?.role === 'TEACHER' && 'Giáo viên'}
              {user?.role === 'STUDENT' && 'Học sinh'}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Sidebar;
