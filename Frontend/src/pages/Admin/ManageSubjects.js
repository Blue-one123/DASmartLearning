import { useState, useEffect } from 'react';
import { 
  PlusIcon, 
  PencilIcon, 
  TrashIcon,
  ChevronDownIcon,
  ChevronRightIcon
} from '@heroicons/react/24/outline';
import subjectService from '../../services/subjectService';
import toast from 'react-hot-toast';

const ManageSubjects = () => {
  const [subjects, setSubjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [expandedSubjects, setExpandedSubjects] = useState(new Set());
  const [showSubjectModal, setShowSubjectModal] = useState(false);
  const [showTopicModal, setShowTopicModal] = useState(false);
  const [editingSubject, setEditingSubject] = useState(null);
  const [editingTopic, setEditingTopic] = useState(null);
  const [selectedSubjectId, setSelectedSubjectId] = useState(null);
  const [subjectForm, setSubjectForm] = useState({ name: '', description: '' });
  const [topicForm, setTopicForm] = useState({ name: '', description: '' });

  useEffect(() => {
    fetchSubjects();
  }, []);

  const fetchSubjects = async () => {
    try {
      setLoading(true);
      const response = await subjectService.getAllSubjects();
      setSubjects(response.data || []);
    } catch (error) {
      console.error('Error fetching subjects:', error);
      toast.error('Không thể tải danh sách môn học');
    } finally {
      setLoading(false);
    }
  };

  const toggleSubject = (subjectId) => {
    const newExpanded = new Set(expandedSubjects);
    if (newExpanded.has(subjectId)) {
      newExpanded.delete(subjectId);
    } else {
      newExpanded.add(subjectId);
    }
    setExpandedSubjects(newExpanded);
  };

  const handleCreateSubject = async (e) => {
    e.preventDefault();
    try {
      await subjectService.createSubject(subjectForm);
      toast.success('Tạo môn học thành công!');
      setShowSubjectModal(false);
      setSubjectForm({ name: '', description: '' });
      fetchSubjects();
    } catch (error) {
      console.error('Error creating subject:', error);
      toast.error('Không thể tạo môn học');
    }
  };

  const handleUpdateSubject = async (e) => {
    e.preventDefault();
    try {
      await subjectService.updateSubject(editingSubject.id, subjectForm);
      toast.success('Cập nhật môn học thành công!');
      setShowSubjectModal(false);
      setEditingSubject(null);
      setSubjectForm({ name: '', description: '' });
      fetchSubjects();
    } catch (error) {
      console.error('Error updating subject:', error);
      toast.error('Không thể cập nhật môn học');
    }
  };

  const handleDeleteSubject = async (subjectId) => {
    if (!window.confirm('Bạn có chắc muốn xóa môn học này?')) return;

    try {
      await subjectService.deleteSubject(subjectId);
      toast.success('Xóa môn học thành công!');
      fetchSubjects();
    } catch (error) {
      console.error('Error deleting subject:', error);
      toast.error('Không thể xóa môn học');
    }
  };

  const handleCreateTopic = async (e) => {
    e.preventDefault();
    try {
      await subjectService.createTopic(selectedSubjectId, topicForm);
      toast.success('Tạo chủ đề thành công!');
      setShowTopicModal(false);
      setTopicForm({ name: '', description: '' });
      setSelectedSubjectId(null);
      fetchSubjects();
    } catch (error) {
      console.error('Error creating topic:', error);
      toast.error('Không thể tạo chủ đề');
    }
  };

  const handleUpdateTopic = async (e) => {
    e.preventDefault();
    try {
      await subjectService.updateTopic(editingTopic.id, topicForm);
      toast.success('Cập nhật chủ đề thành công!');
      setShowTopicModal(false);
      setEditingTopic(null);
      setTopicForm({ name: '', description: '' });
      fetchSubjects();
    } catch (error) {
      console.error('Error updating topic:', error);
      toast.error('Không thể cập nhật chủ đề');
    }
  };

  const handleDeleteTopic = async (topicId) => {
    if (!window.confirm('Bạn có chắc muốn xóa chủ đề này?')) return;

    try {
      await subjectService.deleteTopic(topicId);
      toast.success('Xóa chủ đề thành công!');
      fetchSubjects();
    } catch (error) {
      console.error('Error deleting topic:', error);
      toast.error('Không thể xóa chủ đề');
    }
  };

  const openEditSubjectModal = (subject) => {
    setEditingSubject(subject);
    setSubjectForm({ name: subject.name, description: subject.description || '' });
    setShowSubjectModal(true);
  };

  const openEditTopicModal = (topic) => {
    setEditingTopic(topic);
    setTopicForm({ name: topic.name, description: topic.description || '' });
    setShowTopicModal(true);
  };

  const openCreateTopicModal = (subjectId) => {
    setSelectedSubjectId(subjectId);
    setShowTopicModal(true);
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
          <h1 className="text-3xl font-bold text-gray-900">Quản lý môn học</h1>
          <p className="text-gray-600 mt-1">Quản lý môn học và chủ đề trong hệ thống</p>
        </div>
        <button
          onClick={() => {
            setEditingSubject(null);
            setSubjectForm({ name: '', description: '' });
            setShowSubjectModal(true);
          }}
          className="btn-primary flex items-center space-x-2"
        >
          <PlusIcon className="w-5 h-5" />
          <span>Thêm môn học</span>
        </button>
      </div>

      {/* Subjects List */}
      <div className="space-y-4">
        {subjects.map((subject) => (
          <div key={subject.id} className="card">
            <div className="flex items-center justify-between">
              <div className="flex items-center space-x-3 flex-1">
                <button
                  onClick={() => toggleSubject(subject.id)}
                  className="text-gray-500 hover:text-gray-700"
                >
                  {expandedSubjects.has(subject.id) ? (
                    <ChevronDownIcon className="w-5 h-5" />
                  ) : (
                    <ChevronRightIcon className="w-5 h-5" />
                  )}
                </button>
                <div className="flex-1">
                  <h3 className="text-lg font-bold text-gray-900">{subject.name}</h3>
                  {subject.description && (
                    <p className="text-sm text-gray-600 mt-1">{subject.description}</p>
                  )}
                  <p className="text-sm text-gray-500 mt-1">
                    {subject.topics?.length || 0} chủ đề
                  </p>
                </div>
              </div>
              <div className="flex items-center space-x-2">
                <button
                  onClick={() => openCreateTopicModal(subject.id)}
                  className="btn-secondary text-sm"
                >
                  <PlusIcon className="w-4 h-4 mr-1 inline" />
                  Thêm chủ đề
                </button>
                <button
                  onClick={() => openEditSubjectModal(subject)}
                  className="text-primary-600 hover:text-primary-900"
                >
                  <PencilIcon className="w-5 h-5" />
                </button>
                <button
                  onClick={() => handleDeleteSubject(subject.id)}
                  className="text-red-600 hover:text-red-900"
                >
                  <TrashIcon className="w-5 h-5" />
                </button>
              </div>
            </div>

            {/* Topics */}
            {expandedSubjects.has(subject.id) && (
              <div className="mt-4 pl-8 space-y-2">
                {subject.topics && subject.topics.length > 0 ? (
                  subject.topics.map((topic) => (
                    <div
                      key={topic.id}
                      className="flex items-center justify-between p-3 bg-gray-50 rounded-lg"
                    >
                      <div className="flex-1">
                        <h4 className="font-medium text-gray-900">{topic.name}</h4>
                        {topic.description && (
                          <p className="text-sm text-gray-600 mt-1">{topic.description}</p>
                        )}
                      </div>
                      <div className="flex items-center space-x-2">
                        <button
                          onClick={() => openEditTopicModal(topic)}
                          className="text-primary-600 hover:text-primary-900"
                        >
                          <PencilIcon className="w-4 h-4" />
                        </button>
                        <button
                          onClick={() => handleDeleteTopic(topic.id)}
                          className="text-red-600 hover:text-red-900"
                        >
                          <TrashIcon className="w-4 h-4" />
                        </button>
                      </div>
                    </div>
                  ))
                ) : (
                  <p className="text-sm text-gray-500 italic">Chưa có chủ đề nào</p>
                )}
              </div>
            )}
          </div>
        ))}
      </div>

      {subjects.length === 0 && (
        <div className="card text-center py-12">
          <p className="text-gray-500">Chưa có môn học nào</p>
        </div>
      )}

      {/* Subject Modal */}
      {showSubjectModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-xl p-6 max-w-md w-full mx-4">
            <h2 className="text-2xl font-bold text-gray-900 mb-4">
              {editingSubject ? 'Sửa môn học' : 'Thêm môn học mới'}
            </h2>
            
            <form onSubmit={editingSubject ? handleUpdateSubject : handleCreateSubject} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Tên môn học
                </label>
                <input
                  type="text"
                  value={subjectForm.name}
                  onChange={(e) => setSubjectForm({ ...subjectForm, name: e.target.value })}
                  className="input-field"
                  required
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Mô tả
                </label>
                <textarea
                  value={subjectForm.description}
                  onChange={(e) => setSubjectForm({ ...subjectForm, description: e.target.value })}
                  className="input-field"
                  rows="3"
                />
              </div>

              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowSubjectModal(false);
                    setEditingSubject(null);
                    setSubjectForm({ name: '', description: '' });
                  }}
                  className="flex-1 btn-secondary"
                >
                  Hủy
                </button>
                <button type="submit" className="flex-1 btn-primary">
                  {editingSubject ? 'Cập nhật' : 'Tạo môn học'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Topic Modal */}
      {showTopicModal && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
          <div className="bg-white rounded-xl p-6 max-w-md w-full mx-4">
            <h2 className="text-2xl font-bold text-gray-900 mb-4">
              {editingTopic ? 'Sửa chủ đề' : 'Thêm chủ đề mới'}
            </h2>
            
            <form onSubmit={editingTopic ? handleUpdateTopic : handleCreateTopic} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Tên chủ đề
                </label>
                <input
                  type="text"
                  value={topicForm.name}
                  onChange={(e) => setTopicForm({ ...topicForm, name: e.target.value })}
                  className="input-field"
                  required
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Mô tả
                </label>
                <textarea
                  value={topicForm.description}
                  onChange={(e) => setTopicForm({ ...topicForm, description: e.target.value })}
                  className="input-field"
                  rows="3"
                />
              </div>

              <div className="flex space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => {
                    setShowTopicModal(false);
                    setEditingTopic(null);
                    setSelectedSubjectId(null);
                    setTopicForm({ name: '', description: '' });
                  }}
                  className="flex-1 btn-secondary"
                >
                  Hủy
                </button>
                <button type="submit" className="flex-1 btn-primary">
                  {editingTopic ? 'Cập nhật' : 'Tạo chủ đề'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default ManageSubjects;
