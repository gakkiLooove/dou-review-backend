<template>
  <div class="screen-room page-shell">
    <PageBackButton label="返回电影列表" fallback="/movies" />
    <section class="projection-room dream-panel">
      <div class="beam" />
      <div class="screen-card">
        <img :src="movie.poster" :alt="movie.title" />
        <span>MOVIE {{ movie.id }}</span>
      </div>
      <div class="clapboard">
        <span class="emotion-chip">{{ movie.emotionLabel }}</span>
        <h1>{{ movie.title }}</h1>
        <p class="original">{{ movie.originalTitle }} · {{ movie.director }}</p>
        <p>{{ movie.synopsis }}</p>
        <div class="ticket-row">
          <div class="ticket mini-ticket"><strong>{{ movie.rating }}</strong><span>电影评分</span></div>
          <div class="ticket mini-ticket"><strong>{{ movie.heat.toLocaleString() }}</strong><span>互动热度</span></div>
          <div class="ticket mini-ticket"><strong>{{ movie.year }}</strong><span>上映年份</span></div>
        </div>
        <div class="actions">
          <button class="primary-dream" @click="$router.push(`/reviews/new?movieId=${movie.id}`)">写影评</button>
          <button class="ghost-dream" @click="saveMovie">加入片单</button>
          <button class="ghost-dream" @click="scrollToReviews">查看影评</button>
        </div>
      </div>
    </section>

    <section class="orbit-grid">
      <div class="dream-panel orbit-panel">
        <div class="section-title compact">
          <div>
            <h2>类型与情绪</h2>
            <p>根据电影标签和影评反馈生成展示图</p>
          </div>
        </div>
        <div class="chart-shell">
          <BaseChart :option="emotionOption" />
        </div>
      </div>
      <div class="dream-panel orbit-panel ripple-card">
        <div class="section-title compact">
          <div>
          <h2>评分分布</h2>
          <p>观众评分区间一目了然</p>
          </div>
        </div>
        <BaseChart :option="ratingOption" />
      </div>
    </section>

    <section class="ai-reading dream-panel">
      <div class="section-title compact">
        <div>
          <h2>AI 影片解读</h2>
          <p>从类型、情绪和已有影评出发，生成观影角度和写作提示。</p>
        </div>
        <el-button type="primary" :loading="aiLoading" @click="loadAiInsight">生成解读</el-button>
      </div>
      <div v-if="aiInsight" class="insight-grid">
        <div>
          <span>{{ aiInsight.aiAvailable ? aiInsight.model : '降级解读' }}</span>
          <h3>推荐切入角度</h3>
          <ol>
            <li v-for="item in aiInsight.outline" :key="item">{{ item }}</li>
          </ol>
        </div>
        <div>
          <h3>风险和观影提示</h3>
          <p v-if="aiInsight.polishedContent">{{ aiInsight.polishedContent }}</p>
          <div class="risk-tags">
            <span v-for="item in aiInsight.riskTips" :key="item">{{ item }}</span>
          </div>
        </div>
      </div>
      <div v-else class="insight-empty">
        <strong>还没有生成解读</strong>
        <p>AI 服务不可用时不会影响电影详情、影评列表和写影评功能。</p>
      </div>
    </section>

    <section ref="reviewSectionRef" class="comment-wall">
      <div class="section-title">
        <div>
          <h2>影评精选</h2>
          <p>来自用户的短评和长评内容</p>
        </div>
      </div>
      <div class="wall-grid">
        <article v-for="(review, index) in movieReviews" :key="review.id" class="wall-note" :class="{ spoiler: review.spoiler }">
          <div class="tape">{{ review.spoiler ? '剧透封条' : '观影便签' }}</div>
          <strong>{{ review.author }}</strong>
          <h3>{{ review.title }}</h3>
          <p>{{ review.spoiler ? review.excerpt : review.content }}</p>
          <footer>
            <span>★ {{ review.rating }}</span>
            <span>{{ review.likes }} 共鸣</span>
          </footer>
          <i>{{ index + 1 }}</i>
        </article>
      </div>
    </section>

    <section class="next-dream dream-panel">
      <div class="section-title compact">
        <div>
          <h2>相似推荐</h2>
          <p>继续浏览评分较高的电影</p>
        </div>
      </div>
      <div class="film-track">
        <RouterLink v-for="item in relatedMovies" :key="item.id" :to="`/movies/${item.id}`" class="film-cell">
          <img :src="item.poster" :alt="item.title" />
          <div>
            <span>{{ item.emotionLabel }}</span>
            <strong>{{ item.title }}</strong>
            <em>★ {{ item.rating }}</em>
          </div>
        </RouterLink>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import BaseChart from '@/components/BaseChart.vue';
