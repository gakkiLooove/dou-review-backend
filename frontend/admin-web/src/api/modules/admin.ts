import http from '@/api/http';
import type {
  DashboardMetricsVO,
  AiUsageVO,
  MovieDetailVO,
  MovieImportResultVO,
  MovieListItemVO,
  MovieUpsertDTO,
  ModerationSummaryVO,
  OperationLogVO,
  PageVO,
  ReportVO,
  Result,
  ReviewListItemVO,
  SensitiveWord,
  UserAdminVO
} from '@/api/types';

export const queryDashboardMetricsApi = () => http.get<Result<DashboardMetricsVO>>('/admin/dashboard/metrics');

export const queryUsersApi = (params: Record<string, unknown> = {}) =>
  http.get<Result<PageVO<UserAdminVO>>>('/admin/users', { params });

export const updateUserStatusApi = (userId: number, status: number) =>
  http.put<Result<null>>(`/admin/users/${userId}/status`, { status });

export const queryAdminMoviesApi = (params: Record<string, unknown> = {}) =>
  http.get<Result<PageVO<MovieListItemVO>>>('/admin/movies', { params });

export const getAdminMovieDetailApi = (movieId: number) =>
  http.get<Result<MovieDetailVO>>(`/admin/movies/${movieId}`);

export const createMovieApi = (payload: MovieUpsertDTO) =>
  http.post<Result<{ movieId: number }>>('/admin/movies', payload);

export const updateMovieApi = (movieId: number, payload: MovieUpsertDTO) =>
  http.put<Result<null>>(`/admin/movies/${movieId}`, payload);

export const updateMovieStatusApi = (movieId: number, status: number) =>
  http.put<Result<null>>(`/admin/movies/${movieId}/status`, { status });

export const importTmdbTopRatedApi = (payload: { limit: 100 | 250; language: string }) =>
  http.post<Result<MovieImportResultVO>>('/admin/movies/import/tmdb/top-rated', payload, { timeout: 120000 });

export const queryAdminReviewsApi = (params: Record<string, unknown> = {}) =>
  http.get<Result<PageVO<ReviewListItemVO>>>('/admin/reviews', { params });

export const moderateReviewApi = (reviewId: number, action: 'APPROVE' | 'REJECT', reason?: string) =>
  http.put<Result<null>>(`/admin/reviews/${reviewId}/moderate`, { action, reason });

export const queryReportsApi = (params: Record<string, unknown> = {}) =>
  http.get<Result<PageVO<ReportVO>>>('/admin/reports', { params });

export const decideReportApi = (reportId: number, decision: 'ACCEPT' | 'REJECT', reason?: string) =>
  http.put<Result<null>>(`/admin/reports/${reportId}/decision`, { decision, reason });

export const querySensitiveWordsApi = () =>
  http.get<Result<SensitiveWord[]>>('/admin/config/sensitive-words');

export const queryOperationLogsApi = (params: Record<string, unknown> = {}) =>
  http.get<Result<PageVO<OperationLogVO>>>('/admin/logs/operations', { params });

export const reindexSearchApi = () => http.post<Result<null>>('/admin/search/reindex');

export const moderationSummaryApi = (payload: { reviewId?: number; reportId?: number }) =>
  http.post<Result<ModerationSummaryVO>>('/admin/ai/moderation-summary', payload, { timeout: 35000 });

export const queryAiUsageApi = () => http.get<Result<AiUsageVO>>('/admin/ai/usage');
