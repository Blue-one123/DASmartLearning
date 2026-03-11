import React, { useState, useEffect } from 'react';
import vocabularyService from '../../services/vocabularyService';
import { LoadingSpinner, ErrorAlert } from '../Common';
import VocabularyForm from './VocabularyForm';

const VocabularyList = () => {
  const [vocabularies, setVocabularies] = useState([]);
  const [levels, setLevels] = useState([]);
  const [topics, setTopics] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [editingVocabulary, setEditingVocabulary] = useState(null);
  
  // Filters
  const [filters, setFilters] = useState({
    levelId: '',
    topicId: '',
    status: '',
    difficulty: '',
    search: ''
  });

  // Pagination
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [pageSize] = useState(20);

  useEffect(() => {
    fetchLevels();
  }, []);

  useEffect(() => {
    if (filters.levelId) {
      fetchTopics(filters.levelId);
    } else {
      setTopics([]);
    }
  }, [filters.levelId]);

  useEffect(() => {
    fetchVocabularies();
  }, [filters, currentPage]);

  const fetchLevels = async () => {
    try {
      const data = await vocabularyService.getAllLevels();
      setLevels(data);
    } catch (err) {
      setError(err.message || 'Không thể tải danh sách cấp độ');
    }
  };

  const fetchTopics = async (levelId) => {
    try {
      const data = await vocabularyService.getTopicsByLevel(levelId);
      setTopics(data);
    } catch (err) {
      console.error('Error fetching topics:', err);
    }
  };

  const fetchVocabularies = async () => {
    try {
      setLoading(true);
      const params = {
        page: currentPage,
        size: pageSize,
        ...filters
      };
      const response = await vocabularyService.getVocabularies(params);
      setVocabularies(response.content || []);
      setTotalPages(response.totalPages || 0);
      setError(null);
    } catch (err) {
      setError(err.message || 'Không thể tải danh sách từ vựng');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (key, value) => {
    setFilters({ ...filters, [key]: value });
    setCurrentPage(0);
  };

  const handleResetFilters = () => {
    setFilters({
      levelId: '',
      topicId: '',
      status: '',
      difficulty: '',
      search: ''
    });
    setCurrentPage(0);
  };

  const handleOpenForm = (vocabulary = null) => {
    setEditingVocabulary(vocabulary);
    setShowForm(true);
  };

  const handleCloseForm = () => {
    setShowForm(false);
    setEditingVocabulary(null);
  };

  const handleFormSuccess = () => {
    handleCloseForm();
    fetchVocabularies();
  };

  const handleStatusChange = async (vocabularyId, newStatus) => {
    try {
      await vocabularyService.updateVocabularyStatus(vocabularyId, newStatus);
      await fetchVocabularies();
    } catch (err) {
      setError(err.message || 'Không thể thay đổi trạng thái');
    }
  };

  const handleDelete = async (vocabularyId, word) => {
    if (!window.confirm(`Bạn có chắc muốn xóa từ "${word}"?\n\nLưu ý: Chỉ có thể xóa từ chưa có học sinh nào học. Nếu đã có học sinh học, hãy chuyển sang trạng thái ARCHIVED thay vì xóa.`)) {
      return;
    }

    try {
      await vocabularyService.deleteVocabulary(vocabularyId);
      await fetchVocabularies();
    } catch (err) {
      setError(err.message || 'Không thể xóa từ vựng');
    }
  };

  const getStatusBadge = (status) => {
    const statusConfig = {
      DRAFT: { color: 'gray', label: 'Nháp' },
      REVIEW: { color: 'yellow', label: 'Đang duyệt' },
      ACTIVE: { color: 'green', label: 'Hoạt động' },
      ARCHIVED: { color: 'red', label: 'Lưu trữ' }
    };
    const config = statusConfig[status] || statusConfig.DRAFT;
    return (
      <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-${config.color}-100 text-${config.color}-800`}>
        {config.label}
      </span>
    );
  };

  const getNextStatus = (currentStatus) => {
    const workflow = {
      DRAFT: 'REVIEW',
      REVIEW: 'ACTIVE',
      ACTIVE: 'ARCHIVED'
    };
    return workflow[currentStatus];
  };

  const getStatusButtonLabel = (currentStatus) => {
    const labels = {
      DRAFT: 'Gửi duyệt',
      REVIEW: 'Phê duyệt',
      ACTIVE: 'Lưu trữ'
    };
    return labels[currentStatus];
  };

  if (showForm) {
    return (
      <VocabularyForm
        vocabulary={editingVocabulary}
        onClose={handleCloseForm}
        onSuccess={handleFormSuccess}
      />
    );
  }

  return (
    <div>
      {error && <ErrorAlert message={error} onClose={() => setError(null)} />}

      {/* Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Quản lý Từ vựng</h2>
          <p className="mt-1 text-sm text-gray-500">
            Quản lý từ vựng tiếng Anh theo cấp độ và chủ đề
          </p>
        </div>
        <button
          onClick={() => handleOpenForm()}
          className="inline-flex items-center px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
        >
          <svg className="mr-2 h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
          </svg>
          Thêm Từ vựng
        </button>
      </div>

      {/* Filters */}
      <div className="bg-white p-4 rounded-lg shadow mb-6">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-5">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Cấp độ
            </label>
            <select
              value={filters.levelId}
              onChange={(e) => handleFilterChange('levelId', e.target.value)}
              className="block w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
            >
              <option value="">Tất cả</option>
              {levels.map((level) => (
                <option key={level.id} value={level.id}>
                  {level.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Chủ đề
            </label>
            <select
              value={filters.topicId}
              onChange={(e) => handleFilterChange('topicId', e.target.value)}
              disabled={!filters.levelId}
              className="block w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 sm:text-sm disabled:bg-gray-100"
            >
              <option value="">Tất cả</option>
              {topics.map((topic) => (
                <option key={topic.id} value={topic.id}>
                  {topic.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Trạng thái
            </label>
            <select
              value={filters.status}
              onChange={(e) => handleFilterChange('status', e.target.value)}
              className="block w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
            >
              <option value="">Tất cả</option>
              <option value="DRAFT">Nháp</option>
              <option value="REVIEW">Đang duyệt</option>
              <option value="ACTIVE">Hoạt động</option>
              <option value="ARCHIVED">Lưu trữ</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Độ khó
            </label>
            <select
              value={filters.difficulty}
              onChange={(e) => handleFilterChange('difficulty', e.target.value)}
              className="block w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
            >
              <option value="">Tất cả</option>
              <option value="1">Dễ (1)</option>
              <option value="2">Trung bình (2)</option>
              <option value="3">Khó (3)</option>
              <option value="4">Rất khó (4)</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Tìm kiếm
            </label>
            <input
              type="text"
              value={filters.search}
              onChange={(e) => handleFilterChange('search', e.target.value)}
              placeholder="Tìm từ..."
              className="block w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
            />
          </div>
        </div>

        <div className="mt-4 flex justify-end">
          <button
            onClick={handleResetFilters}
            className="inline-flex items-center px-3 py-2 border border-gray-300 shadow-sm text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
          >
            Xóa bộ lọc
          </button>
        </div>
      </div>

      {/* Vocabulary List */}
      {loading ? (
        <LoadingSpinner />
      ) : vocabularies.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-lg shadow">
          <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
          <h3 className="mt-2 text-sm font-medium text-gray-900">Không tìm thấy từ vựng</h3>
          <p className="mt-1 text-sm text-gray-500">
            Thử thay đổi bộ lọc hoặc thêm từ vựng mới
          </p>
        </div>
      ) : (
        <>
          <div className="bg-white shadow overflow-hidden sm:rounded-md">
            <ul className="divide-y divide-gray-200">
              {vocabularies.map((vocab) => (
                <li key={vocab.id}>
                  <div className="px-4 py-4 sm:px-6">
                    <div className="flex items-center justify-between">
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center space-x-3">
                          {vocab.imageUrl && (
                            <img
                              src={vocab.imageUrl}
                              alt={vocab.word}
                              className="h-16 w-16 rounded object-cover"
                            />
                          )}
                          <div className="flex-1">
                            <div className="flex items-center space-x-2">
                              <p className="text-lg font-semibold text-gray-900">
                                {vocab.word}
                              </p>
                              {vocab.phonetic && (
                                <span className="text-sm text-gray-500">
                                  /{vocab.phonetic}/
                                </span>
                              )}
                              {getStatusBadge(vocab.status)}
                              <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                Độ khó: {vocab.baseDifficulty}
                              </span>
                            </div>
                            <p className="mt-1 text-sm text-gray-600">
                              {vocab.meaningVi}
                            </p>
                            <div className="mt-2 flex items-center text-sm text-gray-500">
                              <span>{vocab.levelName}</span>
                              <span className="mx-2">•</span>
                              <span>{vocab.topicName}</span>
                              {vocab.audioUrl && (
                                <>
                                  <span className="mx-2">•</span>
                                  <span className="flex items-center">
                                    <svg className="h-4 w-4 mr-1" fill="currentColor" viewBox="0 0 20 20">
                                      <path d="M18 3a1 1 0 00-1.196-.98l-10 2A1 1 0 006 5v9.114A4.369 4.369 0 005 14c-1.657 0-3 .895-3 2s1.343 2 3 2 3-.895 3-2V7.82l8-1.6v5.894A4.37 4.37 0 0015 12c-1.657 0-3 .895-3 2s1.343 2 3 2 3-.895 3-2V3z" />
                                    </svg>
                                    Audio
                                  </span>
                                </>
                              )}
                            </div>
                          </div>
                        </div>
                      </div>
                      <div className="ml-5 flex-shrink-0 flex space-x-2">
                        {vocab.status !== 'ARCHIVED' && getNextStatus(vocab.status) && (
                          <button
                            onClick={() => handleStatusChange(vocab.id, getNextStatus(vocab.status))}
                            className="inline-flex items-center px-3 py-2 border border-transparent text-sm leading-4 font-medium rounded-md text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500"
                          >
                            {getStatusButtonLabel(vocab.status)}
                          </button>
                        )}
                        <button
                          onClick={() => handleOpenForm(vocab)}
                          className="inline-flex items-center px-3 py-2 border border-gray-300 shadow-sm text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                        >
                          Sửa
                        </button>
                        <button
                          onClick={() => handleDelete(vocab.id, vocab.word)}
                          className="inline-flex items-center px-3 py-2 border border-transparent text-sm leading-4 font-medium rounded-md text-white bg-red-600 hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500"
                          title="Xóa từ vựng"
                        >
                          <svg className="h-4 w-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                          </svg>
                        </button>
                      </div>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          </div>

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="bg-white px-4 py-3 flex items-center justify-between border-t border-gray-200 sm:px-6 mt-4 rounded-lg shadow">
              <div className="flex-1 flex justify-between sm:hidden">
                <button
                  onClick={() => setCurrentPage(Math.max(0, currentPage - 1))}
                  disabled={currentPage === 0}
                  className="relative inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 disabled:bg-gray-100 disabled:cursor-not-allowed"
                >
                  Trước
                </button>
                <button
                  onClick={() => setCurrentPage(Math.min(totalPages - 1, currentPage + 1))}
                  disabled={currentPage >= totalPages - 1}
                  className="ml-3 relative inline-flex items-center px-4 py-2 border border-gray-300 text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 disabled:bg-gray-100 disabled:cursor-not-allowed"
                >
                  Sau
                </button>
              </div>
              <div className="hidden sm:flex-1 sm:flex sm:items-center sm:justify-between">
                <div>
                  <p className="text-sm text-gray-700">
                    Trang <span className="font-medium">{currentPage + 1}</span> / <span className="font-medium">{totalPages}</span>
                  </p>
                </div>
                <div>
                  <nav className="relative z-0 inline-flex rounded-md shadow-sm -space-x-px">
                    <button
                      onClick={() => setCurrentPage(Math.max(0, currentPage - 1))}
                      disabled={currentPage === 0}
                      className="relative inline-flex items-center px-2 py-2 rounded-l-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50 disabled:bg-gray-100 disabled:cursor-not-allowed"
                    >
                      Trước
                    </button>
                    <button
                      onClick={() => setCurrentPage(Math.min(totalPages - 1, currentPage + 1))}
                      disabled={currentPage >= totalPages - 1}
                      className="relative inline-flex items-center px-2 py-2 rounded-r-md border border-gray-300 bg-white text-sm font-medium text-gray-500 hover:bg-gray-50 disabled:bg-gray-100 disabled:cursor-not-allowed"
                    >
                      Sau
                    </button>
                  </nav>
                </div>
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default VocabularyList;
