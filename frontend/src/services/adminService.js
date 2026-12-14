
import apiClient from './apiClient';

export const adminService = {
  async getDashboardSummary() {
    const { data } = await apiClient.get('/api/admin/dashboard/summary');
    return data;
  },

  async getAllStudents() {
    const { data } = await apiClient.get('/api/students');
    return data;
  },

  async getStudentById(studentId) {
    const { data } = await apiClient.get(`/api/students/${studentId}`);
    return data;
  },

  async getAllResults() {
    const { data } = await apiClient.get('/api/admin/reports/results');
    return data;
  },

  async getExamPerformance() {
    const { data } = await apiClient.get('/api/admin/reports/performance');
    return data;
  },

  async getTopicPerformance() {
    const { data } = await apiClient.get('/api/admin/reports/topics');
    return data;
  },
};