import PageBackButton from '@/components/PageBackButton.vue';
import { queryMoviesApi, getMovieDetailApi, queryMovieReviewsApi } from '@/api/modules/movie';
import { reviewAssistApi } from '@/api/modules/ai';
import type { MovieDetailVO, MovieListItemVO, ReviewAssistVO, ReviewListItemVO } from '@/api/types';
import { fallbackMovie, movieEmotionLabel, movieGenres, movieYear, posterForMovie } from '@/utils/moviePresentation';

const route = useRoute();
const movieDetail = ref<MovieDetailVO | null>(null);
const reviewRows = ref<ReviewListItemVO[]>([]);
const relatedRows = ref<MovieListItemVO[]>([]);
const reviewSectionRef = ref<HTMLElement>();
const aiLoading = ref(false);
const aiInsight = ref<ReviewAssistVO | null>(null);

const movie = computed(() => {
  const source = movieDetail.value ?? { ...fallbackMovie, directors: [], actors: [] };
  return {
    id: source.id,
    title: source.title,
    poster: posterForMovie(source.id),
    emotionLabel: movieEmotionLabel(source),
    originalTitle: source.tags?.join(' / ') || 'dou-review',
    director: source.directors?.join(' / ') || '未知导演',
    synopsis: source.summary || '暂无简介',
    rating: source.score ?? 0,
    heat: reviewRows.value.reduce((sum, item) => sum + item.likeCount + item.favoriteCount + item.commentCount, 0),
    year: movieYear(source)
  };
});
const movieReviews = computed(() => reviewRows.value.map((review) => ({
  id: review.reviewId,
  author: review.nickname || '匿名观众',
  title: review.movieTitle || movie.value.title,
  rating: review.rating,
  spoiler: review.spoiler,
  excerpt: review.content.slice(0, 80),
  content: review.content,
  likes: review.likeCount
})));
const relatedMovies = computed(() => relatedRows.value
  .filter((item) => item.id !== movie.value.id)
  .slice(0, 4)
  .map((item) => ({
    id: item.id,
    title: item.title,
    poster: posterForMovie(item.id),
    emotionLabel: movieEmotionLabel(item),
    rating: item.score ?? 0
  })));
const emotionStats = computed(() => {
  const genres = movieDetail.value ? movieGenres(movieDetail.value) : ['剧情'];
  return genres.map((name, index) => ({ name, value: Math.max(8, 30 - index * 5) }));
});
const ratingDistribution = computed(() => {
  const buckets = [
    { name: '10分', value: reviewRows.value.filter((item) => item.rating === 10).length },
    { name: '8-9分', value: reviewRows.value.filter((item) => item.rating >= 8 && item.rating < 10).length },
    { name: '6-7分', value: reviewRows.value.filter((item) => item.rating >= 6 && item.rating < 8).length },
    { name: '6分以下', value: reviewRows.value.filter((item) => item.rating < 6).length }
  ];
  return buckets.map((item) => ({ ...item, value: item.value || 1 }));
});

const emotionOption = computed<Record<string, unknown>>(() => ({
  color: ['#2f80ed'],
  radar: {
    splitArea: { areaStyle: { color: ['rgba(47,128,237,0.06)', 'rgba(255,122,69,0.04)'] } },
    axisName: { color: '#243047' },
    splitLine: { lineStyle: { color: 'rgba(36,48,71,0.12)' } },
    axisLine: { lineStyle: { color: 'rgba(36,48,71,0.12)' } },
    indicator: emotionStats.value.map((item) => ({ name: item.name, max: 35 })),
    radius: '64%'
  },
  series: [{ type: 'radar', areaStyle: { opacity: 0.24 }, data: [{ value: emotionStats.value.map((item) => item.value), name: movie.value.title }] }]
}));

