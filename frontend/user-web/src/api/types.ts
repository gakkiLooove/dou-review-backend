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

export interface ReviewDetailVO extends ReviewListItemVO {}

export interface CommentVO {
  commentId: number;
  reviewId: number;
  userId: number;
  nickname: string;
  parentId: number;
  content: string;
  createdAt: string;
}

export interface NotificationVO {
  id: number;
  type: string;
  title: string;
  content: string;
  bizType: string | null;
  bizId: number | null;
  read: boolean;
  createdAt: string;
}

export interface SearchResultVO {
  type: 'movie' | 'review';
  refId: number;
  title: string;
  posterUrl: string | null;
}

export interface RecommendationVO {
  movieId: number;
  reason: string;
}

export interface MovieAdviceItemVO {
  movieId: number | null;
  title: string;
  reason: string;
  fit: string;
  confidence: string;
}

export interface MovieAdviceVO {
  aiAvailable: boolean;
  provider: string;
  model: string;
  summary: string;
  recommendations: MovieAdviceItemVO[];
  viewingTips: string[];
}

export interface MovieInsightVO {
  aiAvailable: boolean;
  provider: string;
  model: string;
  summary: string;
  themes: string[];
  reviewAngles: string[];
  watchTips: string[];
  spoilerWarning: string;
}

export interface ReviewAssistVO {
  aiAvailable: boolean;
  provider: string;
  model: string;
  titleSuggestions: string[];
  outline: string[];
  polishedContent: string;
  riskTips: string[];
}
