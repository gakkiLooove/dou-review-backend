<template>
  <div class="movie-detail page-shell">
    <PageBackButton label="返回电影列表" fallback="/movies" />

    <section class="movie-hero dream-panel" :style="heroStyle">
      <div class="poster-panel">
        <img :src="movie.poster" :alt="movie.title" />
      </div>

      <div class="hero-main">
        <div class="meta-line">
          <span>{{ movie.year }}</span>
          <span>{{ movie.duration }}</span>
          <span>{{ movie.genres.join(' / ') }}</span>
        </div>
        <h1>{{ movie.title }}</h1>
        <p v-if="movie.originalTitle" class="original-title">{{ movie.originalTitle }}</p>

        <div class="score-strip">
          <div>
            <strong>{{ movie.rating.toFixed(1) }}</strong>
            <span>电影评分</span>
          </div>
          <div>
            <strong>{{ movie.voteCountText }}</strong>
            <span>评价人数</span>
          </div>
          <div>
            <strong>{{ movie.heatText }}</strong>
            <span>站内互动</span>
          </div>
        </div>

        <p class="synopsis">{{ movie.synopsis }}</p>

        <dl class="credit-grid">
          <div>
            <dt>导演</dt>
            <dd>{{ movie.directorText }}</dd>
          </div>
          <div>
            <dt>主演</dt>
            <dd>{{ movie.actorText }}</dd>
          </div>
          <div>
            <dt>来源</dt>
            <dd>
              <a v-if="movie.sourceUrl" :href="movie.sourceUrl" target="_blank" rel="noreferrer">{{ movie.sourceLabel }}</a>
              <span v-else>{{ movie.sourceLabel }}</span>
            </dd>
          </div>
        </dl>

        <div class="actions">
          <button class="primary-dream" @click="$router.push(`/reviews/new?movieId=${movie.id}`)">写影评</button>
          <button class="ghost-dream" @click="saveMovie">加入我的片单</button>
          <button class="ghost-dream" @click="scrollToReviews">查看影评</button>
        </div>
      </div>
    </section>

    <section class="people-section dream-panel">
      <div class="section-title compact">
        <div>
          <h2>主要演员</h2>
          <p>{{ movie.actors.length ? '来自电影资料的主演信息。' : '后台补充演员后会显示在这里。' }}</p>
        </div>
      </div>
      <div v-if="movie.actors.length" class="people-grid">
        <span v-for="actor in movie.actors.slice(0, 12)" :key="actor">{{ actor }}</span>
      </div>
      <el-empty v-else description="暂无演员资料" />
    </section>

    <section class="overview-grid">
      <div class="dream-panel overview-card">
        <div class="section-title compact">
          <div>
            <h2>口碑概览</h2>
            <p>基于站内已通过影评统计。</p>
          </div>
        </div>
        <div class="chart-box">
          <BaseChart :option="ratingOption" />
        </div>
      </div>

      <div class="dream-panel ai-reading">
        <div class="section-title compact">
          <div>
            <h2>AI 影片解读</h2>
            <p>{{ aiStatusText }}</p>
          </div>
        </div>
        <div class="insight-actions">
          <el-radio-group v-model="insightFocus" size="small">
            <el-radio-button label="观影角度" />
            <el-radio-button label="写影评切入" />
            <el-radio-button label="无剧透提示" />
          </el-radio-group>
          <el-button type="primary" :loading="aiLoading" @click="loadAiInsight">生成解读</el-button>
        </div>
        <div v-if="aiInsight" class="insight-content">
          <span>{{ aiInsight.aiAvailable ? '智能生成' : '站内解读' }}</span>
          <p>{{ aiInsight.summary }}</p>
          <div class="insight-list">
            <strong>影评切入</strong>
            <ol>
              <li v-for="item in aiInsight.reviewAngles" :key="item">{{ item }}</li>
            </ol>
          </div>
          <div v-if="aiInsight.watchTips.length" class="tip-row">
            <span v-for="item in aiInsight.watchTips" :key="item">{{ item }}</span>
          </div>
        </div>
        <div v-else class="insight-empty">
          <strong>需要时再生成</strong>
          <p>电影资料、影评和推荐可以直接浏览，AI 只作为补充参考。</p>
        </div>
      </div>
    </section>

    <section ref="reviewSectionRef" class="review-section">
      <div class="section-title">
        <div>
          <h2>影评精选</h2>
          <p>按影评内容和互动数据展示。</p>
        </div>
      </div>
      <div v-if="movieReviews.length" class="review-list">
        <article v-for="review in movieReviews" :key="review.id" class="review-item dream-panel">
          <button type="button" class="review-main" @click="openReview(review.id)">
            <div class="review-head">
              <strong>{{ review.author }}</strong>
              <span>★ {{ review.rating }}</span>
              <em v-if="review.spoiler">含剧透</em>
            </div>
            <h3>{{ review.title }}</h3>
            <p>{{ review.spoiler ? review.excerpt : review.content }}</p>
          </button>
          <footer class="review-actions">
            <button type="button" :disabled="isReviewBusy(review.id)" @click="likeReview(review.source)">
              {{ isRememberedInteraction(review.id, 'like') ? '取消点赞' : '点赞' }} {{ review.likes }}
            </button>
            <button type="button" :disabled="isReviewBusy(review.id)" @click="favoriteReview(review.source)">
              {{ isRememberedInteraction(review.id, 'favorite') ? '取消收藏' : '收藏' }} {{ review.favorites }}
            </button>
            <button type="button" @click="openReview(review.id)">评论 {{ review.comments }}</button>
            <button v-if="!isOwnReview(review.userId)" type="button" class="danger" @click="openReport(review.source)">举报</button>
            <span v-else class="own-review">我的影评</span>
          </footer>
        </article>
      </div>
      <el-empty v-else description="暂无已通过影评" />
    </section>

    <section class="related-section dream-panel">
      <div class="section-title compact">
        <div>
          <h2>相似推荐</h2>
          <p>继续浏览评分较高的电影。</p>
        </div>
      </div>
      <div class="related-grid">
        <RouterLink v-for="item in relatedMovies" :key="item.id" :to="`/movies/${item.id}`" class="related-card">
          <div class="related-poster">
            <img :src="item.poster" :alt="item.title" />
          </div>
          <strong>{{ item.title }}</strong>
          <span>★ {{ item.rating.toFixed(1) }} · {{ item.emotionLabel }}</span>
        </RouterLink>
      </div>
    </section>

    <el-dialog v-model="reportVisible" title="举报影评" width="420px">
      <el-input v-model="reportReason" type="textarea" :rows="4" placeholder="请说明举报原因" />
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="danger" :loading="reportSubmitting" @click="submitReport">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import BaseChart from '@/components/BaseChart.vue';
import PageBackButton from '@/components/PageBackButton.vue';
import { queryMoviesApi, getMovieDetailApi, queryMovieReviewsApi } from '@/api/modules/movie';
import { movieInsightApi } from '@/api/modules/ai';
import { favoriteReviewApi, likeReviewApi, unfavoriteReviewApi, unlikeReviewApi } from '@/api/modules/interaction';
import { createReportApi } from '@/api/modules/report';
import type { MovieDetailVO, MovieInsightVO, MovieListItemVO, ReviewListItemVO } from '@/api/types';
import { fallbackMovie, movieEmotionLabel, movieGenres, movieYear, posterForMovie } from '@/utils/moviePresentation';
import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const movieDetail = ref<MovieDetailVO | null>(null);
const reviewRows = ref<ReviewListItemVO[]>([]);
const relatedRows = ref<MovieListItemVO[]>([]);
const reviewSectionRef = ref<HTMLElement>();
const aiLoading = ref(false);
const aiInsight = ref<MovieInsightVO | null>(null);
const insightFocus = ref('观影角度');
const busyReviewIds = ref<Set<number>>(new Set());
const reportVisible = ref(false);
const reportReason = ref('');
const reportTarget = ref<ReviewListItemVO | null>(null);
const reportSubmitting = ref(false);
const interactionRows = ref<Array<{ reviewId: number; action: 'like' | 'favorite' }>>([]);
const INTERACTIONS_KEY = 'dou-review-user-interactions';

