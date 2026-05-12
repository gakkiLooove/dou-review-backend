import type { MovieListItemVO } from '@/api/types';

const posters = [
  'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1518895949257-7621c3c786d7?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1505686994434-e3cc5abf1330?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1511192336575-5a79af67a629?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=720&q=80'
];

const toneMap: Record<string, string> = {
  科幻: '#f59e0b',
  动画: '#3fbf8f',
  悬疑: '#6c63ff',
  爱情: '#ed6ea0',
  剧情: '#64748b',
  冒险: '#7dd3fc'
};

export const fallbackMovie: MovieListItemVO = {
  id: 0,
  title: '等待放映',
  summary: '后台数据接入后，这里会显示真实电影。',
  releaseDate: null,
  durationMinutes: null,
  score: 0,
  status: 1,
  categories: ['剧情'],
  tags: []
};

export function posterForMovie(id?: number): string {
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

export function movieTone(movie: Pick<MovieListItemVO, 'categories'>): string {
  return toneMap[movieGenres(movie)[0]] ?? '#7dd3fc';
}

export function movieEmotionLabel(movie: Pick<MovieListItemVO, 'categories'>): string {
  return movieGenres(movie)[0] ?? '剧情';
}
