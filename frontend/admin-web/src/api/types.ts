export interface Result<T> {
  code: number;
  message: string;
  data: T;
  traceId: string;
  timestamp: string;
}

export interface PageVO<T> {
  total: number;
  records: T[];
}

export interface DashboardMetricsVO {
  userCount: number;
  reviewCount: number;
  pendingReportCount: number;
}

export interface UserAdminVO {
  userId: number;
  mobile: string;
  nickname: string;
  roleCode: string;
  status: number;
}

export interface MovieListItemVO {
  id: number;
  title: string;
  originalTitle: string | null;
  originalLanguage: string | null;
  summary: string;
  releaseDate: string | null;
  durationMinutes: number | null;
  score: number;
  status: number;
  posterPath: string | null;
  posterUrl: string | null;
  backdropPath: string | null;
  backdropUrl: string | null;
  sourceProvider: string | null;
  sourceId: string | null;
  sourceUrl: string | null;
  sourceRank: number | null;
  voteCount: number | null;
  popularity: number | null;
  categories: string[];
  tags: string[];
}

export interface MovieDetailVO extends MovieListItemVO {
  directors: string[];
  actors: string[];
}

export interface MovieUpsertDTO {
  title: string;
  originalTitle?: string | null;
  originalLanguage?: string | null;
  summary?: string;
  releaseDate?: string | null;
  durationMinutes?: number | null;
  score?: number;
  status?: number;
  posterPath?: string | null;
  backdropPath?: string | null;
  sourceProvider?: string | null;
  sourceId?: string | null;
  sourceUrl?: string | null;
  sourceRank?: number | null;
  voteCount?: number | null;
  popularity?: number | null;
  categories: string[];
  tags: string[];
  directors: string[];
  actors: string[];
}

export interface MovieImportFailureVO {
  sourceId: number | null;
  title: string | null;
  reason: string;
}

export interface MovieImportResultVO {
  added: number;
  updated: number;
  skipped: number;
  failures: MovieImportFailureVO[];
}

export interface ReviewListItemVO {
  reviewId: number;
  movieId: number;
  movieTitle: string;
  userId: number;
  nickname: string;
  rating: number;
  spoiler: boolean;
  status: number;
  content: string;
  likeCount: number;
  favoriteCount: number;
  commentCount: number;
  createdAt: string;
}

export interface ReportVO {
  reportId: number;
  targetType: string;
  targetId: number;
  reporterId: number;
  reporterNickname: string;
  reason: string;
  evidence: string | null;
  status: number;
  createdAt: string;
}

export interface SensitiveWord {
  id: number;
  word: string;
  severity: number;
}

export interface OperationLogVO {
  id: number;
  userId: number | null;
  operationType: string;
  requestUri: string;
  requestMethod: string;
  responseCode: number;
  traceId: string;
  createdAt: string;
}

export interface ModerationSummaryVO {
  aiAvailable: boolean;
  provider: string;
  model: string;
  summary: string;
  riskLevel: 'LOW' | 'MEDIUM' | 'HIGH' | string;
  riskReasons: string[];
  suggestedAction: string;
  adminNote: string;
}

export interface AiUsageSceneVO {
  scenario: string;
  calls: number;
  failedCalls: number;
  averageLatencyMs: number;
}

export interface AiUsageVO {
  todayCalls: number;
  failedCalls: number;
  averageLatencyMs: number;
  scenes: AiUsageSceneVO[];
}