const movie = computed(() => {
  const source = movieDetail.value;
  const base = source ?? fallbackMovie;
  const actors = source?.actors?.filter(Boolean) ?? [];
  const directors = source?.directors?.filter(Boolean) ?? [];
  const heat = reviewRows.value.reduce((sum, item) => sum + item.likeCount + item.favoriteCount + item.commentCount, 0);
  const sourceLabel = base.sourceProvider
    ? `${base.sourceProvider}${base.sourceRank ? ` Top #${base.sourceRank}` : ''}`
    : '站内资料';
  return {
    id: base.id,
    title: base.title,
    poster: posterForMovie(base),
    backdrop: base.backdropUrl || posterForMovie(base),
    originalTitle: base.originalTitle,
    genres: movieGenres(base),
    directors,
    actors,
    directorText: directors.length ? directors.join(' / ') : '暂无导演资料',
    actorText: actors.length ? actors.slice(0, 6).join(' / ') : '暂无主演资料',
    synopsis: base.summary || '暂无剧情简介。',
    rating: base.score ?? 0,
    voteCountText: formatCompactNumber(base.voteCount),
    heatText: formatCompactNumber(heat),
    year: movieYear(base),
    duration: formatDuration(base.durationMinutes),
    sourceUrl: base.sourceUrl,
    sourceLabel
  };
});
const heroStyle = computed(() => ({
  backgroundImage: `linear-gradient(90deg, rgba(15,17,21,0.98), rgba(15,17,21,0.9)), url("${movie.value.backdrop}")`
}));
const aiStatusText = computed(() => {
  if (aiLoading.value) return '正在生成解读，普通浏览不受影响。';
  if (aiInsight.value) return aiInsight.value.aiAvailable ? '已生成影片解读。' : '当前展示站内资料整理的解读。';
  return '需要写影评或选片角度时再生成。';
});
const movieReviews = computed(() => reviewRows.value.map((review) => ({
  id: review.reviewId,
  userId: review.userId,
  author: review.nickname || '匿名观众',
  title: review.movieTitle || movie.value.title,
  rating: review.rating,
  spoiler: review.spoiler,
  excerpt: review.content.slice(0, 96),
  content: review.content,
  likes: review.likeCount,
  favorites: review.favoriteCount,
  comments: review.commentCount,
  source: review
})));
const relatedMovies = computed(() => relatedRows.value
  .filter((item) => item.id !== movie.value.id)
  .slice(0, 6)
  .map((item) => ({
    id: item.id,
    title: item.title,
    poster: posterForMovie(item),
    emotionLabel: movieEmotionLabel(item),
    rating: item.score ?? 0
  })));
