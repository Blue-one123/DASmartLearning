import React, { useState, useEffect } from 'react';
import vocabularyService from '../../services/vocabularyService';

const PracticeTemplateConfig = () => {
  const [templates, setTemplates] = useState([]);
  const [practiceTypes, setPracticeTypes] = useState([]);
  const [levels, setLevels] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingTemplate, setEditingTemplate] = useState(null);
  const [formData, setFormData] = useState({
    practiceTypeId: '',
    levelId: '',
    minDifficulty: 1,
    maxDifficulty: 4,
    configJson: '{}',
    isActive: true
  });
  const [jsonError, setJsonError] = useState('');

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      const [templatesRes, typesRes, levelsRes] = await Promise.all([
        vocabularyService.getPracticeTemplates(),
        vocabularyService.getPracticeTypes(),
        vocabularyService.getLevels()
      ]);
      setTemplates(templatesRes || []);
      setPracticeTypes(typesRes || []);
      setLevels(levelsRes || []);
      setError(null);
    } catch (err) {
      setError('Không thể tải dữ liệu: ' + err.message);
      setTemplates([]);
      setPracticeTypes([]);
      setLevels([]);
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (template = null) => {
    if (template) {
      setEditingTemplate(template);
      setFormData({
        practiceTypeId: template.practiceTypeId,
        levelId: template.levelId,
        minDifficulty: template.minDifficulty,
        maxDifficulty: template.maxDifficulty,
        configJson: template.configJson || '{}',
        isActive: template.isActive
      });
    } else {
      setEditingTemplate(null);
      setFormData({
        practiceTypeId: '',
        levelId: '',
        minDifficulty: 1,
        maxDifficulty: 4,
        configJson: '{}',
        isActive: true
      });
    }
    setJsonError('');
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingTemplate(null);
    setJsonError('');
  };

  const validateJson = (jsonString) => {
    try {
      JSON.parse(jsonString);
      setJsonError('');
      return true;
    } catch (err) {
      setJsonError('JSON không hợp lệ: ' + err.message);
      return false;
    }
  };

  const handleJsonChange = (value) => {
    setFormData({ ...formData, configJson: value });
    validateJson(value);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!validateJson(formData.configJson)) {
      return;
    }

    try {
      if (editingTemplate) {
        await vocabularyService.updatePracticeTemplate(editingTemplate.id, formData);
      } else {
        await vocabularyService.createPracticeTemplate(formData);
      }
      await loadData();
      handleCloseModal();
    } catch (err) {
      setError('Không thể lưu template: ' + err.message);
    }
  };

  const getPracticeTypeName = (typeId) => {
    const type = practiceTypes.find(t => t.id === typeId);
    return type ? type.name : 'N/A';
  };

  const getLevelName = (levelId) => {
    const level = levels.find(l => l.id === levelId);
    return level ? level.name : 'N/A';
  };

  const formatConfig = (configJson) => {
    try {
      const config = JSON.parse(configJson);
      return Object.entries(config).map(([key, value]) => (
        <div key={key} className="text-sm">
          <span className="font-medium">{key}:</span> {JSON.stringify(value)}
        </div>
      ));
    } catch {
      return <span className="text-gray-500">Invalid JSON</span>;
    }
  };

  if (loading) {
    return (
      <div className="flex justify-center items-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-500"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex justify-between items-center">
        <div>
          <h2 className="text-2xl font-bold text-gray-900">Cấu hình Mẫu Ôn tập</h2>
          <p className="text-gray-600 mt-1">Quản lý cấu hình cho các loại bài ôn tập</p>
        </div>
        <button
          onClick={() => handleOpenModal()}
          className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
        >
          + Thêm Template
        </button>
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg">
          {error}
        </div>
      )}

      {/* Templates Table */}
      <div className="bg-white rounded-lg shadow overflow-hidden">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Loại Bài
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Cấp độ
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Độ khó
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Cấu hình
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Trạng thái
              </th>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Thao tác
              </th>
            </tr>
          </thead>
          <tbody className="bg-white divide-y divide-gray-200">
            {templates.length === 0 ? (
              <tr>
                <td colSpan="6" className="px-6 py-8 text-center text-gray-500">
                  Chưa có template nào. Nhấn "Thêm Template" để tạo mới.
                </td>
              </tr>
            ) : (
              templates.map((template) => (
                <tr key={template.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="text-sm font-medium text-gray-900">
                      {getPracticeTypeName(template.practiceTypeId)}
                    </div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="text-sm text-gray-900">
                      {getLevelName(template.levelId)}
                    </div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="text-sm text-gray-900">
                      {template.minDifficulty} - {template.maxDifficulty}
                    </div>
                  </td>
                  <td className="px-6 py-4">
                    <div className="text-sm text-gray-900 max-w-xs overflow-hidden">
                      {formatConfig(template.configJson)}
                    </div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full ${
                      template.isActive
                        ? 'bg-green-100 text-green-800'
                        : 'bg-gray-100 text-gray-800'
                    }`}>
                      {template.isActive ? 'Hoạt động' : 'Tắt'}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                    <button
                      onClick={() => handleOpenModal(template)}
                      className="text-blue-600 hover:text-blue-900 mr-4"
                    >
                      Sửa
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {/* Modal */}
      {showModal && (
        <div className="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
          <div className="relative top-20 mx-auto p-5 border w-full max-w-2xl shadow-lg rounded-md bg-white">
            <div className="flex justify-between items-center mb-4">
              <h3 className="text-lg font-medium text-gray-900">
                {editingTemplate ? 'Sửa Template' : 'Thêm Template Mới'}
              </h3>
              <button
                onClick={handleCloseModal}
                className="text-gray-400 hover:text-gray-500"
              >
                <span className="text-2xl">&times;</span>
              </button>
            </div>

            <form onSubmit={handleSubmit} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Loại Bài Ôn tập *
                </label>
                <select
                  value={formData.practiceTypeId}
                  onChange={(e) => setFormData({ ...formData, practiceTypeId: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  required
                >
                  <option value="">-- Chọn loại bài --</option>
                  {practiceTypes && practiceTypes.filter(t => t.isActive).map((type) => (
                    <option key={type.id} value={type.id}>
                      {type.name}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Cấp độ *
                </label>
                <select
                  value={formData.levelId}
                  onChange={(e) => setFormData({ ...formData, levelId: e.target.value })}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  required
                >
                  <option value="">-- Chọn cấp độ --</option>
                  {levels && levels.filter(l => l.isActive).map((level) => (
                    <option key={level.id} value={level.id}>
                      {level.name}
                    </option>
                  ))}
                </select>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Độ khó tối thiểu *
                  </label>
                  <input
                    type="number"
                    min="1"
                    max="4"
                    value={formData.minDifficulty}
                    onChange={(e) => setFormData({ ...formData, minDifficulty: parseInt(e.target.value) })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                    required
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">
                    Độ khó tối đa *
                  </label>
                  <input
                    type="number"
                    min="1"
                    max="4"
                    value={formData.maxDifficulty}
                    onChange={(e) => setFormData({ ...formData, maxDifficulty: parseInt(e.target.value) })}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                    required
                  />
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Cấu hình JSON *
                </label>
                <textarea
                  value={formData.configJson}
                  onChange={(e) => handleJsonChange(e.target.value)}
                  rows="8"
                  className={`w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 font-mono text-sm ${
                    jsonError ? 'border-red-300 focus:ring-red-500' : 'border-gray-300 focus:ring-blue-500'
                  }`}
                  placeholder='{"choiceCount": 4, "maxTime": 30, "allowPartialCorrect": false}'
                  required
                />
                {jsonError && (
                  <p className="mt-1 text-sm text-red-600">{jsonError}</p>
                )}
                <p className="mt-1 text-xs text-gray-500">
                  Ví dụ: {`{"choiceCount": 4, "maxTime": 30, "allowPartialCorrect": false}`}
                </p>
              </div>

              <div className="flex items-center">
                <input
                  type="checkbox"
                  id="isActive"
                  checked={formData.isActive}
                  onChange={(e) => setFormData({ ...formData, isActive: e.target.checked })}
                  className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                />
                <label htmlFor="isActive" className="ml-2 block text-sm text-gray-900">
                  Kích hoạt template
                </label>
              </div>

              <div className="flex justify-end space-x-3 pt-4">
                <button
                  type="button"
                  onClick={handleCloseModal}
                  className="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50"
                >
                  Hủy
                </button>
                <button
                  type="submit"
                  disabled={!!jsonError}
                  className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:bg-gray-400 disabled:cursor-not-allowed"
                >
                  {editingTemplate ? 'Cập nhật' : 'Tạo mới'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default PracticeTemplateConfig;
