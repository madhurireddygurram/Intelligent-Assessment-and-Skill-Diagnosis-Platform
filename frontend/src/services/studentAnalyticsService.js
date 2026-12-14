import apiClient from './apiClient';

export const studentAnalyticsService = {
  async getTopicPerformance() {
    const { data } = await apiClient.get('/api/student/analytics/topics');
    return data;
  },
};