const ratingDistribution = computed(() => {
  const buckets = [
    { name: '10分', value: reviewRows.value.filter((item) => item.rating === 10).length },
    { name: '8-9分', value: reviewRows.value.filter((item) => item.rating >= 8 && item.rating < 10).length },
    { name: '6-7分', value: reviewRows.value.filter((item) => item.rating >= 6 && item.rating < 8).length },
    { name: '6分以下', value: reviewRows.value.filter((item) => item.rating < 6).length }
  ];
  return buckets.map((item) => ({ ...item, value: item.value || 0 }));
});

const ratingOption = computed<Record<string, unknown>>(() => ({
  color: ['#0f1115'],
  tooltip: { trigger: 'axis' },
  grid: { left: 36, right: 12, top: 24, bottom: 28 },
  xAxis: { type: 'category', data: ratingDistribution.value.map((item) => item.name), axisLabel: { color: '#667085' } },
  yAxis: { type: 'value', axisLabel: { color: '#667085' }, splitLine: { lineStyle: { color: 'rgba(36,48,71,0.08)' } } },
  series: [{ type: 'bar', data: ratingDistribution.value.map((item) => item.value), barWidth: 28, itemStyle: { borderRadius: 6 } }]
}));

function formatDuration(value?: number | null): string {
  return value ? `${value} 分钟` : '片长未知';
}

function formatCompactNumber(value?: number | null): string {
  if (!value) return '暂无';
  if (value >= 10000) return `${(value / 10000).toFixed(1)}万`;
  return value.toLocaleString();
}

