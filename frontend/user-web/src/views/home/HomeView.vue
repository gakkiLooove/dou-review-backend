<template>
  <div class="home page-shell">
    <section class="hero dream-panel">
      <div class="hero-copy">
        <span class="kicker">DOU REVIEW</span>
        <h1>今晚看什么，先从一部好电影开始</h1>
        <p>浏览高分电影、读真实影评，也可以用一句话让 AI 给出观影建议。</p>
        <div class="hero-actions">
          <button class="primary-dream" @click="$router.push('/movies')">浏览电影</button>
          <button class="ghost-dream" @click="$router.push('/search')">搜索与 AI 选片</button>
        </div>
      </div>

      <div class="ai-advisor">
        <div class="advisor-head">
          <div>
            <span>AI 选片</span>
            <h2>一句话说出想看的感觉</h2>
          </div>
          <em v-if="adviceResult">{{ adviceResult.aiAvailable ? '智能生成' : '站内推荐' }}</em>
        </div>
        <div class="advisor-form">
          <el-input
            v-model="advisorMood"
            type="textarea"
            :rows="3"
            resize="none"
            placeholder="比如：想看一部轻松、有反转、适合周末晚上看的电影"
          />
          <div class="advisor-actions">
            <el-button type="primary" :loading="adviceLoading" @click="askAdvice">生成推荐</el-button>
            <button type="button" class="plain-link" @click="$router.push('/search')">更多条件</button>
          </div>
        </div>
        <div v-if="adviceResult" class="advisor-result">
          <p>{{ adviceResult.summary }}</p>
          <RouterLink
            v-for="item in adviceResult.recommendations.slice(0, 3)"
            :key="`${item.movieId}-${item.title}`"
            :to="item.movieId ? `/movies/${item.movieId}` : `/movies`"
          >
            <strong>{{ item.title }}</strong>
            <span>{{ item.reason }}</span>
          </RouterLink>
        </div>
      </div>
    </section>

    <section class="editorial-grid">
      <RouterLink :to="`/movies/${featuredMovie.id}`" class="feature-card dream-panel">
        <div class="poster-frame feature-poster">
          <img :src="featuredMovie.poster" :alt="featuredMovie.title" />
        </div>
        <div class="feature-copy">
          <span class="kicker">精选电影</span>
          <h2>{{ featuredMovie.title }}</h2>
          <p>{{ featuredMovie.quote }}</p>
          <div class="movie-meta">
            <span>{{ featuredMovie.year }}</span>
            <span>★ {{ featuredMovie.rating.toFixed(1) }}</span>
            <span>{{ featuredMovie.genre.join(' / ') }}</span>
          </div>
        </div>
      </RouterLink>

      <div class="ranking-card dream-panel">
        <div class="section-title compact">
          <div>
            <h2>值得优先看的电影</h2>
            <p>结合评分和站内互动整理。</p>
          </div>
        </div>
        <RouterLink v-for="movie in rankedMovies" :key="movie.id" :to="`/movies/${movie.id}`" class="rank-row">
          <span>{{ movie.rating.toFixed(1) }}</span>
          <div>
            <strong>{{ movie.title }}</strong>
            <p>{{ movie.reason }}</p>
          </div>
        </RouterLink>
      </div>
    </section>

    <section>
      <div class="section-title">
        <div>
          <h2>热门电影</h2>
          <p>用完整海报和关键信息快速浏览。</p>
        </div>
        <button class="text-link" @click="$router.push('/movies')">查看全部</button>
      </div>
      <div class="movie-grid">
        <RouterLink v-for="movie in visibleMovies" :key="movie.id" :to="`/movies/${movie.id}`" class="movie-card">
          <div class="poster-frame">
            <img :src="movie.poster" :alt="movie.title" />
            <span class="score-badge">★ {{ movie.rating.toFixed(1) }}</span>
          </div>
          <div class="movie-card-body">
            <h3>{{ movie.title }}</h3>
            <div class="movie-meta compact-meta">
              <span>{{ movie.year }}</span>
              <span>{{ movie.genre.slice(0, 2).join(' / ') }}</span>
            </div>
            <p>{{ movie.quote }}</p>
          </div>
        </RouterLink>
      </div>
    </section>

    <section>
      <div class="section-title">
        <div>
          <h2>新鲜影评</h2>
          <p>先看观点，再决定是否深入详情。</p>
        </div>
      </div>
      <div class="review-grid">
        <article v-for="review in featuredReviews" :key="review.id" class="review-note dream-panel">
          <span>{{ review.emotionLabel }}</span>
          <h3>{{ review.title }}</h3>
          <p>{{ review.excerpt }}</p>
          <strong>{{ review.likes }} 次共鸣</strong>
        </article>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { ElMessage } from 'element-plus';
