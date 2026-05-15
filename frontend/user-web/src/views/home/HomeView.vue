<template>
  <div class="home page-shell">
    <section class="hero dream-panel">
      <div class="hero-copy">
        <span class="kicker">DOU REVIEW</span>
        <h1>为今晚找到一部真正合适的电影</h1>
        <p>把电影、影评、推荐和 AI 选片放在同一个清晰入口里，少一点噪声，多一点判断。</p>
        <div class="hero-actions">
          <button class="primary-dream" @click="$router.push('/search')">开始探索</button>
          <button class="ghost-dream" @click="$router.push('/reviews/new')">写影评</button>
        </div>
      </div>

      <div class="ai-advisor">
        <div class="advisor-head">
          <div>
            <span>AI CURATOR</span>
            <h2>告诉我你想看什么</h2>
          </div>
          <em>{{ adviceResult?.aiAvailable ? adviceResult.model : '可降级运行' }}</em>
        </div>
        <div class="advisor-form">
          <el-input v-model="advisorForm.mood" placeholder="今天的心情或观影状态" />
          <el-select v-model="advisorForm.genres" multiple collapse-tags collapse-tags-tooltip placeholder="偏好类型">
            <el-option v-for="item in genreOptions" :key="item" :label="item" :value="item" />
          </el-select>
          <el-input v-model="advisorForm.keywords" placeholder="关键词，例如：反转、亲情、冷门" />
          <el-button type="primary" :loading="adviceLoading" @click="askAdvice">生成推荐</el-button>
        </div>
        <div v-if="adviceResult" class="advisor-result">
          <p>{{ adviceResult.summary }}</p>
          <RouterLink
            v-for="item in adviceResult.recommendations"
            :key="`${item.movieId}-${item.title}`"
            :to="item.movieId ? `/movies/${item.movieId}` : '/movies'"
          >
            <strong>{{ item.title }}</strong>
            <span>{{ item.reason }}</span>
          </RouterLink>
        </div>
      </div>
    </section>

    <section class="editorial-grid">
      <RouterLink :to="`/movies/${featuredMovie.id}`" class="feature-card dream-panel">
        <img :src="featuredMovie.poster" :alt="featuredMovie.title" />
        <div>
          <span class="kicker">FEATURED</span>
          <h2>{{ featuredMovie.title }}</h2>
          <p>{{ featuredMovie.quote }}</p>
          <strong>{{ featuredMovie.genre.join(' / ') }} · ★ {{ featuredMovie.rating }}</strong>
        </div>
      </RouterLink>

      <div class="ranking-card dream-panel">
        <div class="section-title compact">
          <div>
            <h2>个性推荐</h2>
            <p>基于评分、热度和互动反馈生成</p>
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
          <p>以内容质量优先展示，不再堆砌无意义装饰。</p>
        </div>
        <button class="text-link" @click="$router.push('/movies')">查看全部</button>
      </div>
      <div class="movie-grid">
        <RouterLink v-for="movie in visibleMovies" :key="movie.id" :to="`/movies/${movie.id}`" class="movie-card">
          <img :src="movie.poster" :alt="movie.title" />
          <div>
            <span>{{ movie.genre.join(' / ') }}</span>
            <h3>{{ movie.title }}</h3>
            <p>{{ movie.quote }}</p>
          </div>
        </RouterLink>
      </div>
    </section>

    <section>
      <div class="section-title">
        <div>
          <h2>新鲜影评</h2>
          <p>让用户先看到观点和判断，而不是被页面装饰打断。</p>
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
import { computed, onMounted, reactive, ref } from 'vue';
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

const movieRows = ref<MovieListItemVO[]>([]);
const reviewRows = ref<ReviewListItemVO[]>([]);
const recommendationRows = ref<RecommendationVO[]>([]);
const adviceLoading = ref(false);
const adviceResult = ref<MovieAdviceVO | null>(null);
const genreOptions = ['剧情', '科幻', '悬疑', '动画', '爱情', '音乐', '家庭'];
const advisorForm = reactive({
  mood: '想看一部有余味但不沉重的电影',
  genres: ['剧情'],
  keywords: ''
});

