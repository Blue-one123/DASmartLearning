import { useState, useEffect } from 'react';
import {
  PlusIcon,
  ClipboardDocumentListIcon,
  TrashIcon,
  ClockIcon,
  CalendarIcon,
  PlayIcon,
  Cog6ToothIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import api from '../../config/api';
import teacherService from '../../services/teacherService';

const TestsTab = ({ classroomId }) => {
  const [classroomTests, setClassroomTests] = useState([]);
  const [availableTests, setAvailableTests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAssignModal, setShowAssignModal] = useState(false);
  const [showScheduleModal, setShowScheduleModal] = useState(false);
  const [selectedTest, setSelectedTest] = useState(null);
  const [assigning, setAssigning] = useState(false);
  const [saving, setSaving] = useState(false);
  const [schedule, setSchedule] = useState({
    startTime: '',
    endTime: '',
  });

  useEffect(() => {
    fetchClassroomTests();
  }, [classroomId]);

  const fetchClassroomTests = async () => {
    try {
      setLoading(true);
      const response = await api.get(`/teacher/classrooms/${classroomId}/tests`);
      setClassroomTests(response.data.data || []);
    } catch (error) {
      console.error('Error fetching classroom tests:', error);
      toast.error('Không thể tải danh sách bài kiểm tra');
    } finally {
      setLoading(false);
    }
  };

  const fetchAvailableTests = async () => {
    try {
      const response = await teacherService.getMyTests();
      const assignedIds = classroomTests.map(t => t.id);
      const available = (response.data || []).filter(
        t => !assignedIds.includes(t.id) && !t.classroom
      );
      setAvailableTests(available);
    } catch (error) {
      console.error('Error fetching available tests:', error);
    }
  };

  const handleOpenAssignModal = () => {
    fetchAvailableTests();
    setShowAssignModal(true);
  };

  const handleAssignTest = async (testId) => {
    try {
      setAssigning(true);
      await api.post(`/teacher/classrooms/${classroomId}/tests/${testId}`);
      toast.success('Gán bài kiểm tra thành công');
      setShowAssignModal(false);
      fetchClassroomTests();
    } catch (error) {
      console.error('Error assigning test:', error);
      toast.error(error.response?.data?.message || 'Không thể gán bài kiểm tra');
    } finally {
      setAssigning(false);
    }
  };

  const handleRemoveTest = async (testId) => {
    if (!window.confirm('Bạn có chắc chắn muốn gỡ bài kiểm tra này khỏi lớp?')) {
      return;
    }
    try {
      await api.delete(`/teacher/classrooms/${classroomId}/tests/${testId}`);
      toast.success('Gỡ bài kiểm tra thành công');
      fetchClassroomTests();
    } catch (error) {
      console.error('Error removing test:', error);
      toast.error('Không thể gỡ bài kiểm tra');
    }
  };

  const handleOpenScheduleModal = (test) => {
    setSelectedTest(test);
    setSchedule({
      startTime: test.startTime ? formatDateTimeLocal(test.startTime) : '',
      endTime: test.endTime ? formatDateTimeLocal(test.endTime) : '',
    });
    setShowScheduleModal(true);
  };

  const formatDateTimeLocal = (dateString) => {
    const date = new Date(dateString);
    return date.toISOString().slice(0, 16);
  };

  const handleSaveSchedule = async () => {
    if (!schedule.startTime) {
      toast.error('Vui lòng chọn thời gian bắt đầu');
      return;
    }
    if (!schedule.endTime) {
      toast.error('Vui lòng chọn hạn chót nộp bài');
      return;
    }
    if (new Date(schedule.endTime) <= new Date(schedule.startTime)) {
      toast.error('Hạn chót phải sau thời gian bắt đầu');
      return;
    }

    try {
      setSaving(true);
      await api.put(`/teacher/tests/${selectedTest.id}/schedule`, {
        startTime: schedule.startTime,
        endTime: schedule.endTime,
      });
      toast.success('Cập nhật lịch kiểm tra thành công');
      setShowScheduleModal(false);
      fetchClassroomTests();
    } catch (error) {
      console.error('Error saving schedule:', error);
      toast.error(error.response?.data?.message || 'Không thể cập nhật lịch kiểm tra');
    } finally {
      setSaving(false);
    }
  };

  const handlePublishTest = async (testId) => {
    const test = classroomTests.find(t => t.id === testId);
    if (!test.startTime || !test.endTime) {
      toast.error('Vui lòng cài đặt thời gian trước khi phát hành');
      handleOpenScheduleModal(test);
      return;
    }
    try {
      await api.post(`/teacher/tests/${testId}/publish`);
      toast.success('Phát hành bài kiểm tra thành công');
      fetchClassroomTests();
    } catch (error) {
      console.error('Error publishing test:', error);
      toast.error(error.response?.data?.message || 'Không thể phát hành bài kiểm tra');
    }
  };

  const getStatusBadge = (status) => {
    const badges = {
      DRAFT: { class: 'bg-yellow-100 text-yellow-700', text: 'Nháp' },
      PUBLISHED: { class: 'bg-green-100 text-green-700', text: 'Đã phát hành' },
      ONGOING: { class: 'bg-blue-100 text-blue-700', text: 'Đang diễn ra' },
      COMPLETED: { class: 'bg-gray-100 text-gray-700', text: 'Đã kết thúc' },
    };
    return badges[status] || { class: 'bg-gray-100 text-gray-700', text: status };
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center py-12">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      {/* Header */}
      <div className="flex items-center justify-between">
        <h3 className="text-lg font-semibold text-gray-900">
          Bài kiểm tra ({classroomTests.length})
        </h3>
        <button
          onClick={handleOpenAssignModal}
          className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
        >
          <PlusIcon className="w-5 h-5" />
          <span>Thêm bài kiểm tra</span>
        </button>
      </div>

      {/* Tests List */}
      {classroomTests.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {classroomTests.map((test) => (
            <div key={test.id} className="bg-white border border-gray-200 rounded-lg p-4">
              <div className="flex items-start justify-between mb-3">
                <div className="flex items-start gap-3">
                  <div className="p-2 bg-primary-100 rounded-lg">
                    <ClipboardDocumentListIcon className="w-5 h-5 text-primary-600" />
                  </div>
                  <div>
                    <h4 className="font-semibold text-gray-900">{test.title}</h4>
                    <p className="text-sm text-gray-500">{test.subject?.name}</p>
                  </div>
                </div>
                <span className={`px-2 py-1 rounded-full text-xs font-medium ${getStatusBadge(test.status).class}`}>
                  {getStatusBadge(test.status).text}
                </span>
              </div>

              <div className="space-y-2 mb-4">
                <div className="flex items-center gap-2 text-sm text-gray-600">
                  <ClockIcon className="w-4 h-4" />
                  <span>{test.duration} phút</span>
                  <span className="mx-2">•</span>
                  <span>{test.questionCount || test.questions?.length || 0} câu hỏi</span>
                </div>
                {test.startTime && (
                  <div className="flex items-center gap-2 text-sm text-green-600">
                    <CalendarIcon className="w-4 h-4" />
                    <span>Bắt đầu: {new Date(test.startTime).toLocaleString('vi-VN')}</span>
                  </div>
                )}
                {test.endTime && (
                  <div className="flex items-center gap-2 text-sm text-red-600">
                    <CalendarIcon className="w-4 h-4" />
                    <span>Hạn chót: {new Date(test.endTime).toLocaleString('vi-VN')}</span>
                  </div>
                )}
                {!test.startTime && !test.endTime && (
                  <div className="text-sm text-orange-600 italic">
                    Chưa cài đặt thời gian
                  </div>
                )}
              </div>

              <div className="flex items-center gap-2">
                {test.status === 'DRAFT' && (
                  <>
                    <button
                      onClick={() => handleOpenScheduleModal(test)}
                      className="flex-1 flex items-center justify-center gap-1 px-3 py-2 bg-blue-100 text-blue-700 rounded-lg hover:bg-blue-200 transition-colors text-sm"
                    >
                      <Cog6ToothIcon className="w-4 h-4" />
                      Cài đặt
                    </button>
                    <button
                      onClick={() => handlePublishTest(test.id)}
                      className="flex-1 flex items-center justify-center gap-1 px-3 py-2 bg-green-100 text-green-700 rounded-lg hover:bg-green-200 transition-colors text-sm"
                    >
                      <PlayIcon className="w-4 h-4" />
                      Phát hành
                    </button>
                  </>
                )}
                <button
                  onClick={() => handleRemoveTest(test.id)}
                  className="px-3 py-2 bg-red-100 text-red-700 rounded-lg hover:bg-red-200 transition-colors"
                  title="Gỡ khỏi lớp"
                >
                  <TrashIcon className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="text-center py-12 bg-gray-50 rounded-lg">
          <ClipboardDocumentListIcon className="w-12 h-12 mx-auto text-gray-300 mb-3" />
          <p className="text-gray-500 mb-4">Chưa có bài kiểm tra nào được gán cho lớp này</p>
          <button
            onClick={handleOpenAssignModal}
            className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
          >
            Thêm bài kiểm tra
          </button>
        </div>
      )}

      {/* Assign Test Modal */}
      {showAssignModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg w-full max-w-lg max-h-[80vh] overflow-hidden">
            <div className="p-4 border-b border-gray-200 flex items-center justify-between">
              <h3 className="font-semibold text-gray-900">Chọn bài kiểm tra</h3>
              <button onClick={() => setShowAssignModal(false)} className="text-gray-500 hover:text-gray-700">✕</button>
            </div>
            <div className="max-h-[400px] overflow-y-auto">
              {availableTests.length > 0 ? (
                <div className="divide-y divide-gray-200">
                  {availableTests.map((test) => (
                    <div key={test.id} className="p-4 hover:bg-gray-50 cursor-pointer flex items-center justify-between" onClick={() => !assigning && handleAssignTest(test.id)}>
                      <div>
                        <h4 className="font-medium text-gray-900">{test.title}</h4>
                        <p className="text-sm text-gray-500">{test.subject?.name} • {test.duration} phút • {test.questionCount || 0} câu</p>
                      </div>
                      <button disabled={assigning} className="px-3 py-1.5 bg-primary-600 text-white text-sm rounded-lg hover:bg-primary-700 disabled:opacity-50">Thêm</button>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="p-8 text-center text-gray-500">
                  <p>Không có bài kiểm tra nào khả dụng</p>
                  <p className="text-sm mt-2">Hãy tạo bài kiểm tra mới trước</p>
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Schedule Modal */}
      {showScheduleModal && selectedTest && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg w-full max-w-md">
            <div className="p-4 border-b border-gray-200 flex items-center justify-between">
              <h3 className="font-semibold text-gray-900">Cài đặt thời gian</h3>
              <button onClick={() => setShowScheduleModal(false)} className="text-gray-500 hover:text-gray-700">✕</button>
            </div>
            <div className="p-4 space-y-4">
              <div className="text-sm text-gray-600 mb-4">
                <span className="font-medium">{selectedTest.title}</span>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Thời gian bắt đầu *</label>
                <input
                  type="datetime-local"
                  value={schedule.startTime}
                  onChange={(e) => setSchedule(prev => ({ ...prev, startTime: e.target.value }))}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
                <p className="text-xs text-gray-500 mt-1">Học sinh có thể bắt đầu làm bài từ thời điểm này</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Hạn chót nộp bài *</label>
                <input
                  type="datetime-local"
                  value={schedule.endTime}
                  onChange={(e) => setSchedule(prev => ({ ...prev, endTime: e.target.value }))}
                  className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-primary-500"
                />
                <p className="text-xs text-gray-500 mt-1">Học sinh không thể nộp bài sau thời điểm này</p>
              </div>
            </div>
            <div className="p-4 border-t border-gray-200 flex justify-end gap-2">
              <button onClick={() => setShowScheduleModal(false)} className="px-4 py-2 text-gray-700 hover:bg-gray-100 rounded-lg transition-colors">Hủy</button>
              <button onClick={handleSaveSchedule} disabled={saving} className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50">
                {saving ? 'Đang lưu...' : 'Lưu'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TestsTab;
