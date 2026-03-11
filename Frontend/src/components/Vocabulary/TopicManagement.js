import React, { useState, useEffect } from 'react';
import vocabularyService from '../../services/vocabularyService';
import { LoadingSpinner, ErrorAlert } from '../Common';

const TopicManagement = () => {
  const [topics, setTopics] = useState([]);
  const [levels, setLevels] = useState([]);
  const [selectedLevel, setSelectedLevel] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingTopic, setEditingTopic] = useState(null);
  const [formData, setFormData] = useState({
    levelId: '',
    name: '',
    description: '',
    imageUrl: '',
    orderIndex: 0
  });

  useEffect(() => {
    fetchLevels();
  }, []);

  useEffect(() => {
    if (selectedLevel) {
      fetchTopics();
    }
  }, [selectedLevel]);

  const fetchLevels = async () => {
    try {
      const data = await vocabularyService.getAllLevels();
      setLevels(data);
      if (data.length > 0 && !selectedLevel) {
        setSelectedLevel(data[0].id.toString());
      }
    } catch (err) {
      setError(err.message || 'Không thể tải danh sách cấp độ');
    }
  };

  const fetchTopics = async () => {
    try {
      setLoading(true);
      const data = await vocabularyService.getTopics(selectedLevel);
      setTopics(data);
      setError(null);
    } catch (err) {
      setError(err.message || 'Không thể tải danh sách chủ đề');
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (topic = null) => {
    if (topic) {
      setEditingTopic(topic);
      setFormData({
        levelId: topic.levelId.toString(),
        name: topic.name,
        description: topic.description || '',
        imageUrl: topic.imageUrl || '',
        orderIndex: topic.orderIndex
      });
    } else {
      setEditingTopic(null);
      setFormData({
        levelId: selectedLevel,
        name: '',
        description: '',
        imageUrl: '',
        orderIndex: topics.length + 1
      });
    }
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingTopic(null);
    setFormData({
      levelId: '',
      name: '',
      description: '',
      imageUrl: '',
      orderIndex: 0
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const submitData = {
        ...formData,
        levelId: parseInt(formData.levelId),
        orderIndex: parseInt(formData.orderIndex)
      };

      if (editingTopic) {
        await vocabularyService.updateTopic(editingTopic.id, submitData);
      } else {
        await vocabularyService.createTopic(submitData);
      }
      await fetchTopics();
      handleCloseModal();
    } catch (err) {
      setError(err.message || 'Không thể lưu chủ đề');
    }
  };

  const handleToggleStatus = async (topicId) => {
    try {
      await vocabularyService.toggleTopicStatus(topicId);
      await fetchTopics();
    } catch (err) {
      setError(err.message || 'Không thể thay đổi trạng thái');
    }
  };

  if (loading && !levels.length) return <LoadingSpinner />;

  return (
    <div>
      {error && <ErrorAlert message={error} onClose={() => setError(null)} />}

      {/* Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Quản lý Chủ đề</h2>
          <p className="mt-1 text-sm text-gray-500">
            Quản lý các chủ đề từ vựng theo cấp độ
          </p>
        </div>
        <button
          onClick={() => handleOpenModal()}
          disabled={!selectedLevel}
          className="inline-flex items-center px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:bg-gray-400 disabled:cursor-not-allowed"
        >
          <svg className="mr-2 h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
          </svg>
          Thêm Chủ đề
        </button>
      </div>

      {/* Level Filter */}
      <div className="mb-6">
        <label className="block text-sm font-medium text-gray-700 mb-2">
          Lọc theo Cấp độ
        </label>
        <select
          value={selectedLevel}
          onChange={(e) => setSelectedLevel(e.target.value)}
          className="block w-full max-w-xs border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
        >
          <option value="">-- Chọn cấp độ --</option>
          {levels.map((level) => (
            <option key={level.id} value={level.id}>
              {level.name} ({level.code})
            </option>
          ))}
        </select>
      </div>

      {/* Topics Grid */}
      {loading ? (
        <LoadingSpinner />
      ) : topics.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-lg shadow">
          <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
          <h3 className="mt-2 text-sm font-medium text-gray-900">Chưa có chủ đề</h3>
          <p className="mt-1 text-sm text-gray-500">
            Bắt đầu bằng cách tạo chủ đề mới cho cấp độ này
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {topics.map((topic) => (
            <div key={topic.id} className="bg-white overflow-hidden shadow rounded-lg">
              {topic.imageUrl && (
                <div className="h-48 w-full overflow-hidden bg-gray-200">
                  <img
                    src={topic.imageUrl}
                    alt={topic.name}
                    className="h-full w-full object-cover"
                  />
                </div>
              )}
              <div className="px-4 py-5 sm:p-6">
                <div className="flex items-center justify-between mb-2">
                  <h3 className="text-lg font-medium text-gray-900">
                    {topic.name}
                  </h3>
                  {topic.isActive ? (
                    <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                      Hoạt động
                    </span>
                  ) : (
                    <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                      Tạm dừng
                    </span>
                  )}
                </div>
                {topic.description && (
                  <p className="text-sm text-gray-500 mb-4">
                    {topic.description}
                  </p>
                )}
                <div className="flex items-center text-sm text-gray-500 mb-4">
                  <span>Thứ tự: {topic.orderIndex}</span>
                  <span className="mx-2">•</span>
                  <span>{topic.vocabularyCount || 0} từ vựng</span>
                </div>
                <div className="flex space-x-2">
                  <button
                    onClick={() => handleToggleStatus(topic.id)}
                    className="flex-1 inline-flex justify-center items-center px-3 py-2 border border-gray-300 shadow-sm text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                  >
                    {topic.isActive ? 'Tạm dừng' : 'Kích hoạt'}
                  </button>
                  <button
                    onClick={() => handleOpenModal(topic)}
                    className="flex-1 inline-flex justify-center items-center px-3 py-2 border border-gray-300 shadow-sm text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                  >
                    Sửa
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Create/Edit Modal */}
      {showModal && (
        <div className="fixed z-10 inset-0 overflow-y-auto">
          <div className="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
            <div className="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" onClick={handleCloseModal}></div>

            <div className="inline-block align-bottom bg-white rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full">
              <form onSubmit={handleSubmit}>
                <div className="bg-white px-4 pt-5 pb-4 sm:p-6 sm:pb-4">
                  <h3 className="text-lg leading-6 font-medium text-gray-900 mb-4">
                    {editingTopic ? 'Sửa Chủ đề' : 'Thêm Chủ đề mới'}
                  </h3>

                  <div className="space-y-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700">
                        Cấp độ <span className="text-red-500">*</span>
                      </label>
                      <select
                        required
                        value={formData.levelId}
                        onChange={(e) => setFormData({ ...formData, levelId: e.target.value })}
                        className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                      >
                        <option value="">-- Chọn cấp độ --</option>
                        {levels.map((level) => (
                          <option key={level.id} value={level.id}>
                            {level.name} ({level.code})
                          </option>
                        ))}
                      </select>
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700">
                        Tên chủ đề <span className="text-red-500">*</span>
                      </label>
                      <input
                        type="text"
                        required
                        value={formData.name}
                        onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                        className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                        placeholder="VD: School, Family, Travel"
                      />
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700">
                        Mô tả
                      </label>
                      <textarea
                        value={formData.description}
                        onChange={(e) => setFormData({ ...formData, description: e.target.value })}
                        rows={3}
                        className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                        placeholder="Mô tả về chủ đề này"
                      />
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700">
                        URL Hình ảnh
                      </label>
                      <input
                        type="url"
                        value={formData.imageUrl}
                        onChange={(e) => setFormData({ ...formData, imageUrl: e.target.value })}
                        className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                        placeholder="https://example.com/image.jpg"
                      />
                      {formData.imageUrl && (
                        <div className="mt-2">
                          <img
                            src={formData.imageUrl}
                            alt="Preview"
                            className="h-32 w-auto rounded border"
                            onError={(e) => {
                              e.target.style.display = 'none';
                            }}
                          />
                        </div>
                      )}
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700">
                        Thứ tự hiển thị <span className="text-red-500">*</span>
                      </label>
                      <input
                        type="number"
                        required
                        min="1"
                        value={formData.orderIndex}
                        onChange={(e) => setFormData({ ...formData, orderIndex: parseInt(e.target.value) })}
                        className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                      />
                    </div>
                  </div>
                </div>

                <div className="bg-gray-50 px-4 py-3 sm:px-6 sm:flex sm:flex-row-reverse">
                  <button
                    type="submit"
                    className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-blue-600 text-base font-medium text-white hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:ml-3 sm:w-auto sm:text-sm"
                  >
                    {editingTopic ? 'Cập nhật' : 'Tạo mới'}
                  </button>
                  <button
                    type="button"
                    onClick={handleCloseModal}
                    className="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:mt-0 sm:ml-3 sm:w-auto sm:text-sm"
                  >
                    Hủy
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default TopicManagement;
