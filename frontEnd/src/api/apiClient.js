import axios from 'axios';

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
});

const devDelayMs = import.meta.env.DEV ? Number(import.meta.env.VITE_API_DELAY_MS || 0) : 0;

if (devDelayMs > 0) {
  apiClient.interceptors.request.use(
    (config) => new Promise((resolve) => setTimeout(() => resolve(config), devDelayMs)),
  );
}

export function getErrorMessage(error) {
  return error.response?.data?.message || 'Could not reach the server. Make sure the backend is running.';
}

export default apiClient;
