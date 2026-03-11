import api from '../config/api';

class TeacherService {
  // Classrooms
  async getMyClassrooms() {
    try {
      const response = await api.get('/teacher/classrooms');
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách lớp học');
      throw error;
    }
  }

  async createClassroom(classroomData) {
    try {
      const response = await api.post('/teacher/classrooms', classroomData);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tạo lớp học');
      throw error;
    }
  }

  async getClassroomDetail(classroomId) {
    try {
      const response = await api.get(`/teacher/classrooms/${classroomId}`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải thông tin lớp học');
      throw error;
    }
  }

  async updateClassroom(classroomId, classroomData) {
    try {
      const response = await api.put(`/teacher/classrooms/${classroomId}`, classroomData);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể cập nhật lớp học');
      throw error;
    }
  }

  async toggleClassroomStatus(classroomId, isActive) {
    try {
      const response = await api.patch(`/teacher/classrooms/${classroomId}/status`, { isActive });
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể thay đổi trạng thái lớp học');
      throw error;
    }
  }

  // Student Management
  async getClassroomStudents(classroomId, search = '') {
    try {
      const params = search ? `?search=${encodeURIComponent(search)}` : '';
      const response = await api.get(`/teacher/classrooms/${classroomId}/students${params}`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách học sinh');
      throw error;
    }
  }

  async removeStudent(classroomId, studentId) {
    try {
      const response = await api.delete(`/teacher/classrooms/${classroomId}/students/${studentId}`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể xóa học sinh khỏi lớp');
      throw error;
    }
  }

  async getStudentProfile(studentId) {
    try {
      const response = await api.get(`/teacher/students/${studentId}/profile`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải hồ sơ học sinh');
      throw error;
    }
  }

  // Statistics and Leaderboard
  async getClassroomStats(classroomId) {
    try {
      const response = await api.get(`/teacher/classrooms/${classroomId}/stats`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải thống kê lớp học');
      throw error;
    }
  }

  async getLeaderboard(classroomId, period = 'all') {
    try {
      const response = await api.get(`/teacher/classrooms/${classroomId}/leaderboard?period=${period}`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải bảng xếp hạng');
      throw error;
    }
  }

  // Error handler helper
  handleError(error, defaultMessage) {
    // Log error for debugging
    console.error('TeacherService Error:', error);

    // Don't throw toast here - let the calling component handle it
    // This allows for more context-specific error messages
    if (error.response) {
      // Attach user-friendly message to error object
      error.userMessage = this.getUserFriendlyMessage(error.response.status, error.response.data, defaultMessage);
    } else {
      error.userMessage = defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
    }
  }

  getUserFriendlyMessage(status, data, defaultMessage) {
    // Use backend message if available
    if (data && data.message) {
      return data.message;
    }

    // Provide user-friendly messages based on status code
    switch (status) {
      case 400:
        return 'Dữ liệu không hợp lệ. Vui lòng kiểm tra lại thông tin.';
      case 401:
        return 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.';
      case 403:
        return 'Bạn không có quyền thực hiện thao tác này.';
      case 404:
        return 'Không tìm thấy thông tin yêu cầu.';
      case 409:
        return 'Dữ liệu đã tồn tại. Vui lòng thử lại với thông tin khác.';
      case 500:
        return 'Lỗi hệ thống. Vui lòng thử lại sau.';
      default:
        return defaultMessage || 'Đã xảy ra lỗi. Vui lòng thử lại sau.';
    }
  }

  // Questions
  async getMyQuestions(teacherId) {
    const response = await api.get(`/teacher/questions?teacherId=${teacherId}`);
    return response.data;
  }

  async createQuestion(questionData) {
    const response = await api.post('/teacher/questions', questionData);
    return response.data;
  }

  async updateQuestion(questionId, questionData) {
    const response = await api.put(`/teacher/questions/${questionId}`, questionData);
    return response.data;
  }

  async deleteQuestion(questionId) {
    const response = await api.delete(`/teacher/questions/${questionId}`);
    return response.data;
  }

  // Tests
  async getMyTests() {
    const response = await api.get('/teacher/tests');
    return response.data;
  }

  async createTest(testData) {
    const response = await api.post('/teacher/tests', testData);
    return response.data;
  }

  async updateTest(testId, testData) {
    const response = await api.put(`/teacher/tests/${testId}`, testData);
    return response.data;
  }

  async deleteTest(testId) {
    const response = await api.delete(`/teacher/tests/${testId}`);
    return response.data;
  }

  async publishTest(testId) {
    const response = await api.post(`/teacher/tests/${testId}/publish`);
    return response.data;
  }

  // Dashboard Stats
  async getDashboardStats() {
    try {
      const [classes, tests] = await Promise.all([
        this.getMyClassrooms(),
        this.getMyTests(),
      ]);

      // Calculate total students from all classes
      let totalStudents = 0;
      if (classes.data && Array.isArray(classes.data)) {
        for (const classroom of classes.data) {
          if (classroom.students) {
            totalStudents += classroom.students.length;
          }
        }
      }

      return {
        totalClasses: classes.data?.length || 0,
        totalTests: tests.data?.length || 0,
        totalStudents: totalStudents,
        avgScore: 8.5, // Mock - cần API tính điểm TB
      };
    } catch (error) {
      console.error('Error fetching dashboard stats:', error);
      throw error;
    }
  }

  // ==================== ENROLLMENT REQUESTS ====================

  // Get all pending enrollment requests for teacher
  async getAllEnrollmentRequests() {
    try {
      const response = await api.get('/teacher/enrollment-requests');
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách yêu cầu tham gia lớp');
      throw error;
    }
  }

  // Get pending enrollment requests count
  async getEnrollmentRequestsCount() {
    try {
      const response = await api.get('/teacher/enrollment-requests/count');
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải số lượng yêu cầu');
      throw error;
    }
  }

  // Get enrollment requests for a specific classroom
  async getClassroomEnrollmentRequests(classroomId) {
    try {
      const response = await api.get(`/teacher/classrooms/${classroomId}/enrollment-requests`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể tải danh sách yêu cầu tham gia lớp');
      throw error;
    }
  }

  // Approve an enrollment request
  async approveEnrollmentRequest(requestId) {
    try {
      const response = await api.post(`/teacher/enrollment-requests/${requestId}/approve`);
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể duyệt yêu cầu');
      throw error;
    }
  }

  // Approve multiple enrollment requests
  async approveMultipleEnrollmentRequests(requestIds) {
    try {
      const response = await api.post('/teacher/enrollment-requests/approve-multiple', { requestIds });
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể duyệt các yêu cầu');
      throw error;
    }
  }

  // Reject an enrollment request
  async rejectEnrollmentRequest(requestId, reason = '') {
    try {
      const response = await api.post(`/teacher/enrollment-requests/${requestId}/reject`, { reason });
      return response.data;
    } catch (error) {
      this.handleError(error, 'Không thể từ chối yêu cầu');
      throw error;
    }
  }
}

export default new TeacherService();
