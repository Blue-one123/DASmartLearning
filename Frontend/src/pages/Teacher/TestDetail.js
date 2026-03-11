import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  ArrowLeftIcon,
  ClipboardDocumentListIcon,
  ClockIcon,
  AcademicCapIcon,
  PencilIcon,
  RocketLaunchIcon,
  BuildingOffice2Icon,
  DocumentDuplicateIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';
import { decodeHtmlEntities } from '../../utils/htmlUtils';
import PublishToClassroomsModal from '../../components/Teacher/PublishToClassroomsModal';

const TestDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [test, setTest] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showPublishModal, setShowPublishModal] = useState(false);

  useEffect(() => {
    fetchTestDetail();
  }, [id]);

  const fetchTestDetail = async () => {
    try {
      setLoading(true);
      const response = await api.get(`/teacher/tests/${id}`);
      if (response.data.success) {
        setTest(response.data.data);
      }
    } catch (error) {
      console.error('Error fetching test detail:', error);
      toast.error('Không thể tải thông tin bài kiểm tra');
      navigate('/teacher/tests');
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status) => {
    const badges = {
      DRAFT: { class: 'bg-yellow-100 text-yellow-700', text: 'Nháp' },
      PUBLISHED: { class: 'bg-green-100 text-green-700', text: 'Đã phát hành' },
      ONGOING: { class: 'bg-blue-100 text-blue-700', text: 'Đang diễn ra' },
      COMPLETED: { class: 'bg-gray-100 text-gray-700', text: 'Đã kết thúc' },
      ARCHIVED: { class: 'bg-red-100 text-red-700', text: 'Lưu trữ' },
    };
    return badges[status] || { class: 'bg-gray-100 text-gray-700', text: status };
  };

  const difficultyLabels = {
    EASY: 'Dễ',
    MEDIUM: 'Trung bình',
    HARD: 'Khó',
  };

  const cognitiveLevelLabels = {
    REMEMBER: 'Nhận biết',
    UNDERSTAND: 'Thông hiểu',
    APPLY: 'Vận dụng',
    ANALYZE: 'Vận dụng cao',
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
      </div>
    );
  }

  if (!test) {
    return (
      <div className="text-center py-12">
        <p className="text-gray-500">Không tìm thấy bài kiểm tra</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={() => navigate('/teacher/tests')}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <ArrowLeftIcon className="w-5 h-5 text-gray-600" />
          </button>
          <div>
            <div className="flex items-center gap-3">
              <h1 className="text-2xl font-bold text-gray-900">{test.title}</h1>
              <span className={`px-3 py-1 rounded-full text-sm font-medium ${getStatusBadge(test.status).class}`}>
                {getStatusBadge(test.status).text}
              </span>
              {test.isAIGenerated && (
                <span className="text-xs bg-purple-100 text-purple-700 px-2 py-1 rounded-full flex items-center">
                  <RocketLaunchIcon className="w-3 h-3 mr-1" />
                  AI
                </span>
              )}
            </div>
            {test.description && (
              <p className="text-gray-600 mt-1">{test.description}</p>
            )}
          </div>
        </div>
        <div className="flex items-center gap-2">
          {/* Show publish to other classrooms button if test is published and has a classroom */}
          {test.classroom && (test.status === 'PUBLISHED' || test.status === 'ONGOING' || test.status === 'DRAFT') && (
            <button
              onClick={() => setShowPublishModal(true)}
              className="px-4 py-2 bg-green-100 text-green-700 rounded-lg hover:bg-green-200 transition-colors flex items-center gap-2"
              title="Phát hành bài kiểm tra này cho các lớp khác cùng khối"
            >
              <DocumentDuplicateIcon className="w-4 h-4" />
              Phát hành cho lớp khác
            </button>
          )}
          <button
            onClick={() => navigate(`/teacher/tests/${id}/edit`)}
            className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors flex items-center gap-2"
          >
            <PencilIcon className="w-4 h-4" />
            Chỉnh sửa
          </button>
        </div>
      </div>

      {/* Classroom Info */}
      {test.classroom && (
        <div className="bg-gradient-to-r from-blue-50 to-indigo-50 rounded-lg border border-blue-200 p-4">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-blue-100 rounded-lg">
              <BuildingOffice2Icon className="w-5 h-5 text-blue-600" />
            </div>
            <div>
              <p className="text-sm text-blue-600">Lớp được gán</p>
              <p className="font-semibold text-blue-900">{test.classroom.name}</p>
            </div>
          </div>
        </div>
      )}

      {/* Test Info */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <div className="bg-white rounded-lg border border-gray-200 p-4">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-blue-100 rounded-lg">
              <AcademicCapIcon className="w-5 h-5 text-blue-600" />
            </div>
            <div>
              <p className="text-sm text-gray-500">Môn học</p>
              <p className="font-semibold">{test.subject?.name || 'Chưa xác định'}</p>
            </div>
          </div>
        </div>
        <div className="bg-white rounded-lg border border-gray-200 p-4">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-green-100 rounded-lg">
              <ClockIcon className="w-5 h-5 text-green-600" />
            </div>
            <div>
              <p className="text-sm text-gray-500">Thời gian</p>
              <p className="font-semibold">{test.duration} phút</p>
            </div>
          </div>
        </div>
        <div className="bg-white rounded-lg border border-gray-200 p-4">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-purple-100 rounded-lg">
              <ClipboardDocumentListIcon className="w-5 h-5 text-purple-600" />
            </div>
            <div>
              <p className="text-sm text-gray-500">Số câu hỏi</p>
              <p className="font-semibold">{test.questions?.length || 0} câu</p>
            </div>
          </div>
        </div>
        <div className="bg-white rounded-lg border border-gray-200 p-4">
          <div className="flex items-center gap-3">
            <div className="p-2 bg-orange-100 rounded-lg">
              <span className="text-orange-600 font-bold text-sm">Đ</span>
            </div>
            <div>
              <p className="text-sm text-gray-500">Tổng điểm</p>
              <p className="font-semibold">{test.totalPoints} điểm</p>
            </div>
          </div>
        </div>
      </div>

      {/* Questions List */}
      <div className="bg-white rounded-lg border border-gray-200">
        <div className="p-4 border-b border-gray-200">
          <h2 className="text-lg font-semibold text-gray-900">Danh sách câu hỏi</h2>
        </div>
        <div className="divide-y divide-gray-200">
          {test.questions && test.questions.length > 0 ? (
            test.questions.map((question, index) => (
              <div key={question.id} className="p-4">
                <div className="flex items-start gap-3">
                  <span className="flex-shrink-0 w-8 h-8 bg-primary-100 text-primary-700 rounded-full flex items-center justify-center font-semibold text-sm">
                    {index + 1}
                  </span>
                  <div className="flex-1">
                    <p className="text-gray-900" dangerouslySetInnerHTML={{ __html: decodeHtmlEntities(question.content || '') }} />
                    <div className="flex items-center gap-2 mt-2 flex-wrap">
                      <span className="text-xs bg-gray-100 text-gray-600 px-2 py-0.5 rounded">
                        {question.type === 'MULTIPLE_CHOICE' ? 'Trắc nghiệm' : 'Tự luận'}
                      </span>
                      <span className="text-xs bg-blue-100 text-blue-700 px-2 py-0.5 rounded">
                        {difficultyLabels[question.difficulty] || question.difficulty}
                      </span>
                      <span className="text-xs bg-green-100 text-green-700 px-2 py-0.5 rounded">
                        {cognitiveLevelLabels[question.cognitiveLevel] || question.cognitiveLevel}
                      </span>
                      <span className="text-xs text-gray-500">
                        {question.points || 10} điểm
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            ))
          ) : (
            <div className="p-8 text-center">
              <p className="text-gray-500">Chưa có câu hỏi nào trong bài kiểm tra</p>
            </div>
          )}
        </div>
      </div>

      {/* Publish to Multiple Classrooms Modal */}
      <PublishToClassroomsModal
        isOpen={showPublishModal}
        onClose={() => setShowPublishModal(false)}
        testId={id}
        testTitle={test?.title}
        onSuccess={() => {
          toast.success('Đã phát hành bài kiểm tra cho các lớp khác');
          fetchTestDetail();
        }}
      />
    </div>
  );
};

export default TestDetail;
