import api from '../config/api';

/**
 * Learning Service - Frontend API calls for Student Vocabulary Learning
 * Requirements: 5.1, 6.1
 */
class LearningService {
  // ==================== LEVEL AND TOPIC ACCESS ====================

  /**
   * Get active vocabulary levels for students
   * GET /api/student/vocabulary/levels
   * Requirements: 1.5, 19.1
   * @returns {Promise<Object>} List of active vocabulary levels
   */
  async getActiveLevels() {
    try {
      const response = await api.get('/student/vocabulary/levels');
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách cấp độ');
      throw error;
    }
  }

  /**
   * Get active topics by level for students
   * GET /api/student/vocabulary/topics?levelId={id}
   * Requirements: 2.6, 19.2
   * @param {number} levelId - Level ID
   * @returns {Promise<Object>} List of active topics for the level
   */
  async getActiveTopicsByLevel(levelId) {
    try {
      const response = await api.get(`/student/vocabulary/topics?levelId=${levelId}`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách chủ đề');
      throw error;
    }
  }

  // ==================== DAILY LEARNING ====================

  /**
   * Get daily learning words (25 new words)
   * GET /api/student/vocabulary/daily-learning
   * Requirements: 5.1
   * @param {Object} params - Learning parameters
   * @param {number} params.levelId - Level ID
   * @param {number} params.topicId - Topic ID
   * @param {number} [params.count=25] - Number of words to learn (default 25)
   * @returns {Promise<Object>} List of vocabulary words for daily learning
   */
  async getDailyLearningWords(params) {
    try {
      const queryParams = new URLSearchParams();
      queryParams.append('levelId', params.levelId);
      queryParams.append('topicId', params.topicId);
      queryParams.append('count', params.count ?? 25);
      
      const response = await api.get(`/student/vocabulary/daily-learning?${queryParams.toString()}`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải từ vựng học hôm nay');
      throw error;
    }
  }

  /**
   * Record learning progress for a vocabulary word
   * POST /api/student/vocabulary/learn
   * Requirements: 5.6, 5.7, 6.1, 6.2
   * @param {Object} learningData - Learning data
   * @param {number} learningData.vocabularyId - Vocabulary ID
   * @param {number} learningData.userDifficulty - User difficulty rating (1-4)
   * @returns {Promise<Object>} Updated user vocabulary response
   */
  async recordLearning(learningData) {
    try {
      const response = await api.post('/student/vocabulary/learn', learningData);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể lưu tiến độ học');
      throw error;
    }
  }

  // ==================== LEARNING PROGRESS ====================

  /**
   * Get learning progress for a level or topic
   * GET /api/student/vocabulary/progress
   * Requirements: 6.1, 6.2
   * @param {Object} params - Progress filter parameters
   * @param {number} [params.levelId] - Optional level ID filter
   * @param {number} [params.topicId] - Optional topic ID filter
   * @returns {Promise<Object>} Learning progress data
   */
  async getLearningProgress(params = {}) {
    try {
      const queryParams = new URLSearchParams();
      
      if (params.levelId) queryParams.append('levelId', params.levelId);
      if (params.topicId) queryParams.append('topicId', params.topicId);
      
      const queryString = queryParams.toString();
      const url = queryString ? `/student/vocabulary/progress?${queryString}` : '/student/vocabulary/progress';
      
      const response = await api.get(url);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải tiến độ học');
      throw error;
    }
  }

  /**
   * Get overall learning statistics for the student
   * GET /api/student/vocabulary/stats
   * Requirements: 6.1, 6.5
   * @returns {Promise<Object>} Overall learning statistics
   */
  async getLearningStats() {
    try {
      const response = await api.get('/student/vocabulary/stats');
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải thống kê học tập');
      throw error;
    }
  }

  /**
   * Get user vocabulary details for a specific word
   * GET /api/student/vocabulary/user-vocabulary/{vocabularyId}
   * Requirements: 6.2
   * @param {number} vocabularyId - Vocabulary ID
   * @returns {Promise<Object>} User vocabulary details
   */
  async getUserVocabulary(vocabularyId) {
    try {
      const response = await api.get(`/student/vocabulary/user-vocabulary/${vocabularyId}`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải thông tin từ vựng');
      throw error;
    }
  }

  /**
   * Get all user vocabularies by level
   * GET /api/student/vocabulary/user-vocabularies?levelId={id}
   * Requirements: 6.2
   * @param {number} levelId - Level ID
   * @returns {Promise<Object>} List of user vocabularies for the level
   */
  async getUserVocabulariesByLevel(levelId) {
    try {
      const response = await api.get(`/student/vocabulary/user-vocabularies?levelId=${levelId}`);
      return response.data.data; // Extract data from ApiResponse
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách từ vựng đã học');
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
    console.error('LearningService Error:', error);

    if (error.response) {
      error.userMessage = this.getUserFriendlyMessage(
        error.response.status,
        error.response.data,
        defaultMessage
      );
    } else {
      error.userMessage = defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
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
        return 'Bạn không có quyền truy cập nội dung này.';
      case 404:
        return 'Không tìm thấy dữ liệu yêu cầu.';
      case 500:
        return 'Lỗi hệ thống. Vui lòng thử lại sau.';
      default:
        return defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
    }
  }
}

export default new LearningService();
