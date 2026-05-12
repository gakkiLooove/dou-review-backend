import http from '@/api/http';

export const queryMoviesApi = (params: Record<string, unknown>) => http.get('/user/movies', { params });
export const getMovieDetailApi = (id: number | string) => http.get(`/user/movies/${id}`);
