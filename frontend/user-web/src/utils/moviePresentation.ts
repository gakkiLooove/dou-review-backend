import type { MovieListItemVO } from '@/api/types';

const posters = [
  'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1518895949257-7621c3c786d7?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1505686994434-e3cc5abf1330?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1511192336575-5a79af67a629?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=720&q=80'
];

export const DEFAULT_MOVIE_CATEGORIES = [
  '剧情',
  '喜剧',
  '爱情',
  '动作',
  '科幻',
  '动画',
  '悬疑',
  '惊悚',
  '犯罪',
  '冒险',
  '家庭',
  '奇幻',
  '历史',
  '战争',
  '传记',
  '音乐',
  '纪录片'
];

const toneMap: Record<string, string> = {
  科幻: '#f59e0b',
  喜剧: '#eab308',
  动作: '#ef4444',
  动画: '#3fbf8f',
  悬疑: '#6c63ff',
  惊悚: '#7c3aed',
  犯罪: '#334155',
  爱情: '#ed6ea0',
  剧情: '#64748b',
  冒险: '#0284c7',
  家庭: '#16a34a',
  奇幻: '#8b5cf6',
  历史: '#a16207',
  战争: '#475569',
  传记: '#0f766e',
  音乐: '#db2777',
  纪录片: '#2563eb'
};

export const fallbackMovie: MovieListItemVO = {
  id: 0,
  title: '等待放映',
  originalTitle: null,
  originalLanguage: null,
  summary: '后台数据接入后，这里会显示真实电影。',
  releaseDate: null,
  durationMinutes: null,
  score: 0,
  status: 1,
  posterPath: null,
  posterUrl: null,
  backdropPath: null,
  backdropUrl: null,
  sourceProvider: null,
  sourceId: null,
  sourceUrl: null,
  sourceRank: null,
  voteCount: null,
  popularity: null,
  categories: ['剧情'],
  tags: []
};

export function posterForMovie(movie?: number | Pick<MovieListItemVO, 'id' | 'posterUrl'>): string {
  const posterUrl = typeof movie === 'object' ? movie.posterUrl : null;
  if (posterUrl) {
    return posterUrl;
  }
  const id = typeof movie === 'number' ? movie : movie?.id;
  if (!id) {
    return posters[0];
  }
  return posters[(id - 1) % posters.length];
}

export function movieYear(movie: Pick<MovieListItemVO, 'releaseDate'>): string {
  return movie.releaseDate ? movie.releaseDate.slice(0, 4) : '未知年份';
}

export function movieGenres(movie: Pick<MovieListItemVO, 'categories'>): string[] {
  return movie.categories?.length ? movie.categories : ['剧情'];
}

export function categoryTone(category: string): string {
  return toneMap[category] ?? '#3d6fda';
}

export function movieTone(movie: Pick<MovieListItemVO, 'categories'>): string {
  return categoryTone(movieGenres(movie)[0]);
}

export function movieEmotionLabel(movie: Pick<MovieListItemVO, 'categories'>): string {
  return movieGenres(movie)[0] ?? '剧情';
}
