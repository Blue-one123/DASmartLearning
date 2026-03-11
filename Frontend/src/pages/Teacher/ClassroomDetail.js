import { useState, useEffect, lazy, Suspense } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  ArrowLeftIcon,
  UserGroupIcon,
  ShareIcon,
  PencilIcon,
  CheckCircleIcon,
  XCircleIcon,
} from '@heroicons/react/24/outline';
import teacherService from '../../services/teacherService';
import toast from 'react-hot-toast';
import ShareCodeModal from '../../components/Teacher/ShareCodeModal';
import Breadcrumb from '../../components/Common/Breadcrumb';

// Lazy load tab components
const StudentsTab = lazy(() => import('../../components/Teacher/StudentsTab'));
const LeaderboardTab = lazy(() => import('../../components/Teacher/LeaderboardTab'));
const StatisticsTab = lazy(() => import('../../components/Teacher/StatisticsTab'));
const TestsTab = lazy(() => import('../../components/Teacher/TestsTab'));
const StudentAnalysisTab = lazy(() => import('../../components/Teacher/StudentAnalysisTab'));
const EnrollmentRequestsTab = lazy(() => import('../../components/Teacher/EnrollmentRequestsTab'));

const ClassroomDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [classroom, setClassroom] = useState(null);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('students');
  const [showShareModal, setShowShareModal] = useState(false);
  const [pendingRequestsCount, setPendingRequestsCount] = useState(0);

  useEffect(() => {
    if (id && user?.id) {
      fetchClassroomDetail();
    }
  }, [id, user]);

  const fetchClassroomDetail = async () => {
    try {
      setLoading(true);
      const response = await teacherService.getClassroomDetail(id);
      setClassroom(response.data);
      
      // Fetch pending enrollment requests count
      try {
        const requestsResponse = await teacherService.getClassroomEnrollmentRequests(id);
        setPendingRequestsCount(requestsResponse.data?.length || 0);
      } catch (e) {
        // Ignore error for enrollment requests
      }
    } catch (error) {
      console.error('Error fetching classroom detail:', error);
      
      // Handle specific error cases with user-friendly messages
      let errorMessage = 'Không thể tải thông tin lớp học';
      let shouldNavigateBack = false;
      
      if (error.response?.status === 404) {
        errorMessage = 'Không tìm thấy lớp học. Lớp học có thể đã bị xóa.';
        shouldNavigateBack = true;
      } else if (error.response?.status === 403) {
        errorMessage = 'Bạn không có quyền truy cập lớp học này';
        shouldNavigateBack = true;
      } else if (error.response?.status === 401) {
        errorMessage = 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.';
        shouldNavigateBack = true;
      } else if (error.userMessage) {
        errorMessage = error.userMessage;
      }
      
      toast.error(errorMessage);
      
      if (shouldNavigateBack) {
        setTimeout(() => navigate('/teacher/classes'), 2000);
      }
    } finally {
      setLoading(false);
    }
  };

  const handleBack = () => {
    navigate('/teacher/classes');
  };

  if (loading) {
    return (
      <div className="space-y-6">
        {/* Back Button Skeleton */}
        <div className="skeleton h-6 w-24 rounded"></div>
        
        {/* Classroom Info Card Skeleton */}
        <div className="card animate-pulse">
          <div className="flex flex-col md:flex-row md:items-start md:justify-between gap-4">
            <div className="flex items-start space-x-4">
              <div className="skeleton h-14 w-14 rounded-xl"></div>
              <div className="space-y-3 flex-1">
                <div className="skeleton h-8 w-48 rounded"></div>
                <div className="space-y-2">
                  <div className="skeleton h-4 w-32 rounded"></div>
                  <div className="skeleton h-4 w-40 rounded"></div>
                  <div className="skeleton h-4 w-36 rounded"></div>
                  <div className="skeleton h-4 w-28 rounded"></div>
                </div>
              </div>
            </div>
            <div className="flex flex-col sm:flex-row gap-2">
              <div className="skeleton h-10 w-32 rounded-lg"></div>
              <div className="skeleton h-10 w-32 rounded-lg"></div>
            </div>
          </div>
        </div>
        
        {/* Tabs Skeleton */}
        <div className="border-b border-gray-200">
          <div className="flex space-x-8">
            <div className="skeleton h-10 w-24 rounded"></div>
            <div className="skeleton h-10 w-32 rounded"></div>
            <div className="skeleton h-10 w-24 rounded"></div>
          </div>
        </div>
        
        {/* Content Skeleton */}
        <div className="flex items-center justify-center py-12">
          <div className="loading-spinner"></div>
        </div>
      </div>
    );
  }

  if (!classroom) {
    return (
      <div className="text-center py-12">
        <p className="text-gray-500">Không tìm thấy lớp học</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Breadcrumb */}
      <Breadcrumb 
        items={[
          { label: 'Dashboard', href: '/teacher' },
          { label: 'Lớp học của tôi', href: '/teacher/classes' },
          { label: classroom.name }
        ]}
      />

      {/* Header */}
      <div className="flex items-center justify-between">
        <button
          onClick={handleBack}
          className="flex items-center space-x-2 text-gray-600 hover:text-gray-900 transition-colors"
        >
          <ArrowLeftIcon className="w-5 h-5" />
          <span>Quay lại</span>
        </button>
      </div>

      {/* Classroom Info Card */}
      <div className="card">
        <div className="flex flex-col md:flex-row md:items-start md:justify-between gap-4">
          <div className="flex items-start space-x-4">
            <div className="p-3 bg-primary-100 rounded-xl">
              <UserGroupIcon className="w-8 h-8 text-primary-600" />
            </div>
            <div>
              <div className="flex items-center space-x-3 mb-2">
                <h1 className="text-3xl font-bold text-gray-900">{classroom.name}</h1>
                {classroom.isActive !== false ? (
                  <span className="flex items-center space-x-1 px-3 py-1 bg-green-100 text-green-700 rounded-full text-sm font-medium">
                    <CheckCircleIcon className="w-4 h-4" />
                    <span>Hoạt động</span>
                  </span>
                ) : (
                  <span className="flex items-center space-x-1 px-3 py-1 bg-gray-100 text-gray-600 rounded-full text-sm font-medium">
                    <XCircleIcon className="w-4 h-4" />
                    <span>Vô hiệu</span>
                  </span>
                )}
              </div>
              <div className="space-y-1 text-gray-600">
                <p>
                  <span className="font-medium">Khối:</span> {classroom.grade}
                </p>
                <p>
                  <span className="font-medium">Năm học:</span> {classroom.schoolYear}
                </p>
                <p>
                  <span className="font-medium">Mã lớp:</span>{' '}
                  <span className="font-mono font-semibold text-primary-600">
                    {classroom.classCode}
                  </span>
                </p>
                <p>
                  <span className="font-medium">Học sinh:</span>{' '}
                  <span className="text-primary-600 font-semibold">
                    {classroom.studentCount || classroom.students?.length || 0} học sinh
                  </span>
                </p>
              </div>
            </div>
          </div>

          <div className="flex flex-col sm:flex-row gap-2">
            <button
              onClick={() => setShowShareModal(true)}
              className="flex items-center justify-center space-x-2 px-4 py-2 bg-blue-100 text-blue-700 rounded-lg hover:bg-blue-200 transition-colors"
            >
              <ShareIcon className="w-5 h-5" />
              <span>Chia sẻ mã</span>
            </button>
            <button
              onClick={() => {
                // TODO: Open edit modal
                toast.info('Chức năng đang phát triển');
              }}
              className="flex items-center justify-center space-x-2 px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors"
            >
              <PencilIcon className="w-5 h-5" />
              <span>Chỉnh sửa</span>
            </button>
          </div>
        </div>
      </div>

      {/* Tabs Navigation - Will be implemented in next subtask */}
      <div className="border-b border-gray-200">
        <nav className="flex space-x-8">
          <button
            onClick={() => setActiveTab('students')}
            className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
              activeTab === 'students'
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            }`}
          >
            Học sinh
          </button>
          <button
            onClick={() => setActiveTab('leaderboard')}
            className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
              activeTab === 'leaderboard'
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            }`}
          >
            Bảng xếp hạng
          </button>
          <button
            onClick={() => setActiveTab('stats')}
            className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
              activeTab === 'stats'
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            }`}
          >
            Thống kê
          </button>
          <button
            onClick={() => setActiveTab('tests')}
            className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
              activeTab === 'tests'
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            }`}
          >
            Bài kiểm tra
          </button>
          <button
            onClick={() => setActiveTab('analysis')}
            className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors ${
              activeTab === 'analysis'
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            }`}
          >
            Phân tích học sinh
          </button>
          <button
            onClick={() => setActiveTab('enrollment')}
            className={`py-4 px-1 border-b-2 font-medium text-sm transition-colors relative ${
              activeTab === 'enrollment'
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            }`}
          >
            Duyệt học sinh
            {pendingRequestsCount > 0 && (
              <span className="absolute -top-1 -right-2 bg-red-500 text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
                {pendingRequestsCount > 9 ? '9+' : pendingRequestsCount}
              </span>
            )}
          </button>
        </nav>
      </div>

      {/* Tab Content */}
      <div className="min-h-96">
        <Suspense
          fallback={
            <div className="flex items-center justify-center py-12">
              <div className="loading-spinner"></div>
            </div>
          }
        >
          {activeTab === 'students' && <StudentsTab classroomId={id} />}
          {activeTab === 'leaderboard' && <LeaderboardTab classroomId={id} />}
          {activeTab === 'stats' && <StatisticsTab classroomId={id} />}
          {activeTab === 'tests' && <TestsTab classroomId={id} />}
          {activeTab === 'analysis' && <StudentAnalysisTab classroomId={id} />}
          {activeTab === 'enrollment' && (
            <EnrollmentRequestsTab 
              classroomId={id} 
              onRequestProcessed={() => {
                fetchClassroomDetail();
                setPendingRequestsCount(prev => Math.max(0, prev - 1));
              }}
            />
          )}
        </Suspense>
      </div>

      {/* Share Code Modal */}
      {showShareModal && classroom && (
        <ShareCodeModal
          classroom={classroom}
          onClose={() => setShowShareModal(false)}
        />
      )}
    </div>
  );
};

export default ClassroomDetail;
