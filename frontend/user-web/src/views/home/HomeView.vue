<template>
  <div class="dream-home page-shell" :style="{ '--accent': activeEmotion.tone }">
    <section class="entrance dream-panel">
      <div class="entrance-copy">
        <span class="kicker">今晚按心情挑电影</span>
        <h1>豆影时光</h1>
        <p>{{ activeEmotion.copy }}</p>
        <div class="dream-actions">
          <button class="primary-dream" @click="$router.push('/search')">发现好片</button>
          <button class="ghost-dream" @click="$router.push('/reviews/new')">写一篇影评</button>
        </div>
      </div>

      <div class="hero-showcase">
        <div class="mood-board" aria-label="按心情筛选">
          <button
            v-for="emotion in emotionOptions"
            :key="emotion.key"
            class="mood-chip"
            :class="{ active: selectedEmotion === emotion.key }"
            :style="{ '--chip': emotion.tone }"
            @click="selectedEmotion = emotion.key"
          >
            <span>{{ emotion.label }}</span>
            <em>{{ categoryByEmotion[emotion.key] }}</em>
          </button>
        </div>

        <RouterLink :to="`/movies/${featuredMovie.id}`" class="now-showing ticket">
          <span class="ticket-label">今日推荐</span>
          <img :src="featuredMovie.poster" :alt="featuredMovie.title" />
          <div>
            <strong>{{ featuredMovie.title }}</strong>
            <p>{{ featuredMovie.quote }}</p>
            <em>{{ featuredMovie.emotionLabel }} · ★ {{ featuredMovie.rating }}</em>
          </div>
        </RouterLink>
      </div>
    </section>

    <section class="floating-reviews">
      <div class="section-title">
        <div>
          <h2>新鲜影评</h2>
          <p>看看大家刚刚留下的观影感受</p>
        </div>
      </div>
      <div class="note-field">
        <article
          v-for="(review, index) in featuredReviews"
          :key="review.id"
          class="paper-note"
          :style="{ '--r': `${noteRotations[index]}deg` }"
        >
          <span>{{ review.emotionLabel }}</span>
          <h3>{{ review.title }}</h3>
          <p>{{ review.excerpt }}</p>
          <strong>{{ review.likes }} 次共鸣</strong>
        </article>
      </div>
    </section>

    <section class="dream-program">
      <div class="section-title">
        <div>
          <h2>今日片单</h2>
          <p>按情绪和类型快速找到适合今晚的电影</p>
        </div>
        <button class="text-link" @click="$router.push('/movies')">查看全部电影</button>
      </div>
      <div class="room-grid">
        <RouterLink v-for="movie in visibleMovies" :key="movie.id" :to="`/movies/${movie.id}`" class="room-card">
          <img :src="movie.poster" :alt="movie.title" />
          <div class="room-glow" />
          <div class="room-info">
            <span>{{ movie.emotionLabel }} 房间</span>
            <h3>{{ movie.title }}</h3>
            <p>{{ movie.genre.join(' / ') }} · {{ movie.year }}</p>
          </div>
        </RouterLink>
      </div>
    </section>

    <section class="private-list dream-panel">
      <div>
      <span class="kicker">猜你喜欢</span>
        <h2>根据评分、热度和互动生成你的私人片单</h2>
      </div>
      <div class="reel-track">
        <span v-for="movie in rankedMovies" :key="movie.id">◌ {{ movie.title }} / {{ movie.reason }}</span>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { queryMoviesApi } from '@/api/modules/movie';
import { queryMovieReviewsApi } from '@/api/modules/review';
import { queryRecommendationsApi } from '@/api/modules/recommendation';
import type { MovieListItemVO, RecommendationVO, ReviewListItemVO } from '@/api/types';
import { fallbackMovie, movieEmotionLabel, movieGenres, movieTone, movieYear, posterForMovie } from '@/utils/moviePresentation';

