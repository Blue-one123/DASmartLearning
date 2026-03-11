import React, { useState, useEffect } from 'react';
import vocabularyService from '../../services/vocabularyService';
import { LoadingSpinner, ErrorAlert } from '../Common';

const PracticeTypeManagement = () => {
  const [practiceTypes, setPracticeTypes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingType, setEditingType] = useState(null);
  const [formData, setFormData] = useState({
    code: '',
    name: '',
    description: ''
  });

  useEffect(() => {
    fetchPracticeTypes();
  }, []);

  const fetchPracticeTypes = async () => {
    try {
      setLoading(true);
      const data = await vocabularyService.getAllPracticeTypes();
      setPracticeTypes(data);
      setError(null);
    } catch (err) {
      setError(err.message || 'Không thể tải danh sách loại bài tập');
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (type = null) => {
    if (type) {
      setEditingType(type);
      setFormData({
        code: type.code,
        name: type.name,
        description: type.description || ''
      });
    } else {
      setEditingType(null);
      setFormData({
        code: '',
        name: '',
        description: ''
      });
    }
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingType(null);
    setFormData({
      code: '',
      name: '',
      description: ''
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingType) {
        await vocabularyService.updatePracticeType(editingType.id, formData);
      } else {
        await vocabularyService.createPracticeType(formData);
      }
      await fetchPracticeTypes();
      handleCloseModal();
    } catch (err) {
      setError(err.message || 'Không thể lưu loại bài tập');
    }
  };

  const handleToggleStatus = async (practiceTypeId) => {
    try {
      await vocabularyService.togglePracticeTypeStatus(practiceTypeId);
      await fetchPracticeTypes();
    } catch (err) {
      setError(err.message || 'Không thể thay đổi trạng thái');
    }
  };

  const getPracticeTypeIcon = (code) => {
    const icons = {
      MC_MEANING: '📝',
      LISTEN_WRITE: '🎧',
      VI_TO_EN: '🔄',
      FILL_BLANK: '✍️',
      MATCHING: '🔗',
      NEGATIVE_RECOGNITION: '❌',
      SPEED_REVIEW: '⚡'
    };
    return icons[code] || '📋';
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div>
      {error && <ErrorAlert message={error} onClose={() => setError(null)} />}

      {/* Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Quản lý Loại Bài tập</h2>
          <p className="mt-1 text-sm text-gray-500">
            Quản lý các loại bài tập ôn tập từ vựng
          </p>
        </div>
        <button
          onClick={() => handleOpenModal()}
          className="inline-flex items-center px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
        >
          <svg className="mr-2 h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
          </svg>
          Thêm Loại Bài tập
        </button>
      </div>

      {/* Practice Types Grid */}
      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
        {practiceTypes.map((type) => (
          <div key={type.id} className="bg-white overflow-hidden shadow rounded-lg">
            <div className="px-4 py-5 sm:p-6">
              <div className="flex items-center justify-between mb-3">
                <div className="flex items-center">
                  <span className="text-3xl mr-3">{getPracticeTypeIcon(type.code)}</span>
                  <div>
                    <h3 className="text-lg font-medium text-gray-900">
                      {type.name}
                    </h3>
                    <p className="text-sm text-gray-500">
                      {type.code}
                    </p>
                  </div>
                </div>
                {type.isActive ? (
                  <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                    Hoạt động
                  </span>
                ) : (
                  <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800">
                    Tạm dừng
                  </span>
                )}
              </div>
              
              {type.description && (
                <p className="text-sm text-gray-600 mb-4">
                  {type.description}
                </p>
              )}

              <div className="flex space-x-2">
                <button
                  onClick={() => handleOpenModal(type)}
                  className="flex-1 inline-flex justify-center items-center px-4 py-2 border border-blue-300 shadow-sm text-sm font-medium rounded-md text-blue-700 bg-white hover:bg-blue-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                >
                  Sửa
                </button>
                <button
                  onClick={() => handleToggleStatus(type.id)}
                  className="flex-1 inline-flex justify-center items-center px-4 py-2 border border-gray-300 shadow-sm text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                >
                  {type.isActive ? 'Tạm dừng' : 'Kích hoạt'}
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Info Box */}
      <div className="mt-6 bg-blue-50 border border-blue-200 rounded-lg p-4">
        <div className="flex">
          <div className="flex-shrink-0">
            <svg className="h-5 w-5 text-blue-400" fill="currentColor" viewBox="0 0 20 20">
              <path fillRule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clipRule="evenodd" />
            </svg>
          </div>
          <div className="ml-3">
            <h3 className="text-sm font-medium text-blue-800">
              Thông tin về Loại Bài tập
            </h3>
            <div className="mt-2 text-sm text-blue-700">
              <ul className="list-disc list-inside space-y-1">
                <li><strong>MC_MEANING:</strong> Chọn nghĩa đúng của từ tiếng Anh</li>
                <li><strong>LISTEN_WRITE:</strong> Nghe và viết từ</li>
                <li><strong>VI_TO_EN:</strong> Chọn từ tiếng Anh từ nghĩa tiếng Việt</li>
                <li><strong>FILL_BLANK:</strong> Điền từ vào chỗ trống</li>
                <li><strong>MATCHING:</strong> Ghép cặp từ với nghĩa/hình ảnh</li>
                <li><strong>NEGATIVE_RECOGNITION:</strong> Chọn từ KHÔNG có nghĩa</li>
                <li><strong>SPEED_REVIEW:</strong> Ôn tập nhanh với giới hạn thời gian</li>
              </ul>
            </div>
          </div>
        </div>
      </div>

      {/* Create Modal */}
      {showModal && (
        <div className="fixed z-10 inset-0 overflow-y-auto">
          <div className="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
            <div className="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" onClick={handleCloseModal}></div>

            <div className="inline-block align-bottom bg-white rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full">
              <form onSubmit={handleSubmit}>
                <div className="bg-white px-4 pt-5 pb-4 sm:p-6 sm:pb-4">
                  <h3 className="text-lg leading-6 font-medium text-gray-900 mb-4">
                    {editingType ? 'Sửa Loại Bài tập' : 'Thêm Loại Bài tập mới'}
                  </h3>

                  <div className="space-y-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700">
                        Mã loại bài tập <span className="text-red-500">*</span>
                      </label>
                      <input
                        type="text"
                        required
                        value={formData.code}
                        onChange={(e) => setFormData({ ...formData, code: e.target.value })}
                        className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                        placeholder="VD: MC_MEANING, LISTEN_WRITE"
                        disabled={editingType !== null}
                      />
                      {editingType && (
                        <p className="mt-1 text-xs text-gray-500">Mã loại bài tập không thể thay đổi</p>
                      )}
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700">
                        Tên loại bài tập <span className="text-red-500">*</span>
                      </label>
                      <input
                        type="text"
                        required
                        value={formData.name}
                        onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                        className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                        placeholder="VD: Chọn nghĩa đúng"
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
                        placeholder="Mô tả về loại bài tập này"
                      />
                    </div>
                  </div>
                </div>

                <div className="bg-gray-50 px-4 py-3 sm:px-6 sm:flex sm:flex-row-reverse">
                  <button
                    type="submit"
                    className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-blue-600 text-base font-medium text-white hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:ml-3 sm:w-auto sm:text-sm"
                  >
                    {editingType ? 'Cập nhật' : 'Tạo mới'}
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

export default PracticeTypeManagement;