import { queryMoviesApi, queryMovieReviewsApi } from '@/api/modules/movie';
import { queryRecommendationsApi } from '@/api/modules/recommendation';
import { movieAdviceApi } from '@/api/modules/ai';
import type { MovieAdviceVO, MovieListItemVO, RecommendationVO, ReviewListItemVO } from '@/api/types';
import { fallbackMovie, movieEmotionLabel, movieGenres, movieYear, posterForMovie } from '@/utils/moviePresentation';

interface MovieCard {
  id: number;
  title: string;
  poster: string;
  genre: string[];
  year: string;
  rating: number;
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

const movieRows = ref<MovieListItemVO[]>([]);
const reviewRows = ref<ReviewListItemVO[]>([]);
const recommendationRows = ref<RecommendationVO[]>([]);
const adviceLoading = ref(false);
const adviceResult = ref<MovieAdviceVO | null>(null);
const advisorMood = ref('想看一部有余味但不沉重的电影');

const movies = computed<MovieCard[]>(() => (movieRows.value.length ? movieRows.value : [fallbackMovie]).map(toMovieCard));
const visibleMovies = computed(() => movies.value.slice(0, 8));
const featuredMovie = computed(() => movies.value[0] ?? toMovieCard(fallbackMovie));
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
  return [...movies.value].sort((a, b) => b.rating - a.rating).slice(0, 5);
});
const featuredReviews = computed<FeaturedReview[]>(() => {
  if (!reviewRows.value.length) {
    return [
      {
        id: 0,
        title: '等待第一篇影评',
        emotionLabel: '影评',
        excerpt: '发布并审核通过的影评会出现在这里。',
        likes: 0
      }
    ];
  }
  return reviewRows.value.slice(0, 3).map((review) => ({
    id: review.reviewId,
    title: review.movieTitle || '观影影评',
    emotionLabel: review.spoiler ? '剧透' : '观点',
    excerpt: review.content,
    likes: review.likeCount
  }));
});

function toMovieCard(movie: MovieListItemVO): MovieCard {
  return {
    id: movie.id,
    title: movie.title,
    poster: posterForMovie(movie),
    genre: movieGenres(movie),
    year: movieYear(movie),
    rating: movie.score ?? 0,
    quote: movie.summary || '这部电影还没有简介。',
    reason: movieEmotionLabel(movie)
  };
}

