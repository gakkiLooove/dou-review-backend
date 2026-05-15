import http from '@/api/http';
import type { MovieAdviceVO, Result, ReviewAssistVO } from '@/api/types';

export interface MovieAdvicePayload {
  mood?: string;
  genres?: string[];
  keywords?: string;
  durationPreference?: string;
  audience?: string;
}

export interface ReviewAssistPayload {
  movieId: number;
  rating?: number;
  draftContent?: string;
  assistType?: 'OUTLINE' | 'POLISH' | 'TITLE' | 'RISK';
}

export const movieAdviceApi = (payload: MovieAdvicePayload) =>
  http.post<Result<MovieAdviceVO>>('/user/ai/movie-advice', payload, { timeout: 35000 });

export const reviewAssistApi = (payload: ReviewAssistPayload) =>
  http.post<Result<ReviewAssistVO>>('/user/ai/review-assist', payload, { timeout: 35000 });
