import api from '../config/api';

/**
 * Question Service - Frontend API calls for Question Bank Management
 * Requirements: 1.1, 2.1, 4.1, 4.3, 4.5, 5.1
 */
class QuestionService {
  /**
   * Create a new question (MCQ or Short Answer)
   * POST /api/questions
   * Requirements: 1.1, 2.1
   * @param {Object} questionData - Question data including type, content, options, etc.
   * @returns {Promise<Object>} Created question response
   */
  async createQuestion(questionData) {
    try {
      const response = await api.post('/questions', questionData);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tạo câu hỏi');
      throw error;
    }
  }

  /**
   * Update an existing question
   * PUT /api/questions/{id}
   * Requirements: 4.1
   * @param {number} questionId - Question ID to update
   * @param {Object} questionData - Updated question data
   * @returns {Promise<Object>} Updated question response
   */
  async updateQuestion(questionId, questionData) {
    try {
      const response = await api.put(`/questions/${questionId}`, questionData);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật câu hỏi');
      throw error;
    }
  }

  /**
   * Delete a question
   * DELETE /api/questions/{id}
   * Requirements: 4.3
   * @param {number} questionId - Question ID to delete
   * @returns {Promise<Object>} Delete response
   */
  async deleteQuestion(questionId) {
    try {
      const response = await api.delete(`/questions/${questionId}`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể xóa câu hỏi');
      throw error;
    }
  }

  /**
   * Get questions with pagination and filters
   * GET /api/questions
   * Requirements: 5.1
   * @param {Object} params - Filter and pagination parameters
   * @param {string} [params.search] - Search text in question content
   * @param {number} [params.subjectId] - Filter by subject ID
   * @param {number} [params.topicId] - Filter by topic ID
   * @param {string} [params.difficulty] - Filter by difficulty (EASY, MEDIUM, HARD)
   * @param {string} [params.cognitiveLevel] - Filter by cognitive level (REMEMBER, UNDERSTAND, APPLY, ANALYZE)
   * @param {string} [params.type] - Filter by question type (MULTIPLE_CHOICE, SHORT_ANSWER)
   * @param {number} [params.page=0] - Page number (0-indexed)
   * @param {number} [params.size=20] - Page size (max 100)
   * @param {string} [params.sortBy='createdAt'] - Sort field
   * @param {string} [params.sortDir='desc'] - Sort direction (asc/desc)
   * @returns {Promise<Object>} Paginated questions response
   */
  async getQuestions(params = {}) {
    try {
      const queryParams = new URLSearchParams();
      
      // Add filter parameters if provided
      if (params.search) queryParams.append('search', params.search);
      if (params.subjectId) queryParams.append('subjectId', params.subjectId);
      if (params.topicId) queryParams.append('topicId', params.topicId);
      if (params.difficulty) queryParams.append('difficulty', params.difficulty);
      if (params.cognitiveLevel) queryParams.append('cognitiveLevel', params.cognitiveLevel);
      if (params.type) queryParams.append('type', params.type);
      if (params.creatorId) queryParams.append('creatorId', params.creatorId);
      
      // Add pagination parameters
      queryParams.append('page', params.page ?? 0);
      queryParams.append('size', Math.min(params.size ?? 20, 100)); // Max 100
      queryParams.append('sortBy', params.sortBy ?? 'createdAt');
      queryParams.append('sortDir', params.sortDir ?? 'desc');
      
      const response = await api.get(`/questions?${queryParams.toString()}`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách câu hỏi');
      throw error;
    }
  }

  /**
   * Get ALL questions (for admin) - no pagination, returns all questions from all teachers
   * GET /api/admin/questions/all
   * @returns {Promise<Object>} All questions response
   */
  async getAllQuestions() {
    try {
      const response = await api.get('/admin/questions/all');
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách câu hỏi');
      throw error;
    }
  }

  /**
   * Get question by ID with full details
   * GET /api/questions/{id}
   * Requirements: 5.1
   * @param {number} questionId - Question ID
   * @returns {Promise<Object>} Question details response
   */
  async getQuestionById(questionId) {
    try {
      const response = await api.get(`/questions/${questionId}`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải thông tin câu hỏi');
      throw error;
    }
  }

  /**
   * Duplicate a question
   * POST /api/questions/{id}/duplicate
   * Requirements: 4.5
   * @param {number} questionId - Question ID to duplicate
   * @returns {Promise<Object>} Duplicated question response
   */
  async duplicateQuestion(questionId) {
    try {
      const response = await api.post(`/questions/${questionId}/duplicate`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể nhân bản câu hỏi');
      throw error;
    }
  }

  // ==================== DETAILED ANSWER METHODS ====================

  /**
   * Create or update detailed answer for a question
   * POST /api/questions/{id}/detailed-answer
   * @param {number} questionId - Question ID
   * @param {Object} detailedAnswerData - Detailed answer data
   * @returns {Promise<Object>} Detailed answer response
   */
  async createDetailedAnswer(questionId, detailedAnswerData) {
    try {
      const response = await api.post(`/questions/${questionId}/detailed-answer`, detailedAnswerData);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tạo đáp án chi tiết');
      throw error;
    }
  }

  /**
   * Update detailed answer for a question
   * PUT /api/questions/{id}/detailed-answer
   * @param {number} questionId - Question ID
   * @param {Object} detailedAnswerData - Updated detailed answer data
   * @returns {Promise<Object>} Updated detailed answer response
   */
  async updateDetailedAnswer(questionId, detailedAnswerData) {
    try {
      const response = await api.put(`/questions/${questionId}/detailed-answer`, detailedAnswerData);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật đáp án chi tiết');
      throw error;
    }
  }

  /**
   * Get detailed answer for a question
   * GET /api/questions/{id}/detailed-answer
   * @param {number} questionId - Question ID
   * @returns {Promise<Object>} Detailed answer response
   */
  async getDetailedAnswer(questionId) {
    try {
      const response = await api.get(`/questions/${questionId}/detailed-answer`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải đáp án chi tiết');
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
    console.error('QuestionService Error:', error);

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
        return 'Bạn không có quyền thực hiện thao tác này.';
      case 404:
        return 'Không tìm thấy câu hỏi yêu cầu.';
      case 409:
        return 'Câu hỏi đã được sử dụng trong bài kiểm tra. Không thể sửa đổi.';
      case 500:
        return 'Lỗi hệ thống. Vui lòng thử lại sau.';
      default:
        return defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
    }
  }
}

export default new QuestionService();