const loadDetail = async (resetAi = true) => {
  const movieId = String(route.params.id ?? 1);
  if (resetAi) {
    aiInsight.value = null;
  }
  try {
    const [detailRes, reviewRes, relatedRes] = await Promise.all([
      getMovieDetailApi(movieId),
      queryMovieReviewsApi(movieId, { pageNo: 1, pageSize: 12 }),
      queryMoviesApi({ pageNo: 1, pageSize: 10, sortBy: 'score' })
    ]);
    movieDetail.value = detailRes.data.code === 0 ? detailRes.data.data : null;
    reviewRows.value = reviewRes.data.code === 0 && reviewRes.data.data ? reviewRes.data.data.records : [];
    relatedRows.value = relatedRes.data.code === 0 && relatedRes.data.data ? relatedRes.data.data.records : [];
  } catch (error) {
    console.error(error);
    movieDetail.value = null;
    reviewRows.value = [];
    ElMessage.error('电影详情加载失败');
  }
};

const saveMovie = () => {
  const key = 'dou-review-saved-movies';
  const current = {
    id: movie.value.id,
    title: movie.value.title,
    poster: movie.value.poster,
    savedAt: new Date().toISOString()
  };
  try {
    const rows = JSON.parse(localStorage.getItem(key) || '[]') as Array<{ id: number }>;
    localStorage.setItem(key, JSON.stringify([current, ...rows.filter((item) => item.id !== current.id)].slice(0, 12)));
    ElMessage.success('已加入我的片单，可点击顶部“我的片单”查看');
  } catch {
    ElMessage.error('片单保存失败');
  }
};

const scrollToReviews = () => {
  reviewSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
};

const openReview = async (reviewId: number) => {
  await router.push(`/reviews/${reviewId}`);
};

const isOwnReview = (userId?: number) => authStore.userInfo?.userId === userId;

const isReviewBusy = (reviewId: number) => busyReviewIds.value.has(reviewId);

const setReviewBusy = (reviewId: number, busy: boolean) => {
  const next = new Set(busyReviewIds.value);
  if (busy) {
    next.add(reviewId);
  } else {
    next.delete(reviewId);
  }
  busyReviewIds.value = next;
};

const ensureLoggedIn = (message: string) => {
  if (authStore.isLoggedIn) {
    return true;
  }
  ElMessage.warning(message);
  void router.push({ path: '/login', query: { redirect: route.fullPath } });
  return false;
};

const likeReview = async (review: ReviewListItemVO) => {
  if (!ensureLoggedIn('登录后才能点赞影评')) return;
  if (review.status !== 1) {
    ElMessage.warning('影评审核通过后才能点赞');
    return;
  }
  setReviewBusy(review.reviewId, true);
  try {
    const shouldCancel = isRememberedInteraction(review.reviewId, 'like');
    const { data } = shouldCancel
      ? await unlikeReviewApi(review.reviewId)
      : await likeReviewApi(review.reviewId);
    if (data.code !== 0) {
      ElMessage.error(data.message || (shouldCancel ? '取消点赞失败' : '点赞失败'));
      return;
    }
    if (shouldCancel) {
      forgetInteraction(review.reviewId, 'like');
      ElMessage.success('已取消点赞');
    } else {
      rememberInteraction(review, 'like');
      ElMessage.success('已点赞');
    }
    await loadDetail(false);
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, isRememberedInteraction(review.reviewId, 'like') ? '取消点赞失败，请稍后重试' : '点赞失败，请稍后重试'));
  } finally {
    setReviewBusy(review.reviewId, false);
  }
};