const movies = computed<MovieCard[]>(() => (movieRows.value.length ? movieRows.value : [fallbackMovie]).map(toMovieCard));
const visibleMovies = computed(() => movies.value.slice(0, 6));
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
    poster: posterForMovie(movie.id),
    genre: movieGenres(movie),
    year: movieYear(movie),
    rating: movie.score ?? 0,
    emotionLabel: movieEmotionLabel(movie),
    quote: movie.summary || '这部电影还没有简介，等待后台补充。',
    reason: movieEmotionLabel(movie)
  };
}

const askAdvice = async () => {
  adviceLoading.value = true;
  try {
    const { data } = await movieAdviceApi({
      mood: advisorForm.mood,
      genres: advisorForm.genres,
      keywords: advisorForm.keywords,
      durationPreference: '两小时左右',
      audience: '个人观看'
    });
    adviceResult.value = data.data;
    if (!data.data.aiAvailable) {
      ElMessage.warning('AI 暂不可用，已使用站内数据生成备选推荐');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('AI 选片暂时不可用');
  } finally {
    adviceLoading.value = false;
  }
};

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
.home {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 440px;
  gap: 48px;
  min-height: 520px;
  padding: clamp(28px, 6vw, 64px);
  align-items: center;
}

.hero-copy h1 {
  max-width: 720px;
  margin: 20px 0 18px;
  font-size: 76px;
  line-height: 1.02;
}

.hero-copy p {
  max-width: 560px;
  font-size: 18px;
  line-height: 1.9;
}

.hero-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 28px;
}

.ai-advisor {
  border: 1px solid rgba(18, 20, 23, 0.14);
  border-radius: 14px;
  padding: 22px;
  background: #f8f6f0;
}

.advisor-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.advisor-head span {
  color: var(--dr-accent-deep);
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.12em;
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

.advisor-form {
  display: grid;
  gap: 10px;
}

.advisor-result {
  display: grid;
  gap: 10px;
  margin-top: 16px;
}

.advisor-result p {
  margin: 0;
  color: var(--dr-muted);
  line-height: 1.7;
}

.advisor-result a {
  display: grid;
  gap: 4px;
  border-top: 1px solid var(--dr-line);
  padding-top: 10px;
}

.advisor-result span {
  color: var(--dr-muted);
  line-height: 1.6;
}

.editorial-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(320px, 0.65fr);
  gap: 20px;
}

.feature-card {
  display: grid;
  grid-template-columns: 260px minmax(0, 1fr);
  gap: 28px;
  padding: 22px;
  align-items: center;
}

.feature-card img {
  width: 100%;
  aspect-ratio: 3 / 4;
  border-radius: 12px;
  object-fit: cover;
}

.feature-card h2 {
  margin: 16px 0 10px;
  font-size: 42px;
}

.feature-card p {
  line-height: 1.8;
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

.rank-row span {
  color: var(--dr-accent-deep);
  font-weight: 900;
}

.rank-row p {
  margin: 4px 0 0;
}

.movie-grid,
.review-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.movie-card,
.review-note {
  border: 1px solid var(--dr-line);
  border-radius: 14px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 16px 42px rgba(15, 17, 21, 0.07);
}

.movie-card img {
  width: 100%;
  height: 260px;
  object-fit: cover;
}

.movie-card div,
.review-note {
  padding: 18px;
}

.movie-card span,
.review-note span {
  color: var(--dr-accent-deep);
  font-size: 12px;
  font-weight: 900;
}

.movie-card h3,
.review-note h3 {
  margin: 10px 0;
  font-size: 22px;
}

.movie-card p,
.review-note p {
  line-height: 1.7;
}

.review-note strong {
  display: block;
  margin-top: 14px;
}

@media (max-width: 980px) {
  .hero,
  .editorial-grid,
  .feature-card {
    grid-template-columns: 1fr;
  }

  .movie-grid,
  .review-grid {
    grid-template-columns: 1fr;
  }

  .hero-copy h1 {
    font-size: 46px;
  }
}
</style>
