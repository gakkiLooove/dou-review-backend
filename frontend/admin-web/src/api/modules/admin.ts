import http from '@/api/http';

export const queryDashboardMetricsApi = () => http.get('/admin/dashboard/metrics');
export const queryUsersApi = (params: Record<string, unknown>) => http.get('/admin/users', { params });
export const queryReportsApi = (params: Record<string, unknown>) => http.get('/admin/reports', { params });
