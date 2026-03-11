import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  UserGroupIcon,
  PlusIcon,
  BellIcon,
  ClipboardDocumentListIcon,
  PlayIcon,
  AcademicCapIcon,
  ArrowRightEndOnRectangleIcon,
  MegaphoneIcon,
  ClockIcon,
  CalendarIcon,
  InformationCircleIcon,
  ExclamationTriangleIcon,
  CheckCircleIcon,
  EyeIcon,
} from '@heroicons/react/24/outline';
import { CheckCircleIcon as CheckCircleSolidIcon } from '@heroicons/react/24/solid';
import toast from 'react-hot-toast';
import api from '../../config/api';

// Helper functions for localStorage
const STORAGE_KEY = 'readNotifications';

const getReadNotifications = () => {
  try {
    const stored = localStorage.getItem(STORAGE_KEY);
    return stored ? JSON.parse(stored) : [];
  } catch {
    return [];
  }
};

const saveReadNotification = (notificationId) => {
  try {
    const readList = getReadNotifications();
    if (!readList.includes(notificationId)) {
      readList.push(notificationId);
      localStorage.setItem(STORAGE_KEY, JSON.stringify(readList));
    }
  } catch (error) {
    console.error('Error saving read notification:', error);
  }
};

const markAllAsRead = (notificationIds) => {
  try {
    const readList = getReadNotifications();
    const newReadList = [...new Set([...readList, ...notificationIds])];
    localStorage.setItem(STORAGE_KEY, JSON.stringify(newReadList));
  } catch (error) {
    console.error('Error marking all as read:', error);
  }
};

