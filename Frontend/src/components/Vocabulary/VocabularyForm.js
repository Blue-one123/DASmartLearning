import React, { useState, useEffect } from 'react';
import vocabularyService from '../../services/vocabularyService';
import { ErrorAlert } from '../Common';
import ImageUploader from '../Question/ImageUploader';

const VocabularyForm = ({ vocabulary, onClose, onSuccess }) => {
  const [levels, setLevels] = useState([]);
  const [topics, setTopics] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [formData, setFormData] = useState({
    word: '',
    phonetic: '',
    meaningVi: '',
    imageUrl: '',
    audioUrl: '',
    levelId: '',
    topicId: '',
    baseDifficulty: 2
  });

  useEffect(() => {
    fetchLevels();
    if (vocabulary) {
      setFormData({
        word: vocabulary.word || '',
        phonetic: vocabulary.phonetic || '',
        meaningVi: vocabulary.meaningVi || '',
        imageUrl: vocabulary.imageUrl || '',
        audioUrl: vocabulary.audioUrl || '',
        levelId: vocabulary.levelId?.toString() || '',
        topicId: vocabulary.topicId?.toString() || '',
        baseDifficulty: vocabulary.baseDifficulty || 2
      });
    }
  }, [vocabulary]);

  useEffect(() => {
    if (formData.levelId) {
      fetchTopics(formData.levelId);
    } else {
      setTopics([]);
    }
  }, [formData.levelId]);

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
      const data = await vocabularyService.getTopics(levelId);
      setTopics(data);
    } catch (err) {
      setError(err.message || 'Không thể tải danh sách chủ đề');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    // Validation - Check required fields
    if (!formData.word || !formData.word.trim()) {
      setError('Vui lòng nhập từ tiếng Anh');
      return;
    }
    
    if (!formData.meaningVi || !formData.meaningVi.trim()) {
      setError('Vui lòng nhập nghĩa tiếng Việt');
      return;
    }
    
    if (!formData.levelId) {
      setError('Vui lòng chọn cấp độ');
      return;
    }
    
    if (!formData.topicId) {
      setError('Vui lòng chọn chủ đề');
      return;
    }
    
    // Validate image for CAP1/CAP2
    const selectedLevel = levels.find(l => l.id.toString() === formData.levelId);
    if (selectedLevel && (selectedLevel.code === 'CAP1' || selectedLevel.code === 'CAP2')) {
      if (!formData.imageUrl || !formData.imageUrl.trim()) {
        setError('Hình ảnh bắt buộc cho cấp độ CAP1 và CAP2');
        return;
      }
    }

    try {
      setLoading(true);
      setError(null);
      
      const submitData = {
        ...formData,
        levelId: parseInt(formData.levelId),
        topicId: parseInt(formData.topicId),
        baseDifficulty: parseInt(formData.baseDifficulty)
      };

      console.log('Submitting vocabulary data:', submitData);

      if (vocabulary) {
        await vocabularyService.updateVocabulary(vocabulary.id, submitData);
      } else {
        await vocabularyService.createVocabulary(submitData);
      }
      
      onSuccess();
    } catch (err) {
      console.error('Error saving vocabulary:', err);
      
      // Extract detailed error message
      let errorMessage = 'Không thể lưu từ vựng';
      
      if (err.response && err.response.data) {
        if (err.response.data.message) {
          errorMessage = err.response.data.message;
        } else if (err.response.data.errors) {
          // Handle validation errors
          const errors = err.response.data.errors;
          const errorMessages = Object.entries(errors)
            .map(([field, message]) => `${field}: ${message}`)
            .join(', ');
          errorMessage = `Lỗi xác thực: ${errorMessages}`;
        }
      } else if (err.message) {
        errorMessage = err.message;
      }
      
      setError(errorMessage);
    } finally {
      setLoading(false);
    }
  };

  const handleAudioPlay = () => {
    if (formData.audioUrl) {
      const audio = new Audio(formData.audioUrl);
      audio.play().catch(err => {
        console.error('Error playing audio:', err);
        setError('Không thể phát audio');
      });
    }
  };

  return (
    <div>
      {error && <ErrorAlert message={error} onClose={() => setError(null)} />}

      {/* Header */}
      <div className="flex justify-between items-center mb-6">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">
            {vocabulary ? 'Sửa Từ vựng' : 'Thêm Từ vựng mới'}
          </h2>
          <p className="mt-1 text-sm text-gray-500">
            Điền đầy đủ thông tin từ vựng tiếng Anh
          </p>
        </div>
        <button
          onClick={onClose}
          className="inline-flex items-center px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
        >
          <svg className="mr-2 h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M10 19l-7-7m0 0l7-7m-7 7h18" />
          </svg>
          Quay lại
        </button>
      </div>

      {/* Form */}
      <form onSubmit={handleSubmit} className="bg-white shadow rounded-lg">
        <div className="px-4 py-5 sm:p-6 space-y-6">
          {/* Basic Information */}
          <div>
            <h3 className="text-lg font-medium text-gray-900 mb-4">Thông tin cơ bản</h3>
            <div className="grid grid-cols-1 gap-6 sm:grid-cols-2">
              <div>
                <label className="block text-sm font-medium text-gray-700">
                  Từ tiếng Anh <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  required
                  value={formData.word}
                  onChange={(e) => setFormData({ ...formData, word: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                  placeholder="VD: hello, school, family"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700">
                  Phiên âm
                </label>
                <input
                  type="text"
                  value={formData.phonetic}
                  onChange={(e) => setFormData({ ...formData, phonetic: e.target.value })}
                  className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                  placeholder="VD: həˈloʊ"
                />
              </div>

              <div className="sm:col-span-2">
                <label className="block text-sm font-medium text-gray-700">
                  Nghĩa tiếng Việt <span className="text-red-500">*</span>
                </label>
                <textarea
                  required
                  value={formData.meaningVi}
                  onChange={(e) => setFormData({ ...formData, meaningVi: e.target.value })}
                  rows={3}
                  className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                  placeholder="VD: Xin chào, chào hỏi"
                />
              </div>
            </div>
          </div>

          {/* Classification */}
          <div>
            <h3 className="text-lg font-medium text-gray-900 mb-4">Phân loại</h3>
            <div className="grid grid-cols-1 gap-6 sm:grid-cols-3">
              <div>
                <label className="block text-sm font-medium text-gray-700">
                  Cấp độ <span className="text-red-500">*</span>
                </label>
                <select
                  required
                  value={formData.levelId}
                  onChange={(e) => {
                    setFormData({ ...formData, levelId: e.target.value, topicId: '' });
                  }}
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
                  Chủ đề <span className="text-red-500">*</span>
                </label>
                <select
                  required
                  value={formData.topicId}
                  onChange={(e) => setFormData({ ...formData, topicId: e.target.value })}
                  disabled={!formData.levelId}
                  className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm disabled:bg-gray-100"
                >
                  <option value="">-- Chọn chủ đề --</option>
                  {topics.map((topic) => (
                    <option key={topic.id} value={topic.id}>
                      {topic.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700">
                  Độ khó chuẩn <span className="text-red-500">*</span>
                </label>
                <select
                  required
                  value={formData.baseDifficulty}
                  onChange={(e) => setFormData({ ...formData, baseDifficulty: parseInt(e.target.value) })}
                  className="mt-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                >
                  <option value="1">1 - Dễ</option>
                  <option value="2">2 - Trung bình</option>
                  <option value="3">3 - Khó</option>
                  <option value="4">4 - Rất khó</option>
                </select>
              </div>
            </div>
          </div>

          {/* Media */}
          <div>
            <h3 className="text-lg font-medium text-gray-900 mb-4">Hình ảnh và Audio</h3>
            <div className="space-y-6">
              <ImageUploader
                imageUrl={formData.imageUrl}
                onChange={(url) => setFormData({ ...formData, imageUrl: url })}
                disabled={loading}
                label={
                  formData.levelId && levels.find(l => l.id.toString() === formData.levelId)?.code !== 'TOEIC'
                    ? 'Hình ảnh minh họa *'
                    : 'Hình ảnh minh họa'
                }
                maxSizeMB={5}
                acceptedTypes={['image/jpeg', 'image/png', 'image/gif', 'image/webp']}
              />
              {formData.levelId && (levels.find(l => l.id.toString() === formData.levelId)?.code === 'CAP1' || levels.find(l => l.id.toString() === formData.levelId)?.code === 'CAP2') && (
                <p className="text-sm text-gray-500">
                  * Hình ảnh bắt buộc cho cấp độ CAP1 và CAP2
                </p>
              )}

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Audio phát âm
                </label>
                <div className="space-y-3">
                  <div className="flex items-center gap-2">
                    <svg className="w-5 h-5 text-gray-400 flex-shrink-0" fill="currentColor" viewBox="0 0 20 20">
                      <path d="M18 3a1 1 0 00-1.196-.98l-10 2A1 1 0 006 5v9.114A4.369 4.369 0 005 14c-1.657 0-3 .895-3 2s1.343 2 3 2 3-.895 3-2V7.82l8-1.6v5.894A4.37 4.37 0 0015 12c-1.657 0-3 .895-3 2s1.343 2 3 2 3-.895 3-2V3z" />
                    </svg>
                    <input
                      type="url"
                      value={formData.audioUrl}
                      onChange={(e) => setFormData({ ...formData, audioUrl: e.target.value })}
                      placeholder="Nhập URL file audio (MP3, WAV)..."
                      disabled={loading}
                      className="flex-1 block w-full border border-gray-300 rounded-md shadow-sm py-2 px-3 focus:outline-none focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                    />
                    {formData.audioUrl && (
                      <button
                        type="button"
                        onClick={handleAudioPlay}
                        className="inline-flex items-center px-4 py-2 border border-gray-300 rounded-md bg-white text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                      >
                        <svg className="h-5 w-5" fill="currentColor" viewBox="0 0 20 20">
                          <path d="M18 3a1 1 0 00-1.196-.98l-10 2A1 1 0 006 5v9.114A4.369 4.369 0 005 14c-1.657 0-3 .895-3 2s1.343 2 3 2 3-.895 3-2V7.82l8-1.6v5.894A4.37 4.37 0 0015 12c-1.657 0-3 .895-3 2s1.343 2 3 2 3-.895 3-2V3z" />
                        </svg>
                        <span className="ml-2">Phát</span>
                      </button>
                    )}
                  </div>
                  <p className="text-sm text-gray-500">
                    Nhập URL file audio phát âm (MP3, WAV, OGG)
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Form Actions */}
        <div className="bg-gray-50 px-4 py-3 sm:px-6 sm:flex sm:flex-row-reverse rounded-b-lg">
          <button
            type="submit"
            disabled={loading}
            className="w-full inline-flex justify-center rounded-md border border-transparent shadow-sm px-4 py-2 bg-blue-600 text-base font-medium text-white hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:ml-3 sm:w-auto sm:text-sm disabled:bg-gray-400 disabled:cursor-not-allowed"
          >
            {loading ? 'Đang lưu...' : (vocabulary ? 'Cập nhật' : 'Tạo mới')}
          </button>
          <button
            type="button"
            onClick={onClose}
            disabled={loading}
            className="mt-3 w-full inline-flex justify-center rounded-md border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 sm:mt-0 sm:ml-3 sm:w-auto sm:text-sm disabled:bg-gray-100 disabled:cursor-not-allowed"
          >
            Hủy
          </button>
        </div>
      </form>
    </div>
  );
};

export default VocabularyForm;