const favoriteReview = async (review: ReviewListItemVO) => {
  if (!ensureLoggedIn('登录后才能收藏影评')) return;
  if (review.status !== 1) {
    ElMessage.warning('影评审核通过后才能收藏');
    return;
  }
  setReviewBusy(review.reviewId, true);
  try {
    const shouldCancel = isRememberedInteraction(review.reviewId, 'favorite');
    const { data } = shouldCancel
      ? await unfavoriteReviewApi(review.reviewId)
      : await favoriteReviewApi(review.reviewId);
    if (data.code !== 0) {
      ElMessage.error(data.message || (shouldCancel ? '取消收藏失败' : '收藏失败'));
      return;
    }
    if (shouldCancel) {
      forgetInteraction(review.reviewId, 'favorite');
      ElMessage.success('已取消收藏');
    } else {
      rememberInteraction(review, 'favorite');
      ElMessage.success('已收藏');
    }
    await loadDetail(false);
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, isRememberedInteraction(review.reviewId, 'favorite') ? '取消收藏失败，请稍后重试' : '收藏失败，请稍后重试'));
  } finally {
    setReviewBusy(review.reviewId, false);
  }
};

const openReport = (review: ReviewListItemVO) => {
  if (!ensureLoggedIn('登录后才能举报影评')) return;
  if (isOwnReview(review.userId)) {
    ElMessage.warning('不能举报自己的影评');
    return;
  }
  reportTarget.value = review;
  reportReason.value = '';
  reportVisible.value = true;
};

const submitReport = async () => {
  if (!reportTarget.value || !reportReason.value.trim()) {
    ElMessage.warning('请填写举报原因');
    return;
  }
  if (isOwnReview(reportTarget.value.userId)) {
    ElMessage.warning('不能举报自己的影评');
    return;
  }
  reportSubmitting.value = true;
  try {
    const { data } = await createReportApi({
      targetType: 'REVIEW',
      targetId: reportTarget.value.reviewId,
      reason: reportReason.value.trim()
    });
    if (data.code !== 0) {
      ElMessage.error(data.message || '举报提交失败');
      return;
    }
    reportVisible.value = false;
    reportReason.value = '';
    reportTarget.value = null;
    ElMessage.success('举报已提交');
  } catch (error) {
    ElMessage.error(requestErrorMessage(error, '举报提交失败，请稍后重试'));
  } finally {
    reportSubmitting.value = false;
  }
};

const rememberInteraction = (review: ReviewListItemVO, action: 'like' | 'favorite') => {
  try {
    const rows = readInteractions();
    const next = {
      reviewId: review.reviewId,
      movieId: review.movieId,
      title: review.movieTitle || movie.value.title,
      action,
      createdAt: new Date().toISOString()
    };
    localStorage.setItem(
      INTERACTIONS_KEY,
      JSON.stringify([next, ...rows.filter((item) => !(item.reviewId === next.reviewId && item.action === action))].slice(0, 12))
    );
    interactionRows.value = readInteractions();
  } catch (error) {
    console.warn('Failed to persist interaction', error);
  }
};

const forgetInteraction = (reviewId: number, action: 'like' | 'favorite') => {
  const next = readInteractions().filter((item) => !(item.reviewId === reviewId && item.action === action));
  localStorage.setItem(INTERACTIONS_KEY, JSON.stringify(next));
  interactionRows.value = next;
};

const isRememberedInteraction = (reviewId: number, action: 'like' | 'favorite') =>
  interactionRows.value.some((item) => item.reviewId === reviewId && item.action === action);

const readInteractions = () => {
  try {
    const raw = localStorage.getItem(INTERACTIONS_KEY);
    const parsed = raw ? JSON.parse(raw) : [];
    return Array.isArray(parsed) ? parsed as Array<{ reviewId: number; action: 'like' | 'favorite' }> : [];
  } catch (error) {
    console.warn('Failed to read interactions', error);
    return [];
  }
};

const requestErrorMessage = (error: unknown, fallback: string) => {
  const responseMessage = (error as { response?: { data?: { message?: string } } }).response?.data?.message;
  return responseMessage || fallback;
};

