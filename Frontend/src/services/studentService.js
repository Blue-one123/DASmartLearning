import api from '../config/api';

class StudentService {
  // Profile
  async getProfile(studentId) {
    const response = await api.get(`/student/profile?studentId=${studentId}`);
    return response.data;
  }

  async updateProfile(studentId, profileData) {
    const response = await api.put(`/student/profile?studentId=${studentId}`, profileData);
    return response.data;
  }

  // Classroom (Legacy)
  async joinClass(studentId, classCode) {
    const response = await api.post(`/student/join-class?studentId=${studentId}&classCode=${classCode}`);
    return response.data;
  }

  // New Classroom APIs
  async getMyClassroom() {
    const response = await api.get('/student/my-classroom');
    return response.data;
  }

  async joinClassroom(classCode, message = '') {
    const response = await api.post('/student/join-classroom', { classCode, message });
    return response.data;
  }

  async leaveClassroom() {
    const response = await api.post('/student/leave-classroom');
    return response.data;
  }

  // Enrollment Requests
  async getMyEnrollmentRequests() {
    const response = await api.get('/student/enrollment-requests');
    return response.data;
  }

  async getPendingEnrollmentRequest() {
    const response = await api.get('/student/enrollment-requests/pending');
    return response.data;
  }

  async cancelEnrollmentRequest(requestId) {
    const response = await api.delete(`/student/enrollment-requests/${requestId}`);
    return response.data;
  }

  async getClassroomTests() {
    const response = await api.get('/student/classroom-tests');
    return response.data;
  }

  // Tests
  async getAvailableTests(studentId) {
    const response = await api.get(`/student/tests?studentId=${studentId}`);
    return response.data;
  }

  async getTestById(testId) {
    const response = await api.get(`/student/tests/${testId}`);
    return response.data;
  }

  async getTestForTaking(testId) {
    const response = await api.get(`/student/tests/${testId}/take`);
    return response.data;
  }

  async submitTest(testId, answers) {
    const response = await api.post('/student/submit-test', { testId, answers });
    return response.data;
  }

  // Submissions
  async submitTest(submissionData) {
    const response = await api.post('/student/submissions', submissionData);
    return response.data;
  }

  async getMySubmissions(studentId) {
    const response = await api.get(`/student/submissions?studentId=${studentId}`);
    return response.data;
  }

  async getSubmissionDetail(submissionId) {
    const response = await api.get(`/student/submissions/${submissionId}`);
    return response.data;
  }

  // Get detailed feedback for a submission (Requirements: 6.4, 6.5)
  async getSubmissionFeedback(submissionId) {
    const response = await api.get(`/grading/feedback/${submissionId}`);
    return response.data;
  }

  // Learning Progress
  async getLearningProgress(studentId) {
    const response = await api.get(`/student/progress?studentId=${studentId}`);
    return response.data;
  }

  async getWeakTopics(studentId) {
    const response = await api.get(`/student/weak-topics?studentId=${studentId}`);
    return response.data;
  }

  // Badges
  async getMyBadges(studentId) {
    const response = await api.get(`/student/badges?studentId=${studentId}`);
    return response.data;
  }

  // Dashboard Stats
  async getDashboardStats(studentId) {
    try {
      const [profile, submissions, tests] = await Promise.all([
        this.getProfile(studentId),
        this.getMySubmissions(studentId),
        this.getAvailableTests(studentId),
      ]);

      // Calculate average score
      let avgScore = 0;
      if (submissions.data && submissions.data.length > 0) {
        const totalScore = submissions.data.reduce((sum, sub) => sum + (sub.score || 0), 0);
        avgScore = (totalScore / submissions.data.length).toFixed(1);
      }

      return {
        profile: profile.data,
        totalSubmissions: submissions.data?.length || 0,
        availableTests: tests.data?.length || 0,
        avgScore: avgScore || 0,
      };
    } catch (error) {
      console.error('Error fetching dashboard stats:', error);
      throw error;
    }
  }
}

export default new StudentService();