const MyClassrooms = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [classroom, setClassroom] = useState(null);
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showJoinModal, setShowJoinModal] = useState(false);
  const [classCode, setClassCode] = useState('');
  const [joining, setJoining] = useState(false);
  const [readNotificationIds, setReadNotificationIds] = useState([]);
  const [pendingRequest, setPendingRequest] = useState(null);
  const [cancellingRequest, setCancellingRequest] = useState(false);

  // Load read notifications from localStorage on mount
  useEffect(() => {
    setReadNotificationIds(getReadNotifications());
  }, []);

  useEffect(() => {
    if (user?.id) {
      fetchMyClassroom();
      fetchPendingRequest();
    }
  }, [user]);

  const fetchPendingRequest = async () => {
    try {
      const response = await api.get('/student/enrollment-requests/pending');
      setPendingRequest(response.data.data);
    } catch (error) {
      // Ignore - no pending request
      setPendingRequest(null);
    }
  };

  const fetchMyClassroom = async () => {
    try {
      setLoading(true);
      const response = await api.get('/student/my-classroom');
      if (response.data.data) {
        setClassroom(response.data.data);
        fetchNotifications();
      }
    } catch (error) {
      console.error('Error fetching classroom:', error);
      if (error.response?.status !== 404) {
        toast.error('Không thể tải thông tin lớp học');
      }
    } finally {
      setLoading(false);
    }
  };

  const fetchNotifications = async () => {
    try {
      // Fetch tests to generate notifications
      const testsResponse = await api.get('/student/classroom-tests');
      const tests = testsResponse.data.data || [];
      
      // Generate notifications from tests and other sources
      const generatedNotifications = [];
      
      // Add test notifications
      tests.forEach((test) => {
        const now = new Date();
        const startTime = test.startTime ? new Date(test.startTime) : null;
        const endTime = test.endTime ? new Date(test.endTime) : null;
        const createdAt = test.createdAt ? new Date(test.createdAt) : new Date();
        
        // Check if test is available to take
        let canTake = false;
        let status = '';
        
        if (test.status === 'PUBLISHED' || test.status === 'ONGOING') {
          if (startTime && now < startTime) {
            status = 'upcoming';
          } else if (endTime && now > endTime) {
            status = 'expired';
          } else {
            status = 'available';
            canTake = true;
          }
        } else {
          status = 'draft';
        }
        
        generatedNotifications.push({
          id: `test-${test.id}`,
          type: 'NEW_TEST',
          title: `Bài kiểm tra mới: ${test.title}`,
          message: test.description || `Giáo viên vừa giao bài kiểm tra "${test.title}" cho lớp.`,
          testId: test.id,
          testTitle: test.title,
          subjectName: test.subject?.name,
          duration: test.duration,
          questionCount: test.questionCount || 0,
          startTime: test.startTime,
          endTime: test.endTime,
          canTake,
          status,
          createdAt: createdAt.toISOString(),
          isRead: false,
        });
      });
      
      // Sort by createdAt descending (newest first)
      generatedNotifications.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
      
      setNotifications(generatedNotifications);
    } catch (error) {
      console.error('Error fetching notifications:', error);
    }
  };

  const handleJoinClass = async () => {
    if (!classCode.trim()) {
      toast.error('Vui lòng nhập mã lớp');
      return;
    }

    try {
      setJoining(true);
      const response = await api.post('/student/join-classroom', { classCode: classCode.trim().toUpperCase() });
      toast.success(response.data.message || 'Đã gửi yêu cầu tham gia lớp. Vui lòng đợi giáo viên duyệt.');
      setShowJoinModal(false);
      setClassCode('');
      fetchPendingRequest();
    } catch (error) {
      console.error('Error joining class:', error);
      toast.error(error.response?.data?.message || 'Không thể gửi yêu cầu tham gia lớp');
    } finally {
      setJoining(false);
    }
  };

  const handleCancelRequest = async () => {
    if (!pendingRequest) return;
    if (!window.confirm('Bạn có chắc chắn muốn hủy yêu cầu tham gia lớp?')) return;

    try {
      setCancellingRequest(true);
      await api.delete(`/student/enrollment-requests/${pendingRequest.id}`);
      toast.success('Đã hủy yêu cầu tham gia lớp');
      setPendingRequest(null);
    } catch (error) {
      toast.error(error.response?.data?.message || 'Không thể hủy yêu cầu');
    } finally {
      setCancellingRequest(false);
    }
  };

  const handleLeaveClass = async () => {
    if (!window.confirm('Bạn có chắc chắn muốn rời khỏi lớp học này?')) {
      return;
    }

    try {
      await api.post('/student/leave-classroom');
      toast.success('Đã rời khỏi lớp học');
      setClassroom(null);
      setNotifications([]);
    } catch (error) {
      console.error('Error leaving class:', error);
      toast.error('Không thể rời khỏi lớp học');
    }
  };

  const handleGoToTests = () => {
    navigate('/student/tests');
  };

  // Mark a single notification as read
  const handleMarkAsRead = useCallback((notificationId) => {
    saveReadNotification(notificationId);
    setReadNotificationIds((prev) => [...new Set([...prev, notificationId])]);
  }, []);

  // Mark all notifications as read
  const handleMarkAllAsRead = useCallback(() => {
    const allIds = notifications.map((n) => n.id);
    markAllAsRead(allIds);
    setReadNotificationIds((prev) => [...new Set([...prev, ...allIds])]);
    toast.success('Đã đánh dấu tất cả là đã đọc');
  }, [notifications]);

  // Check if notification is read
  const isNotificationRead = useCallback(
    (notificationId) => {
      return readNotificationIds.includes(notificationId);
    },
    [readNotificationIds]
  );

  // Count unread notifications
  const unreadCount = notifications.filter((n) => !isNotificationRead(n.id)).length;

  const getNotificationIcon = (type, status) => {
    if (type === 'NEW_TEST') {
      if (status === 'available') {
        return <ClipboardDocumentListIcon className="w-6 h-6 text-green-600" />;
      } else if (status === 'upcoming') {
        return <ClockIcon className="w-6 h-6 text-yellow-600" />;
      } else if (status === 'expired') {
        return <ExclamationTriangleIcon className="w-6 h-6 text-red-600" />;
      }
      return <ClipboardDocumentListIcon className="w-6 h-6 text-primary-600" />;
    }
    if (type === 'ANNOUNCEMENT') {
      return <MegaphoneIcon className="w-6 h-6 text-blue-600" />;
    }
    if (type === 'REMINDER') {
      return <BellIcon className="w-6 h-6 text-orange-600" />;
    }
    return <InformationCircleIcon className="w-6 h-6 text-gray-600" />;
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'available':
        return (
          <span className="px-2 py-1 bg-green-100 text-green-700 text-xs font-medium rounded-full">
            Có thể làm
          </span>
        );
      case 'upcoming':
        return (
          <span className="px-2 py-1 bg-yellow-100 text-yellow-700 text-xs font-medium rounded-full">
            Sắp diễn ra
          </span>
        );
      case 'expired':
        return (
          <span className="px-2 py-1 bg-red-100 text-red-700 text-xs font-medium rounded-full">
            Đã hết hạn
          </span>
        );
      default:
        return null;
    }
  };

  const formatTimeAgo = (dateString) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now - date;
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'Vừa xong';
    if (diffMins < 60) return `${diffMins} phút trước`;
    if (diffHours < 24) return `${diffHours} giờ trước`;
    if (diffDays < 7) return `${diffDays} ngày trước`;
    return date.toLocaleDateString('vi-VN');
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Lớp học của tôi</h1>
          <p className="text-gray-500 mt-1">Quản lý lớp học và xem thông báo từ giáo viên</p>
        </div>
        {!classroom && (
          <button
            onClick={() => setShowJoinModal(true)}
            className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
          >
            <PlusIcon className="w-5 h-5" />
            <span>Tham gia lớp</span>
          </button>
        )}
      </div>

      {classroom ? (
        <>
          {/* Classroom Info Card */}
          <div className="card">
            <div className="flex flex-col md:flex-row md:items-start md:justify-between gap-4">
              <div className="flex items-start space-x-4">
                <div className="p-3 bg-primary-100 rounded-xl">
                  <UserGroupIcon className="w-8 h-8 text-primary-600" />
                </div>
                <div>
                  <h2 className="text-2xl font-bold text-gray-900">{classroom.name}</h2>
                  <div className="space-y-1 mt-2 text-gray-600">
                    <p>
                      <span className="font-medium">Khối:</span> {classroom.grade}
                    </p>
                    <p>
                      <span className="font-medium">Năm học:</span> {classroom.schoolYear}
                    </p>
                    <p>
                      <span className="font-medium">Giáo viên:</span>{' '}
                      <span className="text-primary-600">{classroom.teacherName}</span>
                    </p>
                    <p>
                      <span className="font-medium">Mã lớp:</span>{' '}
                      <span className="font-mono font-semibold text-primary-600">
                        {classroom.classCode}
                      </span>
                    </p>
                  </div>
                </div>
              </div>

              <button
                onClick={handleLeaveClass}
                className="flex items-center gap-2 px-4 py-2 bg-red-100 text-red-700 rounded-lg hover:bg-red-200 transition-colors"
              >
                <ArrowRightEndOnRectangleIcon className="w-5 h-5" />
                <span>Rời lớp</span>
              </button>
            </div>
          </div>

          {/* Notifications Section */}
          <div className="card">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-2">
                <BellIcon className="w-6 h-6 text-primary-600" />
                <h3 className="text-lg font-semibold text-gray-900">
                  Thông báo ({notifications.length})
                  {unreadCount > 0 && (
                    <span className="ml-2 px-2 py-0.5 bg-red-500 text-white text-xs font-medium rounded-full">
                      {unreadCount} mới
                    </span>
                  )}
                </h3>
              </div>
              <div className="flex items-center gap-3">
                {unreadCount > 0 && (
                  <button
                    onClick={handleMarkAllAsRead}
                    className="text-sm text-gray-600 hover:text-primary-600 font-medium flex items-center gap-1"
                  >
                    <CheckCircleIcon className="w-4 h-4" />
                    Đánh dấu tất cả đã đọc
                  </button>
                )}
                <button
                  onClick={handleGoToTests}
                  className="text-sm text-primary-600 hover:text-primary-700 font-medium"
                >
                  Xem tất cả bài kiểm tra →
                </button>
              </div>
            </div>

            {notifications.length > 0 ? (
              <div className="space-y-4">
                {notifications.map((notification) => {
                  const isRead = isNotificationRead(notification.id);
                  return (
                    <div
                      key={notification.id}
                      className={`border rounded-lg p-4 transition-all hover:shadow-md relative ${
                        notification.type === 'NEW_TEST' && notification.canTake
                          ? 'border-green-300 bg-green-50'
                          : isRead
                          ? 'border-gray-200 bg-gray-50'
                          : 'border-gray-200 bg-white'
                      }`}
                    >
                      {/* Read indicator */}
                      {isRead && (
                        <div className="absolute top-2 right-2">
                          <CheckCircleSolidIcon className="w-5 h-5 text-green-500" title="Đã đọc" />
                        </div>
                      )}
                      {!isRead && (
                        <div className="absolute top-2 right-2">
                          <span className="w-3 h-3 bg-blue-500 rounded-full inline-block" title="Chưa đọc"></span>
                        </div>
                      )}
                      
                      <div className="flex items-start gap-4">
                        <div className="flex-shrink-0 p-2 bg-white rounded-lg shadow-sm">
                          {getNotificationIcon(notification.type, notification.status)}
                        </div>
                        
                        <div className="flex-1 min-w-0">
                          <div className="flex items-start justify-between gap-2 pr-6">
                            <div>
                              <h4 className={`font-semibold ${isRead ? 'text-gray-600' : 'text-gray-900'}`}>
                                {notification.title}
                              </h4>
                              {notification.subjectName && (
                                <p className="text-sm text-gray-500">{notification.subjectName}</p>
                              )}
                            </div>
                            <div className="flex items-center gap-2 flex-shrink-0">
                              {getStatusBadge(notification.status)}
                              <span className="text-xs text-gray-400">
                                {formatTimeAgo(notification.createdAt)}
                              </span>
                            </div>
                          </div>
                        
                        <p className="text-sm text-gray-600 mt-2">{notification.message}</p>
                        
                        {/* Test details */}
                        {notification.type === 'NEW_TEST' && (
                          <div className="mt-3 space-y-2">
                            <div className="flex flex-wrap gap-4 text-sm text-gray-600">
                              <span className="flex items-center gap-1">
                                <ClockIcon className="w-4 h-4" />
                                {notification.duration} phút
                              </span>
                              <span className="flex items-center gap-1">
                                <ClipboardDocumentListIcon className="w-4 h-4" />
                                {notification.questionCount} câu hỏi
                              </span>
                            </div>
                            
                            {notification.startTime && (
                              <div className="flex items-center gap-2 text-sm text-green-600">
                                <CalendarIcon className="w-4 h-4" />
                                <span>
                                  Bắt đầu: {new Date(notification.startTime).toLocaleString('vi-VN')}
                                </span>
                              </div>
                            )}
                            {notification.endTime && (
                              <div className="flex items-center gap-2 text-sm text-red-600">
                                <CalendarIcon className="w-4 h-4" />
                                <span>
                                  Hạn chót: {new Date(notification.endTime).toLocaleString('vi-VN')}
                                </span>
                              </div>
                            )}
                            
                            {/* Action button */}
                            {notification.canTake && (
                              <button
                                onClick={handleGoToTests}
                                className="mt-2 inline-flex items-center gap-2 px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition-colors"
                              >
                                <PlayIcon className="w-5 h-5" />
                                <span>Xem bài kiểm tra</span>
                              </button>
                            )}
                            
                            {notification.status === 'upcoming' && (
                              <div className="mt-2 flex items-center gap-2 text-sm text-yellow-700">
                                <ClockIcon className="w-4 h-4" />
                                <span>Chưa đến thời gian làm bài</span>
                              </div>
                            )}
                            
                            {notification.status === 'expired' && (
                              <div className="mt-2 flex items-center gap-2 text-sm text-red-600">
                                <ExclamationTriangleIcon className="w-4 h-4" />
                                <span>Đã hết hạn làm bài</span>
                              </div>
                            )}
                            
                            {/* Mark as read button */}
                            {!isRead && (
                              <button
                                onClick={() => handleMarkAsRead(notification.id)}
                                className="mt-3 inline-flex items-center gap-1 text-sm text-gray-500 hover:text-primary-600 transition-colors"
                              >
                                <EyeIcon className="w-4 h-4" />
                                <span>Đánh dấu đã đọc</span>
                              </button>
                            )}
                          </div>
                        )}
                      </div>
                    </div>
                  </div>
                  );
                })}
              </div>
            ) : (
              <div className="text-center py-12 bg-gray-50 rounded-lg">
                <BellIcon className="w-12 h-12 mx-auto text-gray-300 mb-3" />
                <p className="text-gray-500">Chưa có thông báo nào</p>
                <p className="text-sm text-gray-400 mt-1">
                  Thông báo từ giáo viên sẽ hiển thị ở đây
                </p>
              </div>
            )}
          </div>
        </>
      ) : (
        /* Pending Request State */
        pendingRequest ? (
          <div className="card">
            <div className="flex items-start gap-4">
              <div className="p-3 bg-yellow-100 rounded-xl">
                <ClockIcon className="w-8 h-8 text-yellow-600" />
              </div>
              <div className="flex-1">
                <h3 className="text-xl font-semibold text-gray-900 mb-2">
                  Đang chờ duyệt
                </h3>
                <p className="text-gray-600 mb-4">
                  Bạn đã gửi yêu cầu tham gia lớp <strong className="text-primary-600">{pendingRequest.classroomName}</strong>. 
                  Vui lòng đợi giáo viên duyệt yêu cầu của bạn.
                </p>
                <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-4 mb-4">
                  <div className="flex items-center gap-2 text-yellow-700">
                    <InformationCircleIcon className="w-5 h-5" />
                    <span className="font-medium">Thông tin yêu cầu</span>
                  </div>
                  <div className="mt-2 text-sm text-gray-600 space-y-1">
                    <p><span className="font-medium">Lớp:</span> {pendingRequest.classroomName}</p>
                    <p><span className="font-medium">Gửi lúc:</span> {new Date(pendingRequest.createdAt).toLocaleString('vi-VN')}</p>
                    {pendingRequest.message && (
                      <p><span className="font-medium">Lời nhắn:</span> {pendingRequest.message}</p>
                    )}
                  </div>
                </div>
                <button
                  onClick={handleCancelRequest}
                  disabled={cancellingRequest}
                  className="inline-flex items-center gap-2 px-4 py-2 bg-red-100 text-red-700 rounded-lg hover:bg-red-200 transition-colors disabled:opacity-50"
                >
                  {cancellingRequest ? 'Đang hủy...' : 'Hủy yêu cầu'}
                </button>
              </div>
            </div>
          </div>
        ) : (
        /* No Classroom State */
        <div className="card text-center py-12">
          <AcademicCapIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
          <h3 className="text-xl font-semibold text-gray-900 mb-2">
            Bạn chưa tham gia lớp học nào
          </h3>
          <p className="text-gray-500 mb-6">
            Nhập mã lớp do giáo viên cung cấp để tham gia lớp học
          </p>
          <button
            onClick={() => setShowJoinModal(true)}
            className="inline-flex items-center gap-2 px-6 py-3 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
          >
            <PlusIcon className="w-5 h-5" />
            <span>Tham gia lớp học</span>
          </button>
        </div>
        )
      )}

      {/* Join Class Modal */}
      {showJoinModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg w-full max-w-md">
            <div className="p-4 border-b border-gray-200 flex items-center justify-between">
              <h3 className="font-semibold text-gray-900">Tham gia lớp học</h3>
              <button
                onClick={() => setShowJoinModal(false)}
                className="text-gray-500 hover:text-gray-700"
              >
                ✕
              </button>
            </div>
            <div className="p-4 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Mã lớp học *
                </label>
                <input
                  type="text"
                  value={classCode}
                  onChange={(e) => setClassCode(e.target.value.toUpperCase())}
                  placeholder="Nhập mã lớp (VD: ABC12345)"
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500 uppercase"
                  maxLength={8}
                />
                <p className="text-xs text-gray-500 mt-1">
                  Mã lớp gồm 8 ký tự, do giáo viên cung cấp
                </p>
              </div>
            </div>
            <div className="p-4 border-t border-gray-200 flex justify-end gap-2">
              <button
                onClick={() => setShowJoinModal(false)}
                className="px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg transition-colors"
              >
                Hủy
              </button>
              <button
                onClick={handleJoinClass}
                disabled={joining || !classCode.trim()}
                className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50"
              >
                {joining ? 'Đang xử lý...' : 'Tham gia'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default MyClassrooms;
