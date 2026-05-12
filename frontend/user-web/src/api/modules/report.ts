import http from '@/api/http';
import type { Result } from '@/api/types';

export const createReportApi = (payload: { targetType: string; targetId: number; reason: string; evidence?: string }) =>
  http.post<Result<{ accepted: boolean; reportId: number; targetType: string; targetId: number }>>('/user/reports', payload);
