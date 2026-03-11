import api from '../config/api';

class SubjectService {
  // ==================== SUBJECTS ====================
  
  async getAllSubjects() {
    const response = await api.get('/public/subjects');
    return response.data?.data || response.data || [];
  }

  async getSubjectById(subjectId) {
    const response = await api.get(`/public/subjects/${subjectId}`);
    return response.data?.data || response.data;
  }

  async createSubject(subjectData) {
    const response = await api.post('/subjects', subjectData);
    return response.data?.data || response.data;
  }

  async updateSubject(subjectId, subjectData) {
    const response = await api.put(`/subjects/${subjectId}`, subjectData);
    return response.data?.data || response.data;
  }

  async deleteSubject(subjectId) {
    const response = await api.delete(`/subjects/${subjectId}`);
    return response.data;
  }

  // ==================== TOPICS ====================

  async getSubjectTopics(subjectId) {
    // Try authenticated endpoint first, fallback to public
    try {
      const response = await api.get(`/subjects/${subjectId}/topics`);
      return response.data?.data || response.data || [];
    } catch (error) {
      // Fallback to public endpoint
      const response = await api.get(`/public/subjects/${subjectId}/topics`);
      return response.data?.data || response.data || [];
    }
  }

  async getAllTopics() {
    const response = await api.get('/subjects/topics');
    return response.data?.data || response.data || [];
  }

  async getTopicById(topicId) {
    const response = await api.get(`/public/topics/${topicId}`);
    return response.data?.data || response.data;
  }

  async createTopic(topicData) {
    const response = await api.post('/subjects/topics', topicData);
    return response.data?.data || response.data;
  }

  async updateTopic(topicId, topicData) {
    const response = await api.put(`/subjects/topics/${topicId}`, topicData);
    return response.data?.data || response.data;
  }

  async deleteTopic(topicId) {
    const response = await api.delete(`/subjects/topics/${topicId}`);
    return response.data;
  }
}

export default new SubjectService();
