
import apiClient from './apiClient';

export const examService = {
  async getAllExams() {
    const { data } = await apiClient.get('/api/exams');
    return data;
  },

  async getExamById(examId) {
    const { data } = await apiClient.get(`/api/exams/${examId}`);
    return data;
  },

  async createExam(payload) {
    const { data } = await apiClient.post('/api/exams', payload);
    return data;
  },

  async updateExamSchedule(examId, payload) {
    const { data } = await apiClient.put(
      `/api/exams/${examId}/schedule`,
      payload
    );
    return data;
  },

  async addQuestion(payload) {
    const { data } = await apiClient.post('/api/questions', payload);
    return data;
  },

  async getQuestionsByExamId(examId) {
    const { data } = await apiClient.get(`/api/questions/exam/${examId}`);
    return data;
  },
};
