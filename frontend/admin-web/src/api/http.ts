import axios from 'axios';
import { useAuthStore } from '@/stores/auth';
import { redirectToUnifiedLogin } from '@/utils/authRedirect';

const http = axios.create({
  baseURL: '/api/v1',
  timeout: 10000
});

http.interceptors.request.use((config) => {
  const authStore = useAuthStore();
  if (authStore.accessToken) {
    config.headers.Authorization = `Bearer ${authStore.accessToken}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const authStore = useAuthStore();
      authStore.clearSession();
      redirectToUnifiedLogin(`${window.location.pathname}${window.location.search}${window.location.hash}`);
    }
    return Promise.reject(error);
  }
);

export default http;
