import http from '@/api/http';
import type { Result } from '@/api/types';

export const likeReviewApi = (reviewId: number) =>
  http.post<Result<{ liked: boolean; reviewId: number }>>('/user/interactions/likes', { reviewId });

export const unlikeReviewApi = (reviewId: number) =>
  http.delete<Result<{ liked: boolean; reviewId: number }>>(`/user/interactions/likes/${reviewId}`);

export const favoriteReviewApi = (reviewId: number) =>
  http.post<Result<{ favorited: boolean; reviewId: number }>>('/user/interactions/favorites', { reviewId });

export const unfavoriteReviewApi = (reviewId: number) =>
  http.delete<Result<{ favorited: boolean; reviewId: number }>>(`/user/interactions/favorites/${reviewId}`);
