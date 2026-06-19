import type { MovieListItemVO } from '@/api/types';

const posters = [
  'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1518895949257-7621c3c786d7?auto=format&fit=crop&w=720&q=80',
  'https://images.unsplash.com/photo-1505686994434-e3cc5abf1330?auto=format&fit=crop&w=720&q=80'
];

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

export function movieYear(releaseDate?: string | null): string {
  return releaseDate ? releaseDate.slice(0, 4) : '未知年份';
}