type EmotionKey = 'heal' | 'burn' | 'mystery' | 'romance' | 'alone' | 'shock';
interface EmotionOption {
  key: EmotionKey;
  label: string;
  tone: string;
  copy: string;
}
interface MovieCard {
  id: number;
  title: string;
  poster: string;
  genre: string[];
  year: string;
  rating: number;
  emotionLabel: string;
  quote: string;
  reason: string;
}
interface FeaturedReview {
  id: number;
  title: string;
  emotionLabel: string;
  excerpt: string;
  likes: number;
}

const selectedEmotion = ref<EmotionKey>('heal');
const movieRows = ref<MovieListItemVO[]>([]);
const reviewRows = ref<ReviewListItemVO[]>([]);
const recommendationRows = ref<RecommendationVO[]>([]);
const noteRotations = [-3, 2.6, -1.5];
const emotionOptions: EmotionOption[] = [
  { key: 'heal', label: '治愈', tone: '#3fbf8f', copy: '适合疲惫的一天，用温柔故事恢复秩序感。' },
  { key: 'burn', label: '热血', tone: '#f25f4c', copy: '高燃、逆转、群像，让观影情绪持续升温。' },
  { key: 'mystery', label: '悬疑', tone: '#6c63ff', copy: '跟随线索进入迷雾，在反转中重新理解人物。' },
  { key: 'romance', label: '浪漫', tone: '#ed6ea0', copy: '把未说出口的心事，交给光影里的相遇。' },
  { key: 'alone', label: '孤独', tone: '#64748b', copy: '安静、克制、留白，适合一个人慢慢看完。' },
  { key: 'shock', label: '震撼', tone: '#f59e0b', copy: '大银幕质感与强冲击叙事，留下很长的回声。' }
];
const categoryByEmotion: Record<EmotionKey, string> = {
  heal: '动画',
  burn: '冒险',
  mystery: '悬疑',
  romance: '爱情',
  alone: '剧情',
  shock: '科幻'
};

const activeEmotion = computed(() => emotionOptions.find((item) => item.key === selectedEmotion.value) ?? emotionOptions[0]);
const movies = computed<MovieCard[]>(() => (movieRows.value.length ? movieRows.value : [fallbackMovie]).map(toMovieCard));
const visibleMovies = computed(() => {
  const label = categoryByEmotion[selectedEmotion.value];
  const matched = movies.value.filter((movie) => movie.genre.includes(label));
  return (matched.length ? matched : movies.value).slice(0, 6);
});
const featuredMovie = computed(() => visibleMovies.value[0] ?? toMovieCard(fallbackMovie));
const rankedMovies = computed<MovieCard[]>(() => {
  if (recommendationRows.value.length) {
    const movieMap = new Map(movies.value.map((movie) => [movie.id, movie]));
    return recommendationRows.value.reduce<MovieCard[]>((acc, item) => {
      const movie = movieMap.get(item.movieId);
      if (movie) {
        acc.push({ ...movie, reason: item.reason });
      }
      return acc;
    }, []).slice(0, 5);
  }
  return [...movies.value].sort((a, b) => b.rating - a.rating).slice(0, 5).map((movie) => ({ ...movie, reason: movie.emotionLabel }));
});
const featuredReviews = computed<FeaturedReview[]>(() => {
  if (!reviewRows.value.length) {
    return [
      {
        id: 0,
        title: '等待第一篇影评',
        emotionLabel: '新片场',
        excerpt: '发布并审核通过的影评会出现在这里，成为首页的漂浮影评。',
        likes: 0
      }
    ];
  }
  return reviewRows.value.slice(0, 3).map((review) => ({
    id: review.reviewId,
    title: review.movieTitle || '观影影评',
    emotionLabel: review.spoiler ? '剧透' : '影评',
    excerpt: review.content,
    likes: review.likeCount
  }));
});

