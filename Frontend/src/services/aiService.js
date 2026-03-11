import api from '../config/api';

class AIService {
  // Check if AI is configured on server and get available providers
  async checkStatus() {
    try {
      const response = await api.get('/ai/status');
      return response.data.data;
    } catch (error) {
      console.error('AI Status Error:', error);
      return { configured: false, gemini: false, openai: false };
    }
  }

  // Get available AI providers
  async getProviders() {
    try {
      const response = await api.get('/ai/providers');
      return response.data.data;
    } catch (error) {
      console.error('Get Providers Error:', error);
      return { gemini: false, openai: false, defaultProvider: 'gemini' };
    }
  }

  // Generate questions using server-side AI
  async generateQuestionsFromServer({
    subject,
    topic,
    difficulty,
    cognitiveLevel,
    questionType,
    count = 5,
    documentContent = '',
    aiProvider = null, // "gemini" or "openai"
  }) {
    try {
      const response = await api.post('/ai/generate-questions', {
        subject,
        topic,
        difficulty,
        cognitiveLevel,
        questionType,
        count,
        documentContent,
        aiProvider,
      });
      
      if (response.data.success) {
        return response.data.data;
      }
      throw new Error(response.data.message);
    } catch (error) {
      console.error('Generate Questions Error:', error);
      throw new Error(error.response?.data?.message || 'Lỗi khi tạo câu hỏi từ AI');
    }
  }

  // Chat with AI using server-side API
  async chatFromServer(message, provider = null) {
    try {
      const response = await api.post('/ai/chat', { message, provider });
      if (response.data.success) {
        return response.data.data.response;
      }
      throw new Error(response.data.message);
    } catch (error) {
      console.error('Chat Error:', error);
      throw new Error(error.response?.data?.message || 'Lỗi khi chat với AI');
    }
  }

  // Legacy: Generate questions (auto-detect server or client-side)
  async generateQuestions(subject, topic, difficulty, count = 5) {
    const status = await this.checkStatus();
    if (status.configured) {
      return this.generateQuestionsFromServer({
        subject,
        topic,
        difficulty,
        cognitiveLevel: 'REMEMBER',
        questionType: 'MULTIPLE_CHOICE',
        count,
      });
    }
    throw new Error('AI chưa được cấu hình. Vui lòng liên hệ quản trị viên.');
  }

  // Legacy: Chat with AI
  async chatWithAI(message) {
    const status = await this.checkStatus();
    if (status.configured) {
      return this.chatFromServer(message);
    }
    throw new Error('AI chưa được cấu hình. Vui lòng liên hệ quản trị viên.');
  }
}

export default new AIService();
