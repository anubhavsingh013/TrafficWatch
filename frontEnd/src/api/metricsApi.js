import apiClient from './apiClient';
import { clearCache, fetchOnce } from './requestCache';

async function loadReports() {
  const response = await apiClient.get('/api/metrics/reports');
  return response.data;
}

export function getReports() {
  return fetchOnce('reports', loadReports);
}

export async function uploadReport(file, reportTime) {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('reportTime', reportTime);
  const response = await apiClient.post('/api/metrics/upload', formData);
  clearCache();
  return response.data;
}

export async function deleteReportByTime(reportTime) {
  try {
    await apiClient.delete('/api/metrics', { params: { reportTime } });
  } catch (error) {
    const alreadyDeleted = error.response?.status === 404;
    if (!alreadyDeleted) {
      throw error;
    }
  }
  clearCache();
}