const ratingOption = computed<Record<string, unknown>>(() => ({
  color: ['#ffd166', '#ff6b9d'],
  tooltip: { trigger: 'axis' },
  grid: { left: 36, right: 12, top: 24, bottom: 28 },
  xAxis: { type: 'category', data: ratingDistribution.value.map((item) => item.name), axisLabel: { color: '#667085' } },
  yAxis: { type: 'value', axisLabel: { color: '#667085' }, splitLine: { lineStyle: { color: 'rgba(36,48,71,0.08)' } } },
  series: [{ type: 'bar', data: ratingDistribution.value.map((item) => item.value), barWidth: 28, borderRadius: 12 }]
}));

const loadDetail = async () => {
  const movieId = String(route.params.id ?? 1);
  aiInsight.value = null;
  const [detailRes, reviewRes, relatedRes] = await Promise.all([
    getMovieDetailApi(movieId),
    queryMovieReviewsApi(movieId, { pageNo: 1, pageSize: 12 }),
    queryMoviesApi({ pageNo: 1, pageSize: 8, sortBy: 'score' })
  ]);
  movieDetail.value = detailRes.data.code === 0 ? detailRes.data.data : null;
  reviewRows.value = reviewRes.data.code === 0 && reviewRes.data.data ? reviewRes.data.data.records : [];
  relatedRows.value = relatedRes.data.code === 0 && relatedRes.data.data ? relatedRes.data.data.records : [];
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
    ElMessage.success('已加入本机片单');
  } catch {
    ElMessage.error('片单保存失败');
  }
};

const scrollToReviews = () => {
  reviewSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
};

