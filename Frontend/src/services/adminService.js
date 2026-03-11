import api from '../config/api';

class AdminService {
  // Users
  async getAllUsers() {
    const response = await api.get('/admin/users');
    return response.data;
  }

  async deleteUser(userId) {
    const response = await api.delete(`/admin/users/${userId}`);
    return response.data;
  }

  async updateUser(userId, userData) {
    const response = await api.put(`/admin/users/${userId}`, userData);
    return response.data;
  }

  // Teachers
  async getAllTeachers() {
    const response = await api.get('/admin/teachers');
    return response.data;
  }

  async createTeacher(teacherData) {
    const response = await api.post('/admin/teachers', teacherData);
    return response.data;
  }

  // Students
  async getAllStudents() {
    const response = await api.get('/admin/students');
    return response.data;
  }

  async createStudent(studentData) {
    const response = await api.post('/admin/students', studentData);
    return response.data;
  }

  // Statistics
  async getSystemStats() {
    try {
      const [users, teachers, students] = await Promise.all([
        this.getAllUsers(),
        this.getAllTeachers(),
        this.getAllStudents(),
      ]);

      return {
        totalUsers: users.data?.length || 0,
        totalTeachers: teachers.data?.length || 0,
        totalStudents: students.data?.length || 0,
        totalClasses: 12, // Mock - có thể thêm API sau
      };
    } catch (error) {
      console.error('Error fetching system stats:', error);
      throw error;
    }
  }

  // Classrooms
  async getAllClassrooms() {
    const response = await api.get('/admin/classrooms');
    return response.data;
  }

  async deleteClassroom(classroomId) {
    const response = await api.delete(`/admin/classrooms/${classroomId}`);
    return response.data;
  }

  // Questions
  async getAllQuestions() {
    const response = await api.get('/admin/questions/all');
    return response.data;
  }
}

export default new AdminService();
