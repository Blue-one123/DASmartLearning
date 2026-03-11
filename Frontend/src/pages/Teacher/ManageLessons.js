import { useState, useEffect, useCallback } from 'react';
import {
  PlusIcon,
  PencilIcon,
  TrashIcon,
  EyeIcon,
  EyeSlashIcon,
  PlayIcon,
  MagnifyingGlassIcon,
  FunnelIcon,
  ClockIcon,
  ChartBarIcon,
} from '@heroicons/react/24/outline';
import toast from 'react-hot-toast';
import { useAuth } from '../../context/AuthContext';
import { Breadcrumb, ConfirmDialog, EmptyState } from '../../components/Common';
import lessonService from '../../services/lessonService';
import subjectService from '../../services/subjectService';

const ManageLessons = () => {
  const { user } = useAuth();
  const [lessons, setLessons] = useState([]);
  const [loading, setLoading] = useState(true);
  const [subjects, setSubjects] = useState([]);
  const [topics, setTopics] = useState([]);
  
  // Filters
  const [search, setSearch] = useState('');
  const [subjectId, setSubjectId] = useState('');
  const [topicId, setTopicId] = useState('');
  const [showMyLessons, setShowMyLessons] = useState(false);
  
  // Pagination
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  
  // Modal states
  const [showFormModal, setShowFormModal] = useState(false);
  const [editingLesson, setEditingLesson] = useState(null);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
  const [lessonToDelete, setLessonToDelete] = useState(null);
  
  // Form state
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    videoUrl: '',
    thumbnailUrl: '',
    durationMinutes: '',
    subjectId: '',
    topicId: '',
    grade: '',
    orderIndex: 0,
    isPublished: false,
  });

  const breadcrumbItems = [
    { label: 'Trang chủ', href: '/teacher' },
    { label: 'Quản lý bài giảng' },
  ];

  const loadSubjects = async () => {
    try {
      const response = await subjectService.getAllSubjects();
      setSubjects(response.data || response || []);
    } catch (error) {
      console.error('Error loading subjects:', error);
    }
  };

  const loadTopics = async (subId) => {
    if (!subId) {
      setTopics([]);
      return;
    }
    try {
      const response = await subjectService.getSubjectTopics(subId);
      setTopics(response.data || response || []);
    } catch (error) {
      console.error('Error loading topics:', error);
      setTopics([]);
    }
  };


  const loadLessons = useCallback(async () => {
    setLoading(true);
    try {
      const params = {
        search: search || undefined,
        subjectId: subjectId || undefined,
        topicId: topicId || undefined,
        creatorId: showMyLessons ? user?.id : undefined,
        page: currentPage,
        size: 10,
      };
      const response = await lessonService.getLessons(params);
      const data = response.data || response;
      if (data.content) {
        setLessons(data.content);
        setTotalPages(data.totalPages || 0);
      } else {
        setLessons(Array.isArray(data) ? data : []);
      }
    } catch (error) {
      toast.error('Không thể tải danh sách bài giảng');
    } finally {
      setLoading(false);
    }
  }, [search, subjectId, topicId, showMyLessons, currentPage, user?.id]);

  useEffect(() => {
    loadSubjects();
  }, []);

  useEffect(() => {
    loadLessons();
  }, [loadLessons]);

  useEffect(() => {
    loadTopics(subjectId);
  }, [subjectId]);

  const handleCreate = () => {
    setEditingLesson(null);
    setFormData({
      title: '',
      description: '',
      videoUrl: '',
      thumbnailUrl: '',
      durationMinutes: '',
      subjectId: '',
      topicId: '',
      grade: '',
      orderIndex: 0,
      isPublished: false,
    });
    setShowFormModal(true);
  };

  const handleEdit = (lesson) => {
    setEditingLesson(lesson);
    setFormData({
      title: lesson.title || '',
      description: lesson.description || '',
      videoUrl: lesson.videoUrl || '',
      thumbnailUrl: lesson.thumbnailUrl || '',
      durationMinutes: lesson.durationMinutes || '',
      subjectId: lesson.subjectId || '',
      topicId: lesson.topicId || '',
      grade: lesson.grade || '',
      orderIndex: lesson.orderIndex || 0,
      isPublished: lesson.isPublished || false,
    });
    if (lesson.subjectId) {
      loadTopics(lesson.subjectId);
    }
    setShowFormModal(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const data = {
        ...formData,
        durationMinutes: formData.durationMinutes ? parseInt(formData.durationMinutes) : null,
        subjectId: parseInt(formData.subjectId),
        topicId: formData.topicId ? parseInt(formData.topicId) : null,
        orderIndex: parseInt(formData.orderIndex) || 0,
      };

      if (editingLesson) {
        await lessonService.updateLesson(editingLesson.id, data);
        toast.success('Cập nhật bài giảng thành công');
      } else {
        await lessonService.createLesson(data);
        toast.success('Tạo bài giảng thành công');
      }
      setShowFormModal(false);
      loadLessons();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra');
    }
  };

  const handleDelete = async () => {
    if (!lessonToDelete) return;
    try {
      await lessonService.deleteLesson(lessonToDelete.id);
      toast.success('Xóa bài giảng thành công');
      setShowDeleteConfirm(false);
      setLessonToDelete(null);
      loadLessons();
    } catch (error) {
      toast.error(error.response?.data?.message || 'Không thể xóa bài giảng');
    }
  };

  const handleTogglePublish = async (lesson) => {
    try {
      await lessonService.togglePublish(lesson.id);
      toast.success(lesson.isPublished ? 'Đã ẩn bài giảng' : 'Đã xuất bản bài giảng');
      loadLessons();
    } catch (error) {
      toast.error('Không thể thay đổi trạng thái');
    }
  };

  const formatDuration = (minutes) => {
    if (!minutes) return '--';
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return h > 0 ? `${h}h ${m}m` : `${m} phút`;
  };


  return (
    <div className="space-y-6">
      <Breadcrumb items={breadcrumbItems} />

      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Quản lý bài giảng</h1>
          <p className="text-gray-500 mt-1">Tạo và quản lý video bài giảng cho học sinh</p>
        </div>
        <button
          onClick={handleCreate}
          className="flex items-center gap-2 px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700"
        >
          <PlusIcon className="w-5 h-5" />
          Tạo bài giảng
        </button>
      </div>

      {/* Filters */}
      <div className="card">
        <div className="flex flex-wrap gap-4 items-end">
          <div className="flex-1 min-w-[200px]">
            <label className="block text-sm font-medium text-gray-700 mb-1">Tìm kiếm</label>
            <div className="relative">
              <MagnifyingGlassIcon className="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400" />
              <input
                type="text"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Tìm theo tiêu đề..."
                className="w-full pl-10 pr-4 py-2 border rounded-lg"
              />
            </div>
          </div>
          <div className="w-48">
            <label className="block text-sm font-medium text-gray-700 mb-1">Môn học</label>
            <select
              value={subjectId}
              onChange={(e) => { setSubjectId(e.target.value); setTopicId(''); }}
              className="w-full px-3 py-2 border rounded-lg"
            >
              <option value="">Tất cả</option>
              {subjects.map((s) => (
                <option key={s.id} value={s.id}>{s.name}</option>
              ))}
            </select>
          </div>
          <div className="w-48">
            <label className="block text-sm font-medium text-gray-700 mb-1">Chủ đề</label>
            <select
              value={topicId}
              onChange={(e) => setTopicId(e.target.value)}
              disabled={!subjectId}
              className="w-full px-3 py-2 border rounded-lg disabled:bg-gray-100"
            >
              <option value="">Tất cả</option>
              {topics.map((t) => (
                <option key={t.id} value={t.id}>{t.name}</option>
              ))}
            </select>
          </div>
          <label className="flex items-center gap-2 cursor-pointer">
            <input
              type="checkbox"
              checked={showMyLessons}
              onChange={(e) => setShowMyLessons(e.target.checked)}
              className="w-4 h-4 text-primary-600 rounded"
            />
            <span className="text-sm text-gray-700">Chỉ bài giảng của tôi</span>
          </label>
        </div>
      </div>

      {/* Lessons List */}
      {loading ? (
        <div className="flex justify-center py-12">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600"></div>
        </div>
      ) : lessons.length === 0 ? (
        <EmptyState
          iconType="video"
          title="Chưa có bài giảng nào"
          description="Tạo bài giảng video đầu tiên để học sinh có thể xem"
          action={handleCreate}
          actionText="Tạo bài giảng"
        />
      ) : (
        <div className="grid gap-4">
          {lessons.map((lesson) => (
            <div key={lesson.id} className="card hover:shadow-md transition-shadow">
              <div className="flex gap-4">
                {/* Thumbnail */}
                <div className="w-48 h-28 bg-gray-200 rounded-lg overflow-hidden flex-shrink-0">
                  {lesson.thumbnailUrl ? (
                    <img src={lesson.thumbnailUrl} alt="" className="w-full h-full object-cover" />
                  ) : (
                    <div className="w-full h-full flex items-center justify-center">
                      <PlayIcon className="w-12 h-12 text-gray-400" />
                    </div>
                  )}
                </div>

                {/* Content */}
                <div className="flex-1 min-w-0">
                  <div className="flex items-start justify-between">
                    <div>
                      <h3 className="font-semibold text-gray-900 truncate">{lesson.title}</h3>
                      <p className="text-sm text-gray-500 mt-1 line-clamp-2">{lesson.description || 'Không có mô tả'}</p>
                    </div>
                    <span className={`px-2 py-1 text-xs rounded-full ${lesson.isPublished ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-600'}`}>
                      {lesson.isPublished ? 'Đã xuất bản' : 'Bản nháp'}
                    </span>
                  </div>

                  <div className="flex flex-wrap gap-4 mt-3 text-sm text-gray-500">
                    <span>{lesson.subjectName}</span>
                    {lesson.topicName && <span>• {lesson.topicName}</span>}
                    <span className="flex items-center gap-1">
                      <ClockIcon className="w-4 h-4" />
                      {formatDuration(lesson.durationMinutes)}
                    </span>
                    <span className="flex items-center gap-1">
                      <ChartBarIcon className="w-4 h-4" />
                      {lesson.viewCount || 0} lượt xem
                    </span>
                    <span>Tạo bởi: {lesson.createdByName}</span>
                  </div>

                  {/* Actions */}
                  <div className="flex gap-2 mt-3">
                    <button
                      onClick={() => handleTogglePublish(lesson)}
                      className={`flex items-center gap-1 px-3 py-1.5 text-sm rounded-lg ${lesson.isPublished ? 'text-orange-600 hover:bg-orange-50' : 'text-green-600 hover:bg-green-50'}`}
                    >
                      {lesson.isPublished ? <EyeSlashIcon className="w-4 h-4" /> : <EyeIcon className="w-4 h-4" />}
                      {lesson.isPublished ? 'Ẩn' : 'Xuất bản'}
                    </button>
                    <button
                      onClick={() => handleEdit(lesson)}
                      className="flex items-center gap-1 px-3 py-1.5 text-sm text-blue-600 hover:bg-blue-50 rounded-lg"
                    >
                      <PencilIcon className="w-4 h-4" /> Sửa
                    </button>
                    <button
                      onClick={() => { setLessonToDelete(lesson); setShowDeleteConfirm(true); }}
                      className="flex items-center gap-1 px-3 py-1.5 text-sm text-red-600 hover:bg-red-50 rounded-lg"
                    >
                      <TrashIcon className="w-4 h-4" /> Xóa
                    </button>
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}


      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex justify-center gap-2">
          {Array.from({ length: totalPages }, (_, i) => (
            <button
              key={i}
              onClick={() => setCurrentPage(i)}
              className={`px-3 py-1 rounded ${currentPage === i ? 'bg-primary-600 text-white' : 'bg-gray-100 hover:bg-gray-200'}`}
            >
              {i + 1}
            </button>
          ))}
        </div>
      )}

      {/* Form Modal */}
      {showFormModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-lg w-full max-w-2xl max-h-[90vh] overflow-y-auto">
            <div className="p-4 border-b flex justify-between items-center">
              <h3 className="text-lg font-semibold">{editingLesson ? 'Sửa bài giảng' : 'Tạo bài giảng mới'}</h3>
              <button onClick={() => setShowFormModal(false)} className="text-gray-500 hover:text-gray-700">✕</button>
            </div>
            <form onSubmit={handleSubmit} className="p-4 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Tiêu đề *</label>
                <input
                  type="text"
                  value={formData.title}
                  onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                  required
                  className="w-full px-3 py-2 border rounded-lg"
                  placeholder="Nhập tiêu đề bài giảng"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Mô tả</label>
                <textarea
                  value={formData.description}
                  onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                  rows={3}
                  className="w-full px-3 py-2 border rounded-lg"
                  placeholder="Mô tả nội dung bài giảng"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">URL Video *</label>
                <input
                  type="url"
                  value={formData.videoUrl}
                  onChange={(e) => setFormData({ ...formData, videoUrl: e.target.value })}
                  required
                  className="w-full px-3 py-2 border rounded-lg"
                  placeholder="https://youtube.com/watch?v=... hoặc link video khác"
                />
                <p className="text-xs text-gray-500 mt-1">Hỗ trợ YouTube, Vimeo hoặc link video trực tiếp</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">URL Thumbnail</label>
                <input
                  type="url"
                  value={formData.thumbnailUrl}
                  onChange={(e) => setFormData({ ...formData, thumbnailUrl: e.target.value })}
                  className="w-full px-3 py-2 border rounded-lg"
                  placeholder="Link ảnh thumbnail"
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Môn học *</label>
                  <select
                    value={formData.subjectId}
                    onChange={(e) => { setFormData({ ...formData, subjectId: e.target.value, topicId: '' }); loadTopics(e.target.value); }}
                    required
                    className="w-full px-3 py-2 border rounded-lg"
                  >
                    <option value="">Chọn môn học</option>
                    {subjects.map((s) => (
                      <option key={s.id} value={s.id}>{s.name}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Chủ đề</label>
                  <select
                    value={formData.topicId}
                    onChange={(e) => setFormData({ ...formData, topicId: e.target.value })}
                    disabled={!formData.subjectId}
                    className="w-full px-3 py-2 border rounded-lg disabled:bg-gray-100"
                  >
                    <option value="">Chọn chủ đề</option>
                    {topics.map((t) => (
                      <option key={t.id} value={t.id}>{t.name}</option>
                    ))}
                  </select>
                </div>
              </div>
              <div className="grid grid-cols-3 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Thời lượng (phút)</label>
                  <input
                    type="number"
                    value={formData.durationMinutes}
                    onChange={(e) => setFormData({ ...formData, durationMinutes: e.target.value })}
                    min="1"
                    className="w-full px-3 py-2 border rounded-lg"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Khối lớp</label>
                  <select
                    value={formData.grade}
                    onChange={(e) => setFormData({ ...formData, grade: e.target.value })}
                    className="w-full px-3 py-2 border rounded-lg"
                  >
                    <option value="">Tất cả</option>
                    <optgroup label="Tiểu học">
                      {[1, 2, 3, 4, 5].map((g) => (
                        <option key={g} value={g}>Khối {g}</option>
                      ))}
                    </optgroup>
                    <optgroup label="THCS">
                      {[6, 7, 8, 9].map((g) => (
                        <option key={g} value={g}>Khối {g}</option>
                      ))}
                    </optgroup>
                    <optgroup label="THPT">
                      {[10, 11, 12].map((g) => (
                        <option key={g} value={g}>Khối {g}</option>
                      ))}
                    </optgroup>
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Thứ tự</label>
                  <input
                    type="number"
                    value={formData.orderIndex}
                    onChange={(e) => setFormData({ ...formData, orderIndex: e.target.value })}
                    min="0"
                    className="w-full px-3 py-2 border rounded-lg"
                  />
                </div>
              </div>
              <label className="flex items-center gap-2">
                <input
                  type="checkbox"
                  checked={formData.isPublished}
                  onChange={(e) => setFormData({ ...formData, isPublished: e.target.checked })}
                  className="w-4 h-4 text-primary-600 rounded"
                />
                <span className="text-sm text-gray-700">Xuất bản ngay</span>
              </label>
              <div className="flex justify-end gap-3 pt-4 border-t">
                <button type="button" onClick={() => setShowFormModal(false)} className="px-4 py-2 border rounded-lg hover:bg-gray-50">
                  Hủy
                </button>
                <button type="submit" className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700">
                  {editingLesson ? 'Cập nhật' : 'Tạo bài giảng'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation */}
      <ConfirmDialog
        isOpen={showDeleteConfirm}
        onClose={() => { setShowDeleteConfirm(false); setLessonToDelete(null); }}
        onConfirm={handleDelete}
        title="Xóa bài giảng"
        message={`Bạn có chắc chắn muốn xóa bài giảng "${lessonToDelete?.title}"?`}
        confirmText="Xóa"
        variant="danger"
      />
    </div>
  );
};

export default ManageLessons;
