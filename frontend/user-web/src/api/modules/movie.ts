import http from '@/api/http';
import type { MovieDetailVO, MovieListItemVO, PageVO, Result, ReviewListItemVO } from '@/api/types';

export const queryMoviesApi = (params: Record<string, unknown> = {}) =>
  http.get<Result<PageVO<MovieListItemVO>>>('/user/movies', { params });

export const getMovieDetailApi = (id: number | string) =>
  http.get<Result<MovieDetailVO>>(`/user/movies/${id}`);

export const queryMovieReviewsApi = (movieId: number | string, params: Record<string, unknown> = {}) =>
  http.get<Result<PageVO<ReviewListItemVO>>>(`/user/movies/${movieId}/reviews`, { params });
