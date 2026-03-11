import api from '../config/api';

class LessonService {
  // Create a new lesson
  async createLesson(lessonData) {
    const response = await api.post('/lessons', lessonData);
    return response.data;
  }

  // Update a lesson
  async updateLesson(lessonId, lessonData) {
    const response = await api.put(`/lessons/${lessonId}`, lessonData);
    return response.data;
  }

  // Delete a lesson
  async deleteLesson(lessonId) {
    const response = await api.delete(`/lessons/${lessonId}`);
    return response.data;
  }

  // Get lesson by ID
  async getLessonById(lessonId) {
    const response = await api.get(`/lessons/${lessonId}`);
    return response.data;
  }

  // Get all lessons with filters (for teachers/admins)
  async getLessons(params = {}) {
    const queryParams = new URLSearchParams();
    if (params.search) queryParams.append('search', params.search);
    if (params.subjectId) queryParams.append('subjectId', params.subjectId);
    if (params.topicId) queryParams.append('topicId', params.topicId);
    if (params.creatorId) queryParams.append('creatorId', params.creatorId);
    queryParams.append('page', params.page ?? 0);
    queryParams.append('size', params.size ?? 20);
    
    const response = await api.get(`/lessons?${queryParams.toString()}`);
    return response.data;
  }

  // Get published lessons (for students)
  async getPublishedLessons(params = {}) {
    const queryParams = new URLSearchParams();
    if (params.subjectId) queryParams.append('subjectId', params.subjectId);
    if (params.topicId) queryParams.append('topicId', params.topicId);
    if (params.grade) queryParams.append('grade', params.grade);
    queryParams.append('page', params.page ?? 0);
    queryParams.append('size', params.size ?? 20);
    
    const response = await api.get(`/lessons/published?${queryParams.toString()}`);
    return response.data;
  }

  // Get popular lessons
  async getPopularLessons(params = {}) {
    const queryParams = new URLSearchParams();
    if (params.search) queryParams.append('search', params.search);
    if (params.subjectId) queryParams.append('subjectId', params.subjectId);
    queryParams.append('page', params.page ?? 0);
    queryParams.append('size', params.size ?? 10);
    
    const response = await api.get(`/lessons/popular?${queryParams.toString()}`);
    return response.data;
  }

  // Increment view count
  async incrementViewCount(lessonId) {
    const response = await api.post(`/lessons/${lessonId}/view`);
    return response.data;
  }

  // Toggle publish status
  async togglePublish(lessonId) {
    const response = await api.post(`/lessons/${lessonId}/toggle-publish`);
    return response.data;
  }
}

export default new LessonService();
