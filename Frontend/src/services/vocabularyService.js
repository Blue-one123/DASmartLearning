import api from '../config/api';

/**
 * Vocabulary Service - Frontend API calls for Vocabulary Learning Module (Admin)
 * Requirements: 1.2, 2.1, 3.1
 */
class VocabularyService {
  // ==================== LEVEL MANAGEMENT ====================

  /**
   * Get all vocabulary levels
   * GET /api/admin/vocabulary/levels
   * Requirements: 1.2, 1.4
   * @returns {Promise<Object>} List of vocabulary levels
   */
  async getLevels() {
    try {
      const response = await api.get('/admin/vocabulary/levels');
      return response.data.data; // Extract data array from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách cấp độ');
      throw error;
    }
  }

  // Alias for backward compatibility
  async getAllLevels() {
    return this.getLevels();
  }

  /**
   * Create a new vocabulary level
   * POST /api/admin/vocabulary/levels
   * Requirements: 1.2
   * @param {Object} levelData - Level data (code, name, description, orderIndex)
   * @returns {Promise<Object>} Created level response
   */
  async createLevel(levelData) {
    try {
      const response = await api.post('/admin/vocabulary/levels', levelData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tạo cấp độ');
      throw error;
    }
  }

  /**
   * Update a vocabulary level
   * PUT /api/admin/vocabulary/levels/{id}
   * Requirements: 1.2
   * @param {number} levelId - Level ID
   * @param {Object} levelData - Updated level data
   * @returns {Promise<Object>} Updated level response
   */
  async updateLevel(levelId, levelData) {
    try {
      const response = await api.put(`/admin/vocabulary/levels/${levelId}`, levelData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật cấp độ');
      throw error;
    }
  }

  /**
   * Toggle level active status
   * PATCH /api/admin/vocabulary/levels/{id}/toggle
   * Requirements: 1.3
   * @param {number} levelId - Level ID
   * @returns {Promise<Object>} Updated level response
   */
  async toggleLevelStatus(levelId) {
    try {
      const response = await api.patch(`/admin/vocabulary/levels/${levelId}/toggle`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể thay đổi trạng thái cấp độ');
      throw error;
    }
  }

  // ==================== TOPIC MANAGEMENT ====================

  /**
   * Get all vocabulary topics
   * GET /api/admin/vocabulary/topics
   * Requirements: 2.1
   * @param {number} [levelId] - Optional level ID filter
   * @returns {Promise<Object>} List of vocabulary topics
   */
  async getTopics(levelId = null) {
    try {
      const params = levelId ? `?levelId=${levelId}` : '';
      const response = await api.get(`/admin/vocabulary/topics${params}`);
      return response.data.data; // Extract data array from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách chủ đề');
      throw error;
    }
  }

  // Alias for backward compatibility
  async getAllTopics(levelId = null) {
    return this.getTopics(levelId);
  }

  /**
   * Create a new vocabulary topic
   * POST /api/admin/vocabulary/topics
   * Requirements: 2.1
   * @param {Object} topicData - Topic data (levelId, name, description, imageUrl, orderIndex)
   * @returns {Promise<Object>} Created topic response
   */
  async createTopic(topicData) {
    try {
      const response = await api.post('/admin/vocabulary/topics', topicData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tạo chủ đề');
      throw error;
    }
  }

  /**
   * Update a vocabulary topic
   * PUT /api/admin/vocabulary/topics/{id}
   * Requirements: 2.1
   * @param {number} topicId - Topic ID
   * @param {Object} topicData - Updated topic data
   * @returns {Promise<Object>} Updated topic response
   */
  async updateTopic(topicId, topicData) {
    try {
      const response = await api.put(`/admin/vocabulary/topics/${topicId}`, topicData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật chủ đề');
      throw error;
    }
  }

  /**
   * Toggle topic active status
   * PATCH /api/admin/vocabulary/topics/{id}/toggle
   * Requirements: 2.2
   * @param {number} topicId - Topic ID
   * @returns {Promise<Object>} Updated topic response
   */
  async toggleTopicStatus(topicId) {
    try {
      const response = await api.patch(`/admin/vocabulary/topics/${topicId}/toggle`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể thay đổi trạng thái chủ đề');
      throw error;
    }
  }

  // ==================== VOCABULARY MANAGEMENT ====================

  /**
   * Get vocabularies with pagination and filters
   * GET /api/admin/vocabulary
   * Requirements: 3.1, 3.5
   * @param {Object} params - Filter and pagination parameters
   * @param {number} [params.levelId] - Filter by level ID
   * @param {number} [params.topicId] - Filter by topic ID
   * @param {string} [params.status] - Filter by status (DRAFT, REVIEW, ACTIVE, ARCHIVED)
   * @param {number} [params.difficulty] - Filter by difficulty (1-4)
   * @param {string} [params.search] - Search in word or meaning
   * @param {number} [params.page=0] - Page number (0-indexed)
   * @param {number} [params.size=20] - Page size
   * @param {string} [params.sortBy='createdAt'] - Sort field
   * @param {string} [params.sortDir='desc'] - Sort direction (asc/desc)
   * @returns {Promise<Object>} Paginated vocabularies response
   */
  async getVocabularies(params = {}) {
    try {
      const queryParams = new URLSearchParams();
      
      // Add filter parameters if provided
      if (params.levelId) queryParams.append('levelId', params.levelId);
      if (params.topicId) queryParams.append('topicId', params.topicId);
      if (params.status) queryParams.append('status', params.status);
      if (params.difficulty) queryParams.append('difficulty', params.difficulty);
      if (params.search) queryParams.append('search', params.search);
      
      // Add pagination parameters
      queryParams.append('page', params.page ?? 0);
      queryParams.append('size', params.size ?? 20);
      queryParams.append('sortBy', params.sortBy ?? 'createdAt');
      queryParams.append('sortDir', params.sortDir ?? 'desc');
      
      const response = await api.get(`/admin/vocabulary?${queryParams.toString()}`);
      return response.data.data; // Extract data from ApiResponse (paginated response)
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách từ vựng');
      throw error;
    }
  }

  /**
   * Get vocabulary by ID
   * GET /api/admin/vocabulary/{id}
   * Requirements: 3.1
   * @param {number} vocabularyId - Vocabulary ID
   * @returns {Promise<Object>} Vocabulary details response
   */
  async getVocabularyById(vocabularyId) {
    try {
      const response = await api.get(`/admin/vocabulary/${vocabularyId}`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải thông tin từ vựng');
      throw error;
    }
  }

  /**
   * Create a new vocabulary
   * POST /api/admin/vocabulary
   * Requirements: 3.1, 3.2
   * @param {Object} vocabularyData - Vocabulary data (word, phonetic, meaningVi, imageUrl, audioUrl, levelId, topicId, baseDifficulty)
   * @returns {Promise<Object>} Created vocabulary response
   */
  async createVocabulary(vocabularyData) {
    try {
      const response = await api.post('/admin/vocabulary', vocabularyData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tạo từ vựng');
      throw error;
    }
  }

  /**
   * Update a vocabulary
   * PUT /api/admin/vocabulary/{id}
   * Requirements: 3.1
   * @param {number} vocabularyId - Vocabulary ID
   * @param {Object} vocabularyData - Updated vocabulary data
   * @returns {Promise<Object>} Updated vocabulary response
   */
  async updateVocabulary(vocabularyId, vocabularyData) {
    try {
      const response = await api.put(`/admin/vocabulary/${vocabularyId}`, vocabularyData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật từ vựng');
      throw error;
    }
  }

  /**
   * Update vocabulary status
   * PATCH /api/admin/vocabulary/{id}/status
   * Requirements: 4.1
   * @param {number} vocabularyId - Vocabulary ID
   * @param {string} status - New status (DRAFT, REVIEW, ACTIVE, ARCHIVED)
   * @returns {Promise<Object>} Updated vocabulary response
   */
  async updateVocabularyStatus(vocabularyId, status) {
    try {
      const response = await api.patch(`/admin/vocabulary/${vocabularyId}/status`, { status });
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật trạng thái từ vựng');
      throw error;
    }
  }

  /**
   * Delete a vocabulary
   * DELETE /api/admin/vocabulary/{id}
   * Requirements: 3.1
   * @param {number} vocabularyId - Vocabulary ID
   * @returns {Promise<Object>} Delete response
   */
  async deleteVocabulary(vocabularyId) {
    try {
      const response = await api.delete(`/admin/vocabulary/${vocabularyId}`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể xóa từ vựng');
      throw error;
    }
  }

  // ==================== PRACTICE TYPE MANAGEMENT ====================

  /**
   * Get all practice types
   * GET /api/admin/vocabulary/practice-types
   * Requirements: 15.1
   * @returns {Promise<Object>} List of practice types
   */
  async getPracticeTypes() {
    try {
      const response = await api.get('/admin/vocabulary/practice-types');
      return response.data.data; // Extract data array from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách loại bài ôn tập');
      throw error;
    }
  }

  // Alias for backward compatibility
  async getAllPracticeTypes() {
    return this.getPracticeTypes();
  }

  /**
   * Create a new practice type
   * POST /api/admin/vocabulary/practice-types
   * Requirements: 15.2
   * @param {Object} practiceTypeData - Practice type data (code, name, description)
   * @returns {Promise<Object>} Created practice type response
   */
  async createPracticeType(practiceTypeData) {
    try {
      const response = await api.post('/admin/vocabulary/practice-types', practiceTypeData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tạo loại bài ôn tập');
      throw error;
    }
  }

  /**
   * Update a practice type
   * PUT /api/admin/vocabulary/practice-types/{id}
   * Requirements: 15.2
   * @param {number} practiceTypeId - Practice type ID
   * @param {Object} practiceTypeData - Updated practice type data
   * @returns {Promise<Object>} Updated practice type response
   */
  async updatePracticeType(practiceTypeId, practiceTypeData) {
    try {
      const response = await api.put(`/admin/vocabulary/practice-types/${practiceTypeId}`, practiceTypeData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật loại bài ôn tập');
      throw error;
    }
  }

  /**
   * Toggle practice type active status
   * PATCH /api/admin/vocabulary/practice-types/{id}/toggle
   * Requirements: 15.3
   * @param {number} practiceTypeId - Practice type ID
   * @returns {Promise<Object>} Updated practice type response
   */
  async togglePracticeTypeStatus(practiceTypeId) {
    try {
      const response = await api.patch(`/admin/vocabulary/practice-types/${practiceTypeId}/toggle`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể thay đổi trạng thái loại bài ôn tập');
      throw error;
    }
  }

  // ==================== PRACTICE TEMPLATE MANAGEMENT ====================

  /**
   * Get all practice templates
   * GET /api/admin/vocabulary/practice-templates
   * Requirements: 16.1
   * @param {number} [practiceTypeId] - Optional practice type ID filter
   * @param {number} [levelId] - Optional level ID filter
   * @returns {Promise<Object>} List of practice templates
   */
  async getPracticeTemplates(practiceTypeId = null, levelId = null) {
    try {
      const params = new URLSearchParams();
      if (practiceTypeId) params.append('practiceTypeId', practiceTypeId);
      if (levelId) params.append('levelId', levelId);
      
      const queryString = params.toString();
      const url = queryString ? `/admin/vocabulary/practice-templates?${queryString}` : '/admin/vocabulary/practice-templates';
      
      const response = await api.get(url);
      return response.data.data; // Extract data array from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách mẫu ôn tập');
      throw error;
    }
  }

  // Alias for backward compatibility
  async getAllPracticeTemplates(practiceTypeId = null, levelId = null) {
    return this.getPracticeTemplates(practiceTypeId, levelId);
  }

  /**
   * Create a new practice template
   * POST /api/admin/vocabulary/practice-templates
   * Requirements: 16.1
   * @param {Object} templateData - Template data (practiceTypeId, levelId, minDifficulty, maxDifficulty, configJson)
   * @returns {Promise<Object>} Created template response
   */
  async createPracticeTemplate(templateData) {
    try {
      const response = await api.post('/admin/vocabulary/practice-templates', templateData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tạo mẫu ôn tập');
      throw error;
    }
  }

  /**
   * Update a practice template
   * PUT /api/admin/vocabulary/practice-templates/{id}
   * Requirements: 16.2
   * @param {number} templateId - Template ID
   * @param {Object} templateData - Updated template data
   * @returns {Promise<Object>} Updated template response
   */
  async updatePracticeTemplate(templateId, templateData) {
    try {
      const response = await api.put(`/admin/vocabulary/practice-templates/${templateId}`, templateData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật mẫu ôn tập');
      throw error;
    }
  }

  // ==================== STATISTICS ====================

  /**
   * Get vocabulary statistics
   * GET /api/admin/vocabulary/statistics
   * Requirements: 18.1
   * @param {Object} params - Filter parameters
   * @param {string} [params.startDate] - Start date filter
   * @param {string} [params.endDate] - End date filter
   * @param {number} [params.levelId] - Level ID filter
   * @param {number} [params.topicId] - Topic ID filter
   * @returns {Promise<Object>} Vocabulary statistics response
   */
  async getVocabularyStatistics(params = {}) {
    try {
      const queryParams = new URLSearchParams();
      
      if (params.startDate) queryParams.append('startDate', params.startDate);
      if (params.endDate) queryParams.append('endDate', params.endDate);
      if (params.levelId) queryParams.append('levelId', params.levelId);
      if (params.topicId) queryParams.append('topicId', params.topicId);
      
      const queryString = queryParams.toString();
      const url = queryString ? `/admin/vocabulary/statistics?${queryString}` : '/admin/vocabulary/statistics';
      
      const response = await api.get(url);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải thống kê từ vựng');
      throw error;
    }
  }

  /**
   * Get most difficult words
   * GET /api/admin/vocabulary/statistics/difficult-words
   * Requirements: 18.2
   * @param {Object} params - Filter parameters
   * @param {number} [params.limit=20] - Number of words to return
   * @param {number} [params.levelId] - Level ID filter
   * @param {number} [params.topicId] - Topic ID filter
   * @param {string} [params.startDate] - Start date filter
   * @param {string} [params.endDate] - End date filter
   * @returns {Promise<Object>} List of difficult words
   */
  async getDifficultWords(params = {}) {
    try {
      const queryParams = new URLSearchParams();
      
      queryParams.append('limit', params.limit ?? 20);
      if (params.levelId) queryParams.append('levelId', params.levelId);
      if (params.topicId) queryParams.append('topicId', params.topicId);
      if (params.startDate) queryParams.append('startDate', params.startDate);
      if (params.endDate) queryParams.append('endDate', params.endDate);
      
      const response = await api.get(`/admin/vocabulary/statistics/difficult-words?${queryParams.toString()}`);
      return response.data.data; // Extract data array from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách từ khó');
      throw error;
    }
  }

  /**
   * Get topic statistics
   * GET /api/admin/vocabulary/statistics/topics
   * Requirements: 18.3
   * @param {Object} params - Filter parameters
   * @param {number} [params.levelId] - Level ID filter
   * @param {number} [params.topicId] - Topic ID filter
   * @param {string} [params.startDate] - Start date filter
   * @param {string} [params.endDate] - End date filter
   * @returns {Promise<Object>} Topic statistics response
   */
  async getTopicStatistics(params = {}) {
    try {
      const queryParams = new URLSearchParams();
      
      if (params.levelId) queryParams.append('levelId', params.levelId);
      if (params.topicId) queryParams.append('topicId', params.topicId);
      if (params.startDate) queryParams.append('startDate', params.startDate);
      if (params.endDate) queryParams.append('endDate', params.endDate);
      
      const queryString = queryParams.toString();
      const url = queryString ? `/admin/vocabulary/statistics/topics?${queryString}` : '/admin/vocabulary/statistics/topics';
      
      const response = await api.get(url);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải thống kê chủ đề');
      throw error;
    }
  }

  // ==================== HELPER METHODS ====================

  /**
   * Handle API errors with user-friendly messages
   * @param {Error} error - Error object
   * @param {string} defaultMessage - Default error message
   */
  handleError(error, defaultMessage) {
    console.error('VocabularyService Error:', error);

    if (error.response) {
      // Extract detailed error information
      const status = error.response.status;
      const data = error.response.data;
      
      // Create a detailed error message
      let userMessage = defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
      
      if (data) {
        if (data.message) {
          userMessage = data.message;
        } else if (data.errors) {
          // Handle validation errors (field-level errors)
          const errorMessages = Object.entries(data.errors)
            .map(([field, message]) => `${field}: ${message}`)
            .join('; ');
          userMessage = `Lỗi xác thực: ${errorMessages}`;
        }
      } else {
        // Use status code to determine message
        userMessage = this.getUserFriendlyMessage(status, null, defaultMessage);
      }
      
      error.userMessage = userMessage;
      error.message = userMessage; // Also set message for easier access
    } else {
      error.userMessage = defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
      error.message = error.userMessage;
    }
  }

  /**
   * Get user-friendly error message based on status code
   * @param {number} status - HTTP status code
   * @param {Object} data - Response data
   * @param {string} defaultMessage - Default message
   * @returns {string} User-friendly error message
   */
  getUserFriendlyMessage(status, data, defaultMessage) {
    // Use backend message if available
    if (data && data.message) {
      return data.message;
    }

    switch (status) {
      case 400:
        return 'Dữ liệu không hợp lệ. Vui lòng kiểm tra lại thông tin.';
      case 401:
        return 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.';
      case 403:
        return 'Bạn không có quyền thực hiện thao tác này.';
      case 404:
        return 'Không tìm thấy dữ liệu yêu cầu.';
      case 409:
        return 'Từ vựng đã tồn tại. Vui lòng thử lại với thông tin khác.';
      case 500:
        return 'Lỗi hệ thống. Vui lòng thử lại sau.';
      default:
        return defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
    }
  }
}

export default new VocabularyService();
