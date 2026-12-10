import apiClient from './apiClient';

export const authService = {
  async registerStudent(payload) {
    const { data } = await apiClient.post('/api/students/register', payload);
    return data;
  },

  async loginStudent(payload) {
    const { data } = await apiClient.post('/api/students/login', payload);
    return data;
  },

  async registerAdmin(payload) {
    const { data } = await apiClient.post('/api/admin/register', payload);
    return data;
  },

  async loginAdmin(payload) {
    const { data } = await apiClient.post('/api/admin/login', payload);
    return data;
  },
};