const loadAiInsight = async () => {
  if (!movie.value.id) return;
  try {
    aiLoading.value = true;
    const { data } = await movieInsightApi({
      movieId: movie.value.id,
      focus: insightFocus.value
    });
    if (data.code !== 0 || !data.data) {
      ElMessage.error(data.message || '智能解读生成失败');
      return;
    }
    aiInsight.value = data.data;
    if (!data.data.aiAvailable) {
      ElMessage.warning('智能生成响应较慢，已展示站内解读');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('智能解读响应较慢，请稍后再试');
  } finally {
    aiLoading.value = false;
  }
};

watch(() => route.params.id, () => {
  void loadDetail();
});
onMounted(() => {
  interactionRows.value = readInteractions();
  void loadDetail();
});
</script>

<style scoped>
.movie-detail {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.movie-hero {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr);
  gap: 34px;
  padding: 34px;
  background-position: center;
  background-size: cover;
}

.poster-panel {
  overflow: hidden;
  align-self: start;
  border: 1px solid rgba(255, 255, 255, 0.24);
  border-radius: 12px;
  aspect-ratio: 2 / 3;
  background: rgba(255, 255, 255, 0.1);
  box-shadow: 0 24px 58px rgba(0, 0, 0, 0.28);
}

.poster-panel img,
.related-poster img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.hero-main {
  align-self: center;
  color: #fff;
  text-shadow: 0 1px 16px rgba(0, 0, 0, 0.28);
}

:global(#app .movie-detail .movie-hero .hero-main h1) {
  color: #fff !important;
}

:global(#app .movie-detail .movie-hero .original-title) {
  color: rgba(255, 255, 255, 0.92) !important;
}

:global(#app .movie-detail .movie-hero .synopsis) {
  color: rgba(255, 255, 255, 0.96) !important;
}

:global(#app .movie-detail .movie-hero .score-strip strong),
:global(#app .movie-detail .movie-hero .credit-grid dd),
:global(#app .movie-detail .movie-hero .credit-grid dd span) {
  color: #fff !important;
}

:global(#app .movie-detail .movie-hero .score-strip span),
:global(#app .movie-detail .movie-hero .credit-grid dt) {
  color: rgba(255, 255, 255, 0.84) !important;
}

:global(#app .movie-detail .movie-hero .primary-dream) {
  border-color: #fff !important;
  color: #0f1115 !important;
  background: #fff !important;
}

:global(#app .movie-detail .movie-hero .ghost-dream) {
  border-color: rgba(255, 255, 255, 0.42) !important;
  color: #fff !important;
  background: rgba(255, 255, 255, 0.1) !important;
}

:global(#app .movie-detail .movie-hero .ghost-dream:hover) {
  border-color: rgba(255, 255, 255, 0.78) !important;
  color: #fff !important;
  background: rgba(255, 255, 255, 0.18) !important;
}

.meta-line,
.score-strip,
.actions,
.insight-actions,
.review-head,
.review-actions,
.tip-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.meta-line span {
  border: 1px solid rgba(255, 255, 255, 0.32);
  border-radius: 999px;
  padding: 6px 10px;
  color: rgba(255, 255, 255, 0.96);
  background: rgba(255, 255, 255, 0.14);
  font-size: 13px;
  font-weight: 900;
}

.hero-main h1 {
  margin: 18px 0 8px;
  color: #fff !important;
  font-size: 52px;
  line-height: 1.08;
}

.original-title {
  margin: 0 0 18px;
  color: rgba(255, 255, 255, 0.9) !important;
  font-size: 17px;
  line-height: 1.5;
}

.score-strip {
  margin: 22px 0;
}

.score-strip div {
  min-width: 128px;
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 12px;
  padding: 13px 15px;
  background: rgba(255, 255, 255, 0.14);
}

.score-strip strong {
  display: block;
  color: #fff !important;
  font-size: 26px;
}

.score-strip span {
  color: rgba(255, 255, 255, 0.84);
  font-size: 12px;
  font-weight: 800;
}

.synopsis {
  max-width: 760px;
  color: rgba(255, 255, 255, 0.96) !important;
  font-size: 16px;
  font-weight: 500;
  line-height: 1.95;
}

.credit-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin: 24px 0;
}

.credit-grid div {
  border-top: 1px solid rgba(255, 255, 255, 0.16);
  padding-top: 12px;
}

.credit-grid dt {
  color: rgba(255, 255, 255, 0.82);
  font-size: 13px;
  font-weight: 900;
}

.credit-grid dd {
  margin: 6px 0 0;
  color: #fff;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.6;
}

.credit-grid a {
  color: #bfdbfe;
  font-weight: 900;
}

.primary-dream,
.ghost-dream {
  border-radius: 999px;
  padding: 12px 17px;
  cursor: pointer;
  font-weight: 900;
}

.primary-dream {
  border: 1px solid #fff;
  color: #0f1115;
  background: #fff;
}

.ghost-dream {
  border: 1px solid rgba(255, 255, 255, 0.24);
  color: #fff;
  background: rgba(255, 255, 255, 0.08);
}

.people-section,
.overview-card,
.ai-reading,
.related-section {
  padding: 24px;
}

.compact {
  margin-top: 0;
}

.movie-detail .section-title h2 {
  color: #111827;
}

.movie-detail .section-title p {
  color: #4b5563;
  font-size: 15px;
  line-height: 1.6;
}

.people-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.people-grid span,
.tip-row span {
  border: 1px solid var(--dr-line);
  border-radius: 999px;
  padding: 8px 11px;
  color: var(--dr-text);
  background: #fff;
  font-size: 13px;
  font-weight: 800;
}

.overview-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.88fr) minmax(0, 1.12fr);
  gap: 18px;
}

.chart-box {
  height: 260px;
}

.insight-actions {
  margin: 16px 0;
}

.insight-content,
.insight-empty {
  border: 1px solid var(--dr-line);
  border-radius: 12px;
  padding: 16px;
  background: #fff;
}

.insight-content > span {
  color: var(--dr-accent-deep);
  font-size: 12px;
  font-weight: 900;
}

.insight-content p,
.insight-empty p {
  color: #374151;
  font-size: 15px;
  line-height: 1.75;
}

.insight-list strong {
  color: var(--dr-text) !important;
}

.insight-list ol {
  margin: 8px 0 0;
  padding-left: 20px;
  color: #374151;
  font-size: 15px;
  line-height: 1.7;
}

.review-list {
  display: grid;
  gap: 14px;
}

.review-item {
  padding: 20px;
}

.review-main {
  display: block;
  width: 100%;
  border: 0;
  padding: 0;
  text-align: left;
  color: inherit;
  background: transparent;
  cursor: pointer;
}

.review-head {
  align-items: center;
}

.review-head strong {
  color: var(--dr-text) !important;
}

.review-head span,
.review-head em {
  border-radius: 999px;
  padding: 5px 9px;
  color: #4b5563;
  background: #f4f2ee;
  font-size: 12px;
  font-style: normal;
  font-weight: 900;
}

.review-head em {
  color: #9f1239;
  background: #ffe4e6;
}

.review-item h3 {
  margin: 12px 0 8px;
  color: #111827;
  font-size: 22px;
  line-height: 1.35;
}

.review-item p {
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
  margin: 0;
  color: #374151;
  font-size: 15px;
  line-height: 1.75;
}

.review-actions {
  margin-top: 16px;
}

.review-actions button,
.own-review {
  border: 1px solid var(--dr-line);
  border-radius: 999px;
  padding: 7px 10px;
  color: var(--dr-text);
  background: #fff;
  cursor: pointer;
  font-size: 13px;
  font-weight: 900;
}

.review-actions button:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.review-actions .danger {
  color: #9f1239;
}

.own-review {
  color: #0f766e;
}

.related-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 14px;
}

.related-card {
  min-width: 0;
}

.related-poster {
  overflow: hidden;
  border: 1px solid var(--dr-line);
  border-radius: 10px;
  aspect-ratio: 2 / 3;
  background: #ece8df;
}

.related-card strong {
  display: block;
  overflow: hidden;
  margin: 10px 0 4px;
  color: var(--dr-text) !important;
  font-size: 15px;
  line-height: 1.35;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-card span {
  color: #4b5563;
  font-size: 12px;
  font-weight: 800;
}

@media (max-width: 1040px) {
  .movie-hero,
  .overview-grid {
    grid-template-columns: 1fr;
  }

  .poster-panel {
    width: min(280px, 100%);
  }

  .credit-grid,
  .related-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .movie-hero {
    padding: 22px;
  }

  .hero-main h1 {
    font-size: 34px;
  }

  .credit-grid,
  .related-grid {
    grid-template-columns: 1fr 1fr;
  }

  .score-strip div {
    min-width: 112px;
  }
}
</style>
