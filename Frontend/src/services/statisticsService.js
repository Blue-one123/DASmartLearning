import api from '../config/api';

/**
 * Statistics Service - Frontend API calls for Question Statistics
 * Requirements: 8.2, 8.3, 8.4
 * 
 * Provides methods to fetch question statistics, topic statistics,
 * and student-specific statistics from the backend API.
 */
class StatisticsService {
  /**
   * Get all question statistics
   * GET /api/statistics/questions
   * Requirements: 8.2
   * 
   * Returns statistics for all questions including total attempts,
   * correct/incorrect counts, and incorrect percentage.
   * 
   * @returns {Promise<Object>} Response containing list of question statistics
   */
  async getAllQuestionStatistics() {
    try {
      const response = await api.get('/statistics/questions');
      return response.data?.data || response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải thống kê câu hỏi');
      throw error;
    }
  }

  /**
   * Get statistics for a specific question
   * GET /api/statistics/questions/{id}
   * Requirements: 8.2
   * 
   * @param {number} questionId - The question ID
   * @returns {Promise<Object>} Response containing question statistics
   */
  async getQuestionStatistics(questionId) {
    try {
      const response = await api.get(`/statistics/questions/${questionId}`);
      return response.data?.data || response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải thống kê câu hỏi');
      throw error;
    }
  }

  /**
   * Get most missed questions (highest incorrect percentage)
   * GET /api/statistics/questions/most-missed
   * Requirements: 8.2
   * 
   * @param {number} [limit=10] - Maximum number of questions to return (max 100)
   * @returns {Promise<Object>} Response containing list of most missed questions
   */
  async getMostMissedQuestions(limit = 10) {
    try {
      const response = await api.get('/statistics/questions/most-missed', {
        params: { limit: Math.min(limit, 100) }
      });
      return response.data?.data || response.data || [];
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách câu hỏi sai nhiều nhất');
      throw error;
    }
  }

  /**
   * Get aggregated statistics for a topic
   * GET /api/statistics/topics/{topicId}
   * Requirements: 8.3
   * 
   * Returns aggregated statistics for all questions in a topic including
   * total questions, total attempts, average incorrect percentage,
   * and individual question statistics.
   * 
   * @param {number} topicId - The topic ID
   * @returns {Promise<Object>} Response containing topic statistics
   */
  async getTopicStatistics(topicId) {
    try {
      const response = await api.get(`/statistics/topics/${topicId}`);
      return response.data?.data || response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải thống kê chủ đề');
      throw error;
    }
  }

  /**
   * Get statistics for a specific student
   * GET /api/statistics/students/{studentId}
   * Requirements: 8.4
   * 
   * Returns statistics for a specific student including total questions answered,
   * correct/incorrect counts, correct percentage, and list of incorrectly
   * answered questions with details.
   * 
   * @param {number} studentId - The student ID
   * @returns {Promise<Object>} Response containing student statistics
   */
  async getStudentStatistics(studentId) {
    try {
      const response = await api.get(`/api/statistics/students/${studentId}`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải thống kê học sinh');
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
    console.error('StatisticsService Error:', error);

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
        return 'Bạn không có quyền xem thống kê này.';
      case 404:
        return 'Không tìm thấy dữ liệu thống kê yêu cầu.';
      case 500:
        return 'Lỗi hệ thống. Vui lòng thử lại sau.';
      default:
        return defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
    }
  }
}

export default new StatisticsService();
