import http from '@/api/http';
import type { CommentVO, PageVO, Result, ReviewDetailVO, ReviewListItemVO } from '@/api/types';

export interface CreateReviewPayload {
  movieId: number;
  rating: number;
  content: string;
  spoiler: boolean;
}

export interface CreateCommentPayload {
  reviewId: number;
  parentId?: number;
  content: string;
}

export const createReviewApi = (payload: CreateReviewPayload) =>
  http.post<Result<{ reviewId: number }>>('/user/reviews', payload);

export const getReviewDetailApi = (id: number | string) =>
  http.get<Result<ReviewDetailVO>>(`/user/reviews/${id}`);

export const queryMovieReviewsApi = (movieId: number | string, params: Record<string, unknown> = {}) =>
  http.get<Result<PageVO<ReviewListItemVO>>>(`/user/reviews/movie/${movieId}`, { params });

export const createCommentApi = (payload: CreateCommentPayload) =>
  http.post<Result<{ commentId: number }>>('/user/reviews/comments', payload);

export const queryCommentsApi = (reviewId: number | string) =>
  http.get<Result<CommentVO[]>>(`/user/reviews/${reviewId}/comments`);
