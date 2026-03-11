import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  ClipboardDocumentListIcon,
  PencilIcon,
  TrashIcon,
  RocketLaunchIcon,
  PencilSquareIcon,
  DocumentDuplicateIcon,
} from '@heroicons/react/24/outline';
import teacherService from '../../services/teacherService';
import toast from 'react-hot-toast';
import PublishToClassroomsModal from '../../components/Teacher/PublishToClassroomsModal';

const MyTests = () => {
  const navigate = useNavigate();
  const [tests, setTests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showPublishModal, setShowPublishModal] = useState(false);
  const [selectedTestForPublish, setSelectedTestForPublish] = useState(null);

  useEffect(() => {
    fetchTests();
  }, []);

  const fetchTests = async () => {
    try {
      setLoading(true);
      const response = await teacherService.getMyTests();
      setTests(response.data || []);
    } catch (error) {
      console.error('Error fetching tests:', error);
      toast.error('Không thể tải danh sách bài kiểm tra');
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status) => {
    const badges = {
      DRAFT: { class: 'badge-warning', text: 'Nháp' },
      PUBLISHED: { class: 'badge-success', text: 'Đã phát hành' },
      ONGOING: { class: 'badge-info', text: 'Đang diễn ra' },
      COMPLETED: { class: 'badge', text: 'Đã kết thúc' },
      ARCHIVED: { class: 'badge-danger', text: 'Lưu trữ' },
    };
    return badges[status] || { class: 'badge', text: status };
  };

  const handleViewDetail = (testId) => {
    navigate(`/teacher/tests/${testId}`);
  };

  const handleEdit = (testId) => {
    navigate(`/teacher/tests/${testId}/edit`);
  };

  const handleDelete = async (testId, testTitle) => {
    if (!window.confirm(`Bạn có chắc chắn muốn xóa bài kiểm tra "${testTitle}"?`)) {
      return;
    }
    
    try {
      await teacherService.deleteTest(testId);
      toast.success('Xóa bài kiểm tra thành công');
      fetchTests(); // Reload list
    } catch (error) {
      console.error('Error deleting test:', error);
      toast.error(error.userMessage || 'Không thể xóa bài kiểm tra');
    }
  };

  const handlePublishToOtherClasses = (test) => {
    setSelectedTestForPublish(test);
    setShowPublishModal(true);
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
          <h1 className="text-3xl font-bold text-gray-900">Bài kiểm tra</h1>
          <p className="text-gray-600 mt-1">Quản lý các bài kiểm tra của bạn</p>
        </div>
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/teacher/tests/auto-generate')}
            className="px-4 py-2 bg-purple-600 text-white rounded-lg hover:bg-purple-700 transition-colors flex items-center gap-2"
          >
            <RocketLaunchIcon className="w-5 h-5" />
            <span>Tạo đề tự động</span>
          </button>
          <button
            onClick={() => navigate('/teacher/tests/manual-create')}
            className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors flex items-center gap-2"
          >
            <PencilSquareIcon className="w-5 h-5" />
            <span>Tạo đề thủ công</span>
          </button>
        </div>
      </div>

      {/* Tests Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {tests.map((test) => (
          <div key={test.id} className="card hover:shadow-lg transition-shadow">
            <div className="flex items-start justify-between mb-4">
              <div className="flex-1">
                <h3 className="text-lg font-bold text-gray-900 mb-2">{test.title}</h3>
                <p className="text-sm text-gray-600 line-clamp-2">{test.description}</p>
              </div>
              <ClipboardDocumentListIcon className="w-6 h-6 text-gray-400 ml-2" />
            </div>

            <div className="space-y-2 mb-4">
              <div className="flex items-center justify-between text-sm">
                <span className="text-gray-600">Môn học:</span>
                <span className="font-medium">{test.subject?.name || 'Chưa xác định'}</span>
              </div>
              <div className="flex items-center justify-between text-sm">
                <span className="text-gray-600">Lớp:</span>
                <span className="font-medium">{test.classroom?.name || 'Chưa gán'}</span>
              </div>
              <div className="flex items-center justify-between text-sm">
                <span className="text-gray-600">Thời gian:</span>
                <span className="font-medium">{test.duration} phút</span>
              </div>
              <div className="flex items-center justify-between text-sm">
                <span className="text-gray-600">Tổng điểm:</span>
                <span className="font-medium">{test.totalPoints} điểm</span>
              </div>
            </div>

            <div className="flex items-center justify-between mb-4">
              <span className={`badge ${getStatusBadge(test.status).class}`}>
                {getStatusBadge(test.status).text}
              </span>
              {test.isAIGenerated && (
                <span className="text-xs bg-purple-100 text-purple-700 px-2 py-1 rounded-full flex items-center">
                  <RocketLaunchIcon className="w-3 h-3 mr-1" />
                  AI
                </span>
              )}
            </div>

            <div className="flex space-x-2">
              <button 
                onClick={() => handleViewDetail(test.id)}
                className="flex-1 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors text-sm"
              >
                Xem chi tiết
              </button>
              {test.classroom && (
                <button 
                  onClick={() => handlePublishToOtherClasses(test)}
                  className="px-4 py-2 bg-green-100 text-green-700 rounded-lg hover:bg-green-200 transition-colors"
                  title="Phát hành cho lớp khác cùng khối"
                >
                  <DocumentDuplicateIcon className="w-5 h-5" />
                </button>
              )}
              <button 
                onClick={() => handleEdit(test.id)}
                className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors"
                title="Chỉnh sửa"
              >
                <PencilIcon className="w-5 h-5" />
              </button>
              <button 
                onClick={() => handleDelete(test.id, test.title)}
                className="px-4 py-2 bg-red-100 text-red-700 rounded-lg hover:bg-red-200 transition-colors"
                title="Xóa"
              >
                <TrashIcon className="w-5 h-5" />
              </button>
            </div>
          </div>
        ))}

        {tests.length === 0 && (
          <div className="col-span-full text-center py-12">
            <ClipboardDocumentListIcon className="w-16 h-16 mx-auto text-gray-300 mb-4" />
            <p className="text-gray-500">Bạn chưa có bài kiểm tra nào</p>
            <div className="mt-4 flex items-center justify-center gap-3">
              <button
                onClick={() => navigate('/teacher/tests/auto-generate')}
                className="px-4 py-2 bg-purple-600 text-white rounded-lg hover:bg-purple-700 transition-colors flex items-center gap-2"
              >
                <RocketLaunchIcon className="w-5 h-5" />
                <span>Tạo đề tự động</span>
              </button>
              <button
                onClick={() => navigate('/teacher/tests/manual-create')}
                className="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors flex items-center gap-2"
              >
                <PencilSquareIcon className="w-5 h-5" />
                <span>Tạo đề thủ công</span>
              </button>
            </div>
          </div>
        )}
      </div>

      {/* Publish to Multiple Classrooms Modal */}
      <PublishToClassroomsModal
        isOpen={showPublishModal}
        onClose={() => {
          setShowPublishModal(false);
          setSelectedTestForPublish(null);
        }}
        testId={selectedTestForPublish?.id}
        testTitle={selectedTestForPublish?.title}
        onSuccess={() => {
          fetchTests();
        }}
      />
    </div>
  );
};

export default MyTests;
