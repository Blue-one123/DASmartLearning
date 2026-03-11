import { useState, useEffect } from 'react';
import {
  XMarkIcon,
  CheckCircleIcon,
  ExclamationTriangleIcon,
  BuildingOfficeIcon,
  UserGroupIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';

const PublishToClassroomsModal = ({ isOpen, onClose, testId, testTitle, onSuccess }) => {
  const [loading, setLoading] = useState(true);
  const [publishing, setPublishing] = useState(false);
  const [data, setData] = useState(null);
  const [selectedClassrooms, setSelectedClassrooms] = useState([]);
  const [publishNow, setPublishNow] = useState(true);

  useEffect(() => {
    if (isOpen && testId) {
      fetchAvailableClassrooms();
    }
  }, [isOpen, testId]);

  const fetchAvailableClassrooms = async () => {
    try {
      setLoading(true);
      const response = await api.get(`/teacher/tests/${testId}/available-classrooms`);
      if (response.data.success) {
        setData(response.data.data);
        setSelectedClassrooms([]);
      }
    } catch (error) {
      console.error('Error fetching classrooms:', error);
      toast.error('Không thể tải danh sách lớp');
    } finally {
      setLoading(false);
    }
  };

  const toggleClassroom = (classroomId) => {
    setSelectedClassrooms(prev => {
      if (prev.includes(classroomId)) {
        return prev.filter(id => id !== classroomId);
      } else {
        return [...prev, classroomId];
      }
    });
  };

  const selectAll = () => {
    if (!data?.availableClassrooms) return;
    const availableIds = data.availableClassrooms
      .filter(c => !c.hasTest)
      .map(c => c.id);
    setSelectedClassrooms(availableIds);
  };

  const deselectAll = () => {
    setSelectedClassrooms([]);
  };

  const handlePublish = async () => {
    if (selectedClassrooms.length === 0) {
      toast.error('Vui lòng chọn ít nhất một lớp');
      return;
    }

    try {
      setPublishing(true);
      const response = await api.post(`/teacher/tests/${testId}/publish-to-multiple`, {
        classroomIds: selectedClassrooms,
        publishNow: publishNow,
      });

      if (response.data.success) {
        const result = response.data.data;
        toast.success(response.data.message);
        
        if (result.errors && result.errors.length > 0) {
          result.errors.forEach(err => toast.error(err));
        }
        
        onSuccess && onSuccess(result);
        onClose();
      }
    } catch (error) {
      console.error('Error publishing:', error);
      toast.error(error.response?.data?.message || 'Lỗi khi phát hành bài kiểm tra');
    } finally {
      setPublishing(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto">
      <div className="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center sm:p-0">
        {/* Backdrop */}
        <div 
          className="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity"
          onClick={onClose}
        />

        {/* Modal */}
        <div className="relative inline-block w-full max-w-lg p-6 my-8 overflow-hidden text-left align-middle transition-all transform bg-white shadow-xl rounded-2xl">
          {/* Header */}
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-lg font-semibold text-gray-900">
              Phát hành cho các lớp khác
            </h3>
            <button
              onClick={onClose}
              className="p-1 hover:bg-gray-100 rounded-full transition-colors"
            >
              <XMarkIcon className="w-5 h-5 text-gray-500" />
            </button>
          </div>

          {loading ? (
            <div className="flex items-center justify-center py-12">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
            </div>
          ) : !data || !data.availableClassrooms || data.availableClassrooms.length === 0 ? (
            <div className="text-center py-8">
              <BuildingOfficeIcon className="w-12 h-12 text-gray-400 mx-auto mb-3" />
              <p className="text-gray-500">Không có lớp nào khác cùng khối {data?.grade}</p>
              <p className="text-sm text-gray-400 mt-1">
                Bài kiểm tra đang được gán cho lớp {data?.currentClassroom}
              </p>
            </div>
          ) : (
            <>
              {/* Info */}
              <div className="bg-blue-50 rounded-lg p-3 mb-4">
                <p className="text-sm text-blue-700">
                  <strong>{testTitle || data.testTitle}</strong> - Khối {data.grade}
                </p>
                <p className="text-xs text-blue-600 mt-1">
                  Đang gán cho: {data.currentClassroom}
                </p>
              </div>

              {/* Select All / Deselect All */}
              <div className="flex items-center justify-between mb-3">
                <span className="text-sm text-gray-600">
                  Đã chọn: {selectedClassrooms.length} lớp
                </span>
                <div className="flex gap-2">
                  <button
                    onClick={selectAll}
                    className="text-sm text-primary-600 hover:text-primary-700"
                  >
                    Chọn tất cả
                  </button>
                  <span className="text-gray-300">|</span>
                  <button
                    onClick={deselectAll}
                    className="text-sm text-gray-600 hover:text-gray-700"
                  >
                    Bỏ chọn
                  </button>
                </div>
              </div>

              {/* Classroom List */}
              <div className="max-h-64 overflow-y-auto border border-gray-200 rounded-lg divide-y divide-gray-200">
                {data.availableClassrooms.map((classroom) => (
                  <label
                    key={classroom.id}
                    className={`flex items-center justify-between p-3 cursor-pointer hover:bg-gray-50 transition-colors ${
                      classroom.hasTest ? 'opacity-50 cursor-not-allowed' : ''
                    }`}
                  >
                    <div className="flex items-center gap-3">
                      <input
                        type="checkbox"
                        checked={selectedClassrooms.includes(classroom.id)}
                        onChange={() => !classroom.hasTest && toggleClassroom(classroom.id)}
                        disabled={classroom.hasTest}
                        className="w-4 h-4 text-primary-600 border-gray-300 rounded focus:ring-primary-500"
                      />
                      <div>
                        <p className="font-medium text-gray-900">{classroom.name}</p>
                        <div className="flex items-center gap-2 text-xs text-gray-500">
                          <UserGroupIcon className="w-3 h-3" />
                          <span>{classroom.studentCount} học sinh</span>
                        </div>
                      </div>
                    </div>
                    {classroom.hasTest && (
                      <span className="flex items-center gap-1 text-xs text-yellow-600 bg-yellow-50 px-2 py-1 rounded">
                        <ExclamationTriangleIcon className="w-3 h-3" />
                        Đã có
                      </span>
                    )}
                  </label>
                ))}
              </div>

              {/* Publish Option */}
              <div className="mt-4 p-3 bg-gray-50 rounded-lg">
                <label className="flex items-center gap-2 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={publishNow}
                    onChange={(e) => setPublishNow(e.target.checked)}
                    className="w-4 h-4 text-primary-600 border-gray-300 rounded focus:ring-primary-500"
                  />
                  <span className="text-sm text-gray-700">
                    Phát hành ngay sau khi sao chép
                  </span>
                </label>
                <p className="text-xs text-gray-500 mt-1 ml-6">
                  {publishNow 
                    ? 'Học sinh có thể làm bài ngay' 
                    : 'Bài kiểm tra sẽ ở trạng thái nháp, bạn có thể phát hành sau'}
                </p>
              </div>

              {/* Actions */}
              <div className="flex justify-end gap-3 mt-6">
                <button
                  onClick={onClose}
                  className="px-4 py-2 text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200 transition-colors"
                >
                  Hủy
                </button>
                <button
                  onClick={handlePublish}
                  disabled={publishing || selectedClassrooms.length === 0}
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-2"
                >
                  {publishing ? (
                    <>
                      <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                      Đang xử lý...
                    </>
                  ) : (
                    <>
                      <CheckCircleIcon className="w-4 h-4" />
                      Phát hành ({selectedClassrooms.length} lớp)
                    </>
                  )}
                </button>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
};

export default PublishToClassroomsModal;
