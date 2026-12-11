
import apiClient from './apiClient';

export const attemptService = {
  async startExam(payload) {
    const { data } = await apiClient.post('/api/attempts/start', payload);
    return data;
  },

  async getAttemptById(attemptId) {
    const { data } = await apiClient.get(`/api/attempts/${attemptId}`);
    return data;
  },

  async getAttemptQuestions(attemptId) {
    const { data } = await apiClient.get(`/api/attempts/${attemptId}/questions`);
    return data;
  },

  async submitAnswer(payload) {
    const { data } = await apiClient.post('/api/attempts/answers', payload);
    return data;
  },

  async getRemainingTime(attemptId) {
    const { data } = await apiClient.get(`/api/attempts/${attemptId}/time`);
    return data;
  },

  async sendHeartbeat(attemptId) {
    const { data } = await apiClient.post(
      `/api/attempts/${attemptId}/heartbeat`
    );
    return data;
  },

  async exitExam(attemptId) {
    const { data } = await apiClient.post(
      `/api/attempts/${attemptId}/exit`
    );
    return data;
  },

  async submitExam(attemptId) {
    const { data } = await apiClient.post(`/api/attempts/${attemptId}/submit`);
    return data;
  },

  async getStudentAttempts(studentId) {
    const { data } = await apiClient.get(`/api/attempts/student/${studentId}`);
    return data;
  },
};