function toMovieCard(movie: MovieListItemVO): MovieCard {
  return {
    id: movie.id,
    title: movie.title,
    poster: posterForMovie(movie.id),
    genre: movieGenres(movie),
    year: movieYear(movie),
    rating: movie.score ?? 0,
    emotionLabel: movieEmotionLabel(movie),
    quote: movie.summary || '这部电影还没有简介，等待后台补充。',
    reason: movieEmotionLabel(movie)
  };
}

onMounted(async () => {
  try {
    const [movieRes, recommendationRes] = await Promise.allSettled([
      queryMoviesApi({ pageNo: 1, pageSize: 9, sortBy: 'score' }),
      queryRecommendationsApi()
    ]);
    if (movieRes.status === 'fulfilled' && movieRes.value.data.code === 0 && movieRes.value.data.data) {
      movieRows.value = movieRes.value.data.data.records;
    }
    if (recommendationRes.status === 'fulfilled' && recommendationRes.value.data.code === 0 && recommendationRes.value.data.data) {
      recommendationRows.value = recommendationRes.value.data.data;
    }
    const firstMovie = movieRows.value[0];
    if (firstMovie) {
      const reviewRes = await queryMovieReviewsApi(firstMovie.id, { pageNo: 1, pageSize: 3 });
      if (reviewRes.data.code === 0 && reviewRes.data.data) {
        reviewRows.value = reviewRes.data.data.records;
      }
    }
  } catch (error) {
    console.error(error);
  }
});
</script>

<style scoped>
.dream-home {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.entrance {
  display: grid;
  grid-template-columns: minmax(0, 0.9fr) minmax(340px, 0.72fr);
  align-items: center;
  gap: clamp(28px, 5vw, 64px);
  min-height: min(680px, calc(100vh - 132px));
  padding: clamp(28px, 5vw, 56px);
}

.entrance-copy {
  position: relative;
  z-index: 2;
  max-width: 520px;
  padding-top: 0;
}

.kicker {
  display: inline-flex;
  border: 1px solid rgba(255, 122, 69, 0.18);
  border-radius: 999px;
  padding: 8px 13px;
  color: #9a3412;
  background: rgba(255, 209, 102, 0.34);
  font-size: 13px;
  font-weight: 800;
}

.entrance h1 {
  margin: 22px 0 14px;
  font-size: 108px;
  line-height: 0.9;
  letter-spacing: 0;
  text-shadow: 0 14px 40px rgba(255, 122, 69, 0.16);
}

.entrance p {
  max-width: 520px;
  color: #667085;
  font-size: 18px;
  line-height: 1.9;
}

.dream-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}

.primary-dream,
.ghost-dream,
.text-link {
  border: 0;
  cursor: pointer;
  font-weight: 900;
}

.primary-dream {
  border-radius: 999px;
  padding: 14px 20px;
  color: #fff;
  background: linear-gradient(135deg, var(--dream-coral), var(--dream-pink));
  box-shadow: 0 0 34px color-mix(in srgb, var(--accent) 45%, transparent);
}

.ghost-dream {
  border: 1px solid rgba(47,128,237,0.2);
  border-radius: 999px;
  padding: 14px 20px;
  color: var(--dream-blue);
  background: #fff;
}

