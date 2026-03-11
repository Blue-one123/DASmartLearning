import api from '../config/api';

class ReviewService {
  async getWordsForReview(count = 20) {
    try {
      const response = await api.get(`/student/vocabulary/review/words?count=${count}`);
      return response.data.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách từ cần ôn tập');
      throw error;
    }
  }

  async createReviewSession(sessionData) {
    try {
      const response = await api.post('/student/vocabulary/review/session', sessionData);
      return response.data.data;
    } catch (error) {
      this.handleError(error, 'Không thể tạo phiên ôn tập');
      throw error;
    }
  }

  async submitAnswer(answerData) {
    try {
      const { sessionId, vocabularyId, practiceType, answer, questionId } = answerData;
      const queryParams = new URLSearchParams();
      queryParams.append('sessionId', sessionId);
      queryParams.append('vocabularyId', vocabularyId);
      queryParams.append('practiceType', practiceType);
      const response = await api.post(
        `/student/vocabulary/review/answer?${queryParams.toString()}`,
        { 
          questionId: questionId,
          answer: answer 
        }
      );
      return response.data.data;
    } catch (error) {
      this.handleError(error, 'Không thể gửi câu trả lời');
      throw error;
    }
  }

  async completeSession(sessionId) {
    try {
      const response = await api.post(`/student/vocabulary/review/complete?sessionId=${sessionId}`);
      return response.data.data;
    } catch (error) {
      this.handleError(error, 'Không thể hoàn thành phiên ôn tập');
      throw error;
    }
  }

  async selfAssess(assessmentData) {
    try {
      const response = await api.post('/student/vocabulary/review/self-assess', assessmentData);
      return response.data.data;
    } catch (error) {
      this.handleError(error, 'Không thể lưu đánh giá');
      throw error;
    }
  }

  async reviewMore(previousSessionId, count = 30) {
    console.log('reviewService.reviewMore called with:', { previousSessionId, count });
    
    try {
      const response = await api.post(
        '/student/vocabulary/review/more',
        null,
        { params: { previousSessionId, count } }
      );
      
      console.log('reviewMore API response:', response);
      console.log('reviewMore data:', response.data);
      
      return response.data.data;
    } catch (error) {
      console.error('reviewService.reviewMore error:', error);
      console.error('Error response:', error.response);
      this.handleError(error, 'Không thể tạo phiên ôn thêm');
      throw error;
    }
  }

  handleError(error, defaultMessage) {
    console.error('ReviewService Error:', error);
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

  getUserFriendlyMessage(status, data, defaultMessage) {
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

const reviewServiceInstance = new ReviewService();
export default reviewServiceInstance;
