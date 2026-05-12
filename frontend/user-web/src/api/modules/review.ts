import http from '@/api/http';

export const createReviewApi = (payload: Record<string, unknown>) => http.post('/user/reviews', payload);
export const getReviewDetailApi = (id: number | string) => http.get(`/user/reviews/${id}`);