const askAdvice = async () => {
  if (!advisorMood.value.trim()) {
    ElMessage.warning('先写一句想看的感觉');
    return;
  }
  adviceLoading.value = true;
  try {
    const { data } = await movieAdviceApi({
      mood: advisorMood.value.trim(),
      durationPreference: '两小时左右',
      audience: '个人观看'
    });
    if (data.code !== 0 || !data.data) {
      ElMessage.error(data.message || '智能选片生成失败');
      return;
    }
    adviceResult.value = data.data;
    if (!data.data.aiAvailable) {
      ElMessage.warning('智能生成响应较慢，已展示站内推荐');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('智能选片响应较慢，请稍后再试');
  } finally {
    adviceLoading.value = false;
  }
};

onMounted(async () => {
  try {
    const [movieRes, recommendationRes] = await Promise.allSettled([
      queryMoviesApi({ pageNo: 1, pageSize: 12, sortBy: 'score' }),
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
.home {
  display: flex;
  flex-direction: column;
  gap: 26px;
}

.hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 400px;
  gap: 42px;
  min-height: 460px;
  padding: 48px;
  align-items: center;
}

.hero-copy h1 {
  max-width: 720px;
  margin: 20px 0 18px;
  font-size: 58px;
  line-height: 1.05;
}

.hero-copy p {
  max-width: 560px;
  font-size: 18px;
  line-height: 1.8;
}

.hero-actions,
.advisor-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.hero-actions {
  margin-top: 28px;
}

.ai-advisor {
  border: 1px solid rgba(18, 20, 23, 0.12);
  border-radius: 14px;
  padding: 22px;
  background: #fff;
  box-shadow: 0 18px 44px rgba(15, 17, 21, 0.08);
}

.advisor-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.advisor-head span,
.movie-card-body span,
.review-note span {
  color: var(--dr-accent-deep);
  font-size: 12px;
  font-weight: 900;
}

.advisor-head h2 {
  margin: 6px 0 0;
  font-size: 24px;
}

.advisor-head em {
  color: var(--dr-muted);
  font-style: normal;
  font-size: 12px;
}

.advisor-form,
.advisor-result {
  display: grid;
  gap: 12px;
}

.advisor-result {
  margin-top: 16px;
}

.advisor-result p,
.advisor-result span {
  margin: 0;
  color: var(--dr-muted);
  line-height: 1.6;
}

.advisor-result a {
  display: grid;
  gap: 4px;
  border-top: 1px solid var(--dr-line);
  padding-top: 10px;
}

.plain-link {
  border: 0;
  padding: 0;
  color: var(--dr-accent-deep);
  background: transparent;
  cursor: pointer;
  font-weight: 900;
}

.editorial-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.28fr) minmax(320px, 0.72fr);
  gap: 20px;
}

.feature-card {
  display: grid;
  grid-template-columns: 230px minmax(0, 1fr);
  gap: 28px;
  padding: 22px;
  align-items: center;
}

.poster-frame {
  position: relative;
  overflow: hidden;
  border: 1px solid var(--dr-line);
  border-radius: 10px;
  aspect-ratio: 2 / 3;
  background: #ece8df;
}

.poster-frame img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.feature-poster {
  width: 100%;
}

.feature-copy h2 {
  margin: 16px 0 10px;
  font-size: 38px;
  line-height: 1.15;
}

.feature-copy p,
.movie-card-body p,
.review-note p {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  margin: 0;
  color: var(--dr-muted);
  line-height: 1.7;
}

.feature-copy p {
  -webkit-line-clamp: 3;
}

.movie-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
}

.movie-meta span {
  border: 1px solid var(--dr-line);
  border-radius: 999px;
  padding: 6px 10px;
  color: var(--dr-text);
  background: #fff;
  font-size: 12px;
  font-weight: 900;
}

.ranking-card {
  padding: 22px;
}

.compact {
  margin-top: 0;
}

.rank-row {
  display: grid;
  grid-template-columns: 44px minmax(0, 1fr);
  gap: 12px;
  border-top: 1px solid var(--dr-line);
  padding: 14px 0;
}

.rank-row > span {
  color: var(--dr-accent-deep);
  font-weight: 900;
}

.rank-row p {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  margin: 4px 0 0;
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.review-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.movie-card,
.review-note {
  border: 1px solid var(--dr-line);
  border-radius: 12px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 16px 42px rgba(15, 17, 21, 0.07);
}

.movie-card {
  display: grid;
  grid-template-rows: auto 1fr;
  min-height: 100%;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.movie-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 20px 46px rgba(15, 17, 21, 0.12);
}

.score-badge {
  position: absolute;
  right: 10px;
  top: 10px;
  border-radius: 999px;
  padding: 5px 9px;
  color: #fff;
  background: rgba(15, 17, 21, 0.86);
  font-size: 12px;
  font-weight: 900;
}

.movie-card-body,
.review-note {
  padding: 16px;
}

.movie-card h3,
.review-note h3 {
  margin: 0 0 10px;
  font-size: 20px;
  line-height: 1.25;
}

.compact-meta {
  margin: 0 0 12px;
}

.movie-card-body p {
  -webkit-line-clamp: 2;
}

.review-note p {
  -webkit-line-clamp: 3;
}

.review-note strong {
  display: block;
  margin-top: 14px;
}

@media (max-width: 1040px) {
  .hero,
  .editorial-grid,
  .feature-card {
    grid-template-columns: 1fr;
  }

  .movie-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .review-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .hero {
    padding: 26px;
  }

  .hero-copy h1 {
    font-size: 38px;
  }

  .movie-grid {
    grid-template-columns: 1fr;
  }
}
</style>
