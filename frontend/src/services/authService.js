
import apiClient from './apiClient';

// Ensure the browser has a fresh CSRF cookie before changing server data.
async function prepareCsrf() {
  await apiClient.get('/api/auth/csrf');
}

export const authService = {
  async registerStudent(payload) {
    await prepareCsrf();

    const { data } = await apiClient.post(
      '/api/students/register',
      payload
    );

    return data;
  },

  async loginStudent(payload) {
    await prepareCsrf();

    const { data } = await apiClient.post(
      '/api/students/login',
      payload
    );

    return data;
  },

  async registerAdmin(payload) {
    await prepareCsrf();

    const { data } = await apiClient.post(
      '/api/admin/register',
      payload
    );

    return data;
  },

  async loginAdmin(payload) {
    await prepareCsrf();

    const { data } = await apiClient.post(
      '/api/admin/login',
      payload
    );

    return data;
  },
};
