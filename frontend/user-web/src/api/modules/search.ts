import http from '@/api/http';
import type { Result, SearchResultVO } from '@/api/types';

export const searchApi = (params: Record<string, unknown>) =>
  http.get<Result<SearchResultVO[]>>('/user/search', { params });
