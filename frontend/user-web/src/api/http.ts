import axios from 'axios';
import { useAuthStore } from '@/stores/auth';
import type { AuthTokenVO } from '@/api/modules/auth';
import type { Result } from '@/api/types';

const http = axios.create({
  baseURL: '/api/v1',
  timeout: 10000
});

const plainHttp = axios.create({
  baseURL: '/api/v1',
  timeout: 10000
});

let refreshPromise: Promise<AuthTokenVO | null> | null = null;

function redirectToLogin(): void {
  const currentPath = `${window.location.pathname}${window.location.search}${window.location.hash}`;
  const target = currentPath && !currentPath.startsWith('/login') && !currentPath.startsWith('/register')
    ? `/login?redirect=${encodeURIComponent(currentPath)}`
    : '/login';
  window.location.href = target;
}

http.interceptors.request.use((config) => {
  const authStore = useAuthStore();
  if (authStore.accessToken) {
    config.headers.Authorization = `Bearer ${authStore.accessToken}`;
  }
  return config;
});

http.interceptors.response.use(
  (response) => response,
  async (error) => {
    const authStore = useAuthStore();
    const original = error.config as (typeof error.config & { _retried?: boolean });
    const status = error.response?.status;
    const url: string = original?.url ?? '';
    const isAuthApi = url.includes('/user/auth/login') || url.includes('/user/auth/register') || url.includes('/user/auth/refresh');

    if (status !== 401 || !original || original._retried || isAuthApi) {
      return Promise.reject(error);
    }
    if (!authStore.refreshToken) {
      authStore.clearSession();
      redirectToLogin();
      return Promise.reject(error);
    }

    original._retried = true;

    if (!refreshPromise) {
      refreshPromise = plainHttp
        .post<Result<AuthTokenVO>>('/user/auth/refresh', { refreshToken: authStore.refreshToken })
        .then((res) => {
          if (res.data.code !== 0 || !res.data.data) {
            return null;
          }
          authStore.setSession(res.data.data);
          return res.data.data;
        })
        .catch(() => null)
        .finally(() => {
          refreshPromise = null;
        });
    }

    const refreshed = await refreshPromise;
    if (!refreshed) {
      authStore.clearSession();
      redirectToLogin();
      return Promise.reject(error);
    }

    original.headers = original.headers ?? {};
    original.headers.Authorization = `Bearer ${refreshed.accessToken}`;
    return http(original);
  }
);

export default http;
