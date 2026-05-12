import type { EmotionKey } from './movies';

export interface ReviewItem {
  id: number;
  movieId: number;
  title: string;
  author: string;
  rating: number;
  emotion: EmotionKey;
  emotionLabel: string;
  excerpt: string;
  content: string;
  likes: number;
  comments: number;
  spoiler: boolean;
  createdAt: string;
}

export const reviews: ReviewItem[] = [
  {
    id: 101,
    movieId: 1,
    title: '时间不是敌人，遗忘才是',
    author: '银幕观察员',
    rating: 9.6,
    emotion: 'shock',
    emotionLabel: '震撼',
    excerpt: '它把虫洞、黑洞和相对论拍成了情感命题，最硬的科学设定服务于最柔软的父女关系。',
    content: '影片的厉害之处不是把宇宙拍得多大，而是让宏大叙事始终有一个可以抵达的情感坐标。库珀每一次选择都不是抽象的英雄主义，而是和家人、未来以及人类命运之间的艰难平衡。',
    likes: 1286,
    comments: 214,
    spoiler: false,
    createdAt: '2026-04-20'
  },
  {
    id: 102,
    movieId: 2,
    title: '被记住，就是另一种回家',
    author: '暖光放映室',
    rating: 9.3,
    emotion: 'heal',
    emotionLabel: '治愈',
    excerpt: '色彩、音乐和亲情被组合成一种极稳定的情绪体验，适合中期展示作为“治愈”标签样本。',
    content: '它没有把死亡处理成沉重终点，而是用节日、音乐和家族记忆重建了人与逝者之间的联系。观众流泪不是因为被煽动，而是因为每个人都能想到自己不愿遗忘的人。',
    likes: 932,
    comments: 136,
    spoiler: false,
    createdAt: '2026-04-19'
  },
  {
    id: 103,
    movieId: 3,
    title: '反转不是技巧，是叙事信用的回收',
    author: '悬疑拆解者',
    rating: 8.9,
    emotion: 'mystery',
    emotionLabel: '悬疑',
    excerpt: '每个细节都像是在为最后的反转预付款，回看时几乎没有废镜头。',
    content: '这类影片最怕为了反转而反转，但它把询问过程做成了心理博弈。观众以为自己在听解释，实际是在看角色不断暴露控制欲、恐惧和侥幸心理。',
    likes: 711,
    comments: 89,
    spoiler: true,
    createdAt: '2026-04-18'
  }
];

export const featuredReviews = reviews;

export const getReviewsByMovie = (movieId: number | string) => reviews.filter((review) => review.movieId === Number(movieId));