const loadAiInsight = async () => {
  if (!movie.value.id) return;
  try {
    aiLoading.value = true;
    const { data } = await reviewAssistApi({
      movieId: movie.value.id,
      rating: Number(movie.value.rating) || 8,
      draftContent: [
        `电影：${movie.value.title}`,
        `简介：${movie.value.synopsis}`,
        `类型：${movieDetail.value ? movieGenres(movieDetail.value).join('、') : movie.value.emotionLabel}`,
        reviewRows.value.slice(0, 3).map((item) => item.content).join('\n')
      ].filter(Boolean).join('\n'),
      assistType: 'OUTLINE'
    });
    if (data.code !== 0 || !data.data) {
      ElMessage.error(data.message || 'AI 解读生成失败');
      return;
    }
    aiInsight.value = data.data;
    if (!data.data.aiAvailable) {
      ElMessage.warning('DeepSeek 未配置或不可用，当前展示降级解读');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('AI 解读服务暂不可用');
  } finally {
    aiLoading.value = false;
  }
};

watch(() => route.params.id, loadDetail);
onMounted(loadDetail);
</script>

<style scoped>
.screen-room {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.projection-room {
  display: grid;
  grid-template-columns: minmax(240px, 360px) 1fr;
  gap: 42px;
  min-height: 560px;
  padding: clamp(24px, 4vw, 48px);
}

.beam {
  position: absolute;
  inset: 0;
  background:
    conic-gradient(from 245deg at 72% 0%, transparent 0deg, rgba(255,255,255,0.18) 20deg, transparent 42deg),
    radial-gradient(circle at 18% 18%, rgba(125,211,252,0.16), transparent 32%);
}

.screen-card {
  position: relative;
  z-index: 2;
  align-self: center;
  border: 14px solid rgba(255,255,255,0.12);
  border-bottom-width: 36px;
  border-radius: 26px;
  background: #020617;
  box-shadow: 0 30px 90px rgba(0,0,0,0.48), 0 0 42px rgba(125,211,252,0.22);
}

.screen-card img {
  display: block;
  width: 100%;
  height: 460px;
  object-fit: cover;
}

.screen-card span {
  position: absolute;
  right: 14px;
  bottom: -28px;
  color: rgba(255,255,255,0.62);
  font-size: 12px;
  letter-spacing: 2px;
}

.clapboard {
  position: relative;
  z-index: 2;
  align-self: center;
}

.clapboard h1 {
  margin: 18px 0 8px;
  font-size: clamp(46px, 7vw, 90px);
  line-height: 0.95;
}

.clapboard p {
  max-width: 680px;
  color: rgba(248,251,255,0.74);
  line-height: 1.9;
}

.original {
  color: #fef3c7 !important;
}

.ticket-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin: 24px 0;
}

.mini-ticket {
  padding: 15px;
}

.mini-ticket strong {
  display: block;
  font-size: 26px;
}

.mini-ticket span {
  color: rgba(49,37,19,0.68);
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.primary-dream,
.ghost-dream {
  border: 0;
  border-radius: 999px;
  padding: 13px 18px;
  cursor: pointer;
  font-weight: 900;
}

.primary-dream {
  color: #090814;
  background: linear-gradient(135deg, #7dd3fc, #fff);
}

.ghost-dream {
  color: #fff;
  border: 1px solid rgba(255,255,255,0.2);
  background: rgba(255,255,255,0.08);
}

.orbit-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}

.ai-reading {
  padding: 28px;
  background: linear-gradient(135deg, rgba(255,255,255,0.94), rgba(240,238,232,0.86));
}

.insight-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 18px;
}

.insight-grid > div,
.insight-empty {
  border: 1px solid rgba(18,20,23,0.08);
  border-radius: 18px;
  padding: 18px;
  background: rgba(255,255,255,0.78);
}

.insight-grid span {
  color: var(--dr-accent);
  font-size: 12px;
  font-weight: 900;
}

.insight-grid h3,
.insight-empty strong {
  display: block;
  margin: 8px 0 10px;
  color: var(--dr-ink);
  font-size: 20px;
}

.insight-grid ol {
  margin: 0;
  padding-left: 20px;
  color: var(--dr-muted);
  line-height: 1.8;
}

.insight-grid p,
.insight-empty p {
  margin: 0;
  color: var(--dr-muted);
  line-height: 1.8;
}

.risk-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.risk-tags span {
  border-radius: 999px;
  padding: 8px 10px;
  color: #5b3b00;
  background: #f2e4ca;
}

.orbit-panel {
  padding: 24px;
}

.compact {
  margin-top: 0;
}

.chart-shell {
  border-radius: 50%;
  background: radial-gradient(circle, rgba(125,211,252,0.14), transparent 62%);
}

.wall-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.wall-note {
  position: relative;
  min-height: 300px;
  border-radius: 20px;
  padding: 34px 24px 22px;
  color: var(--paper-ink);
  background:
    linear-gradient(90deg, rgba(49,37,19,0.08) 1px, transparent 1px),
    linear-gradient(#fff8df, #fff1bd);
  background-size: 24px 24px, auto;
  box-shadow: 0 24px 60px rgba(0,0,0,0.28);
}

.wall-note.spoiler {
  background:
    repeating-linear-gradient(-45deg, rgba(127,29,29,0.1) 0 10px, transparent 10px 20px),
    linear-gradient(#ffe4d6, #fff4c1);
}

.tape {
  position: absolute;
  top: -12px;
  left: 22px;
  border-radius: 4px;
  padding: 6px 12px;
  color: #090814;
  background: rgba(125,211,252,0.86);
  font-weight: 900;
  transform: rotate(-2deg);
}

.wall-note h3 {
  margin: 12px 0;
  font-size: 22px;
}

.wall-note p {
  line-height: 1.8;
}

.wall-note footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  color: #854d0e;
  font-weight: 900;
}

.wall-note i {
  position: absolute;
  right: 18px;
  top: 18px;
  color: rgba(49,37,19,0.16);
  font-size: 54px;
  font-style: normal;
  font-weight: 900;
}

.next-dream {
  padding: 24px;
}

.film-track {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.film-cell {
  position: relative;
  overflow: hidden;
  border: 1px dashed rgba(255,255,255,0.28);
  border-radius: 18px;
  padding: 10px;
  background: rgba(255,255,255,0.06);
}

.film-cell::before,
.film-cell::after {
  content: "";
  position: absolute;
  left: 8px;
  right: 8px;
  height: 7px;
  background: repeating-linear-gradient(90deg, rgba(255,255,255,0.4) 0 8px, transparent 8px 16px);
}

.film-cell::before { top: 5px; }
.film-cell::after { bottom: 5px; }

.film-cell img {
  width: 100%;
  height: 180px;
  border-radius: 12px;
  object-fit: cover;
}

.film-cell div {
  padding: 12px 4px 8px;
}

.film-cell span,
.film-cell em {
  color: #fef3c7;
  font-style: normal;
}

.film-cell strong {
  display: block;
  margin: 8px 0;
}

@media (max-width: 980px) {
  .projection-room,
  .orbit-grid,
  .insight-grid,
  .wall-grid,
  .film-track {
    grid-template-columns: 1fr;
  }

  .screen-card img {
    height: 360px;
  }
}

@media (max-width: 620px) {
  .ticket-row {
    grid-template-columns: 1fr;
  }
}
</style>
