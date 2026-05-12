import http from '@/api/http';
import type { RecommendationVO, Result } from '@/api/types';

export const queryRecommendationsApi = () => http.get<Result<RecommendationVO[]>>('/user/recommendations');
