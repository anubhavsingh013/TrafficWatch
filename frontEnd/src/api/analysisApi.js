import apiClient from './apiClient';
import { fetchOnce } from './requestCache';

async function getData(path, params) {
  const response = await apiClient.get(path, { params });
  return response.data;
}

export function getReportTimes() {
  return fetchOnce('report-times', () => getData('/api/analysis/report-times'));
}

export function getApiAnalysis(reportTime) {
  return fetchOnce(`analysis|${reportTime}`, () => getData('/api/analysis', { reportTime }));
}

export function getApiTrend(serviceName, apiName) {
  return fetchOnce(`trend|${serviceName}|${apiName}`, () =>
    getData('/api/analysis/trend', { serviceName, apiName }),
  );
}