.hero-showcase {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.mood-board {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.mood-chip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 74px;
  border: 1px solid color-mix(in srgb, var(--chip) 24%, transparent);
  border-radius: 16px;
  padding: 14px 16px;
  color: var(--dream-text);
  background: linear-gradient(135deg, #fff, color-mix(in srgb, var(--chip) 12%, #fff));
  cursor: pointer;
  box-shadow: 0 12px 28px rgba(36, 48, 71, 0.06);
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.mood-chip.active {
  border-color: color-mix(in srgb, var(--chip) 62%, #fff);
  box-shadow: 0 16px 34px color-mix(in srgb, var(--chip) 20%, transparent);
  transform: translateY(-2px);
}

.mood-chip span {
  font-size: 17px;
  font-weight: 900;
}

.mood-chip em {
  color: color-mix(in srgb, var(--chip) 82%, #243047);
  font-style: normal;
  font-size: 13px;
  font-weight: 900;
}

.now-showing {
  position: relative;
  z-index: 4;
  display: grid;
  grid-template-columns: 96px minmax(0, 1fr);
  gap: 16px;
  width: 100%;
  padding: 18px;
  transition: transform 0.25s ease;
}

.now-showing:hover {
  transform: translateY(-8px) rotate(-1deg);
}

.ticket-label {
  position: absolute;
  top: -13px;
  left: 22px;
  border-radius: 999px;
  padding: 5px 10px;
  color: #090814;
  background: var(--dream-gold);
  font-size: 12px;
  font-weight: 900;
}

.now-showing img {
  width: 96px;
  height: 126px;
  border-radius: 10px;
  object-fit: cover;
}

.now-showing strong {
  display: block;
  font-size: 22px;
}

.now-showing p {
  margin: 8px 0;
  color: rgba(49, 37, 19, 0.72);
  line-height: 1.5;
}

.now-showing em {
  color: #7c2d12;
  font-style: normal;
  font-weight: 800;
}

.note-field {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.paper-note {
  --r: 0deg;
  min-height: 250px;
  border-radius: 18px;
  padding: 24px;
  color: var(--paper-ink);
  background:
    linear-gradient(90deg, rgba(49,37,19,0.08) 1px, transparent 1px),
    linear-gradient(var(--paper), #fff1bd);
  background-size: 26px 26px, auto;
  box-shadow: 0 18px 45px rgba(0, 0, 0, 0.24);
  transform: rotate(var(--r));
  transition: transform 0.25s ease;
}

.paper-note:hover {
  transform: rotate(0deg) translateY(-8px);
}

.paper-note span {
  color: #7c2d12;
  font-weight: 900;
}

.paper-note h3 {
  margin: 14px 0 10px;
  font-size: 22px;
}

.paper-note p {
  line-height: 1.8;
}

.paper-note strong {
  color: #854d0e;
}

.text-link {
  color: var(--dream-blue);
  background: transparent;
}

.room-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.room-card {
  position: relative;
  min-height: 360px;
  overflow: hidden;
  border: 1px solid rgba(255,255,255,0.14);
  border-radius: 24px;
  background: #11172b;
  transform-style: preserve-3d;
  transition: transform 0.25s ease, border-color 0.25s ease;
}

.room-card:hover {
  border-color: rgba(255,255,255,0.42);
  transform: translateY(-8px) rotateX(2deg);
}

.room-card img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0.78;
}

.room-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 12%, rgba(9,8,20,0.34), rgba(9,8,20,0.94));
}

.room-info {
  position: absolute;
  inset: auto 18px 18px;
}

.room-info span {
  color: #cffafe;
  font-weight: 900;
}

.room-info h3 {
  margin: 10px 0 8px;
  font-size: 26px;
}

.room-info p {
  color: rgba(248,251,255,0.72);
}

.private-list {
  display: grid;
  grid-template-columns: 0.8fr 1.2fr;
  gap: 24px;
  padding: 28px;
}

.private-list h2 {
  margin: 14px 0 0;
  font-size: 28px;
}

.reel-track {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-content: center;
}

.reel-track span {
  border: 1px dashed rgba(253, 230, 138, 0.5);
  border-radius: 999px;
  padding: 10px 14px;
  color: #fef3c7;
  background: rgba(253, 230, 138, 0.08);
}

@media (max-width: 980px) {
  .entrance {
    grid-template-columns: 1fr;
  }

  .note-field,
  .room-grid,
  .private-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 620px) {
  .entrance {
    min-height: auto;
    padding: 24px;
  }

  .entrance h1 {
    font-size: 58px;
  }

  .mood-board {
    grid-template-columns: repeat(2, 1fr);
  }

  .now-showing {
    grid-template-columns: 72px 1fr;
    width: 100%;
  }

  .now-showing img {
    width: 72px;
    height: 98px;
  }
}
</style>
