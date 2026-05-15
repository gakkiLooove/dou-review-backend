<template>
  <div class="search-page page-shell">
    <section class="search-hero dream-panel">
      <div class="hero-copy">
        <span class="kicker">SEARCH & AI CURATOR</span>
        <h1>找到下一部值得看的电影</h1>
        <p>片名、导演和标签适合精确查找；心情、场景和模糊偏好交给 AI 选片。</p>
      </div>
      <div class="mode-card">
        <el-segmented v-model="searchMode" :options="modeOptions" />
        <div v-if="searchMode === 'search'" class="search-line">
          <el-input
            v-model="keyword"
            size="large"
            placeholder="输入电影、导演、标签或影评关键词"
            clearable
            @keyup.enter="commitSearch(keyword)"
          />
          <el-button type="primary" size="large" @click="commitSearch(keyword)">搜索</el-button>
        </div>
        <div v-else class="ai-line">
          <el-input v-model="aiForm.mood" size="large" placeholder="今天想看什么，比如：安静、震撼、轻松、有反转" />
          <el-button type="primary" size="large" :loading="aiLoading" @click="askAi">让 AI 选片</el-button>
        </div>
      </div>
    </section>

    <section v-if="searchMode === 'search'" class="filter-panel dream-panel">
      <div class="filter-row">
        <el-select v-model="genre" placeholder="类型" clearable>
          <el-option v-for="item in genres" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="year" placeholder="年份" clearable>
          <el-option v-for="item in years" :key="item" :label="item" :value="item" />
        </el-select>
        <div class="score-scale">
          <span>评分区间</span>
          <el-slider v-model="ratingRange" range :min="0" :max="10" :step="0.5" />
        </div>
      </div>
      <div class="quick-row">
        <button v-for="item in suggestionKeywords" :key="item" @click="commitSearch(item)">{{ item }}</button>
      </div>
    </section>

    <section v-else class="ai-workspace">
      <div class="ai-form dream-panel">
        <div class="section-title compact">
          <div>
            <h2>AI 选片条件</h2>
            <p>用自然语言描述场景，也可以补充类型和时长倾向。</p>
          </div>
        </div>
        <el-form label-position="top">
          <el-form-item label="类型偏好">
            <el-select v-model="aiForm.genres" multiple placeholder="可以多选，也可以留空">
              <el-option v-for="item in genres" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input v-model="aiForm.keywords" placeholder="例如：赛博朋克、亲情、女性成长、开放结局" />
          </el-form-item>
          <el-form-item label="时长倾向">
            <el-radio-group v-model="aiForm.durationPreference">
              <el-radio-button label="90 分钟左右" />
              <el-radio-button label="两小时以内" />
              <el-radio-button label="不限时长" />
            </el-radio-group>
          </el-form-item>
          <el-form-item label="观看对象">
            <el-input v-model="aiForm.audience" placeholder="比如：一个人、情侣、宿舍、家庭" />
          </el-form-item>
        </el-form>
      </div>

      <div class="ai-result dream-panel">
        <div class="section-title compact">
          <div>
            <h2>AI 推荐结果</h2>
            <p>{{ aiResult?.summary || '填写偏好后，AI 会给出推荐理由和观影提示。' }}</p>
          </div>
          <span v-if="aiResult" class="provider">{{ aiResult.aiAvailable ? aiResult.model : '降级建议' }}</span>
        </div>
        <div v-if="aiResult" class="advice-list">
          <button
            v-for="item in aiResult.recommendations"
            :key="`${item.title}-${item.movieId ?? 'free'}`"
            class="advice-card"
            @click="openAdvice(item)"
          >
            <span>{{ item.confidence }}</span>
            <strong>{{ item.title }}</strong>
            <p>{{ item.reason }}</p>
            <em>{{ item.fit }}</em>
          </button>
        </div>
        <div v-else class="empty-ai">
          <strong>还没有 AI 结果</strong>
          <p>如果没有配置 DeepSeek Key，服务会返回可演示的降级建议，普通搜索仍然可用。</p>
        </div>
        <div v-if="aiResult?.viewingTips.length" class="tip-row">
          <span v-for="item in aiResult.viewingTips" :key="item">{{ item }}</span>
        </div>
      </div>
    </section>

    <section v-if="searchMode === 'search'" class="result-layout">
      <div class="result-list">
        <RouterLink v-for="item in filteredMovies" :key="`${item.type}-${item.id}`" :to="item.href" class="result-card">
          <div class="poster"><img :src="item.poster" :alt="item.title" /></div>
          <div>
            <span>{{ item.label }} 结果</span>
            <h2>{{ item.title }}</h2>
            <p>{{ item.summary }}</p>
            <strong>{{ item.meta }}</strong>
          </div>
        </RouterLink>
        <div v-if="filteredMovies.length === 0" class="empty-state dream-panel">
          <h2>暂时没有匹配结果</h2>
          <p>换一个关键词，或减少筛选条件后再试。</p>
        </div>
      </div>
      <aside class="side-panel dream-panel">
        <h3>热门搜索</h3>
        <button v-for="item in hotKeywords" :key="item" @click="commitSearch(item)">{{ item }}</button>
        <h3>最近搜索</h3>
        <button v-for="item in searchHistory" :key="item" @click="commitSearch(item)">{{ item }}</button>
        <button v-if="searchHistory.length" class="clear-button" @click="clearSearchHistory">清空记录</button>
        <h3>推荐标签</h3>
        <button v-for="item in recommendedTags" :key="item" @click="selectTag(item)">{{ item }}</button>
      </aside>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue';
import { RouterLink, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { queryMoviesApi } from '@/api/modules/movie';
import { searchApi } from '@/api/modules/search';
import { movieAdviceApi } from '@/api/modules/ai';
import type { MovieAdviceItemVO, MovieAdviceVO, MovieListItemVO, SearchResultVO } from '@/api/types';
import { movieEmotionLabel, movieGenres, movieYear, posterForMovie } from '@/utils/moviePresentation';

interface SearchCard {
  id: number;
  type: 'movie' | 'review';
  href: string;
  title: string;
  poster: string;
  label: string;
  summary: string;
  meta: string;
}

const router = useRouter();
const searchMode = ref<'search' | 'ai'>('search');
const modeOptions = [
  { label: '精确搜索', value: 'search' },
  { label: 'AI 选片', value: 'ai' }
];
const keyword = ref('');
const genre = ref('');
const year = ref<number | ''>('');
const ratingRange = ref<[number, number]>([7, 10]);
const movieRows = ref<MovieListItemVO[]>([]);
const searchRows = ref<SearchResultVO[]>([]);
const searchHistory = ref<string[]>([]);
const aiLoading = ref(false);
const aiResult = ref<MovieAdviceVO | null>(null);
const aiForm = reactive({
  mood: '',
  genres: [] as string[],
  keywords: '',
  durationPreference: '不限时长',
  audience: ''
});
const SEARCH_HISTORY_KEY = 'dou-review-search-history';
let searchTimer: number | undefined;

const genres = ['科幻', '悬疑', '剧情', '动画', '爱情', '音乐', '家庭'];
const years = [2026, 2025, 2024, 2019, 2014, 2010, 2001];
const hotKeywords = ['星际穿越', '反转', '亲情', '音乐', '高分'];
const recommendedTags = ['科幻', '悬疑', '动画', '剧情'];

const filteredMovies = computed<SearchCard[]>(() => {
  if (keyword.value) {
    return searchRows.value.map((item) => ({
      id: item.refId,
      type: item.type,
      href: item.type === 'movie' ? `/movies/${item.refId}` : `/reviews/${item.refId}`,
      title: item.title,
      poster: posterForMovie(item.refId),
      label: item.type === 'movie' ? '电影' : '影评',
      summary: item.type === 'movie' ? '来自电影索引的搜索结果' : '来自影评正文的搜索结果',
      meta: '搜索命中'
    }));
  }
  return movieRows.value
    .filter((movie) => {
      const movieGenreList = movieGenres(movie);
      const hitGenre = !genre.value || movieGenreList.includes(genre.value);
      const hitYear = !year.value || Number(movieYear(movie)) === year.value;
      const hitRating = movie.score >= ratingRange.value[0] && movie.score <= ratingRange.value[1];
      return hitGenre && hitYear && hitRating;
    })
    .map((movie) => ({
      id: movie.id,
      type: 'movie' as const,
      href: `/movies/${movie.id}`,
      title: movie.title,
      poster: posterForMovie(movie.id),
      label: movieEmotionLabel(movie),
      summary: movie.summary || '暂无简介',
      meta: `${movieGenres(movie).join(' / ')} · ${movieYear(movie)} · ★ ${movie.score ?? 0}`
    }));
});
const suggestionKeywords = computed(() => {
  const source = [...searchHistory.value, ...hotKeywords, ...genres, ...recommendedTags];
  const deduped = Array.from(new Set(source));
  const current = keyword.value.trim();
  return deduped
    .filter((item) => item !== current && (!current || item.includes(current) || current.includes(item)))
    .slice(0, 8);
});

const loadMovies = async () => {
  const res = await queryMoviesApi({ pageNo: 1, pageSize: 30, categoryName: genre.value });
  movieRows.value = res.data.code === 0 && res.data.data ? res.data.data.records : [];
};

const doSearch = async () => {
  const current = keyword.value.trim();
  if (!current) {
    searchRows.value = [];
    return;
  }
  saveSearchHistory(current);
  const res = await searchApi({ keyword: current, pageSize: 20 });
  searchRows.value = res.data.code === 0 && res.data.data ? res.data.data : [];
};

const commitSearch = (value: string) => {
  const next = value.trim();
  if (!next) return;
  searchMode.value = 'search';
  keyword.value = next;
  saveSearchHistory(next);
  void doSearch();
};

const askAi = async () => {
  if (!aiForm.mood.trim() && !aiForm.keywords.trim() && aiForm.genres.length === 0) {
    ElMessage.warning('先写一点想看的感觉或类型');
    return;
  }
  try {
    aiLoading.value = true;
    const { data } = await movieAdviceApi({
      mood: aiForm.mood,
      genres: aiForm.genres,
      keywords: aiForm.keywords,
      durationPreference: aiForm.durationPreference,
      audience: aiForm.audience
    });
    if (data.code !== 0 || !data.data) {
      ElMessage.error(data.message || 'AI 选片失败');
      return;
    }
    aiResult.value = data.data;
    if (!data.data.aiAvailable) {
      ElMessage.warning('DeepSeek 未配置或不可用，当前展示降级建议');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('AI 选片服务暂不可用');
  } finally {
    aiLoading.value = false;
  }
};

const openAdvice = async (item: MovieAdviceItemVO) => {
  if (item.movieId) {
    await router.push(`/movies/${item.movieId}`);
    return;
  }
  commitSearch(item.title);
};

const loadSearchHistory = () => {
  try {
    const raw = localStorage.getItem(SEARCH_HISTORY_KEY);
    const rows = raw ? JSON.parse(raw) as string[] : [];
    searchHistory.value = Array.isArray(rows) ? rows.slice(0, 8) : [];
  } catch (error) {
    console.warn('Failed to load search history', error);
    searchHistory.value = [];
  }
};

const saveSearchHistory = (value: string) => {
  const next = [value, ...searchHistory.value.filter((item) => item !== value)].slice(0, 8);
  searchHistory.value = next;
  localStorage.setItem(SEARCH_HISTORY_KEY, JSON.stringify(next));
};

const clearSearchHistory = () => {
  searchHistory.value = [];
  localStorage.removeItem(SEARCH_HISTORY_KEY);
};

const selectTag = (value: string) => {
  genre.value = value;
  keyword.value = value;
  saveSearchHistory(value);
  void loadMovies();
};

watch([genre], loadMovies);
watch(keyword, () => {
  if (searchMode.value !== 'search') return;
  if (searchTimer) {
    window.clearTimeout(searchTimer);
  }
  searchTimer = window.setTimeout(() => {
    void doSearch();
  }, 260);
});
onMounted(() => {
  loadSearchHistory();
  void loadMovies();
});
onBeforeUnmount(() => {
  if (searchTimer) {
    window.clearTimeout(searchTimer);
  }
});
</script>

<style scoped>
.search-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.search-hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(320px, 440px);
  gap: 40px;
  align-items: end;
  min-height: 360px;
  padding: clamp(30px, 5vw, 58px);
  background:
    linear-gradient(135deg, rgba(255,255,255,0.96), rgba(240,238,232,0.88)),
    #f7f5f1;
}

.hero-copy h1 {
  max-width: 680px;
  margin: 18px 0 14px;
  color: var(--dr-ink);
  font-size: clamp(44px, 6vw, 82px);
  line-height: 0.98;
}

.hero-copy p {
  max-width: 620px;
  color: var(--dr-muted);
  font-size: 18px;
  line-height: 1.8;
}

.kicker {
  color: var(--dr-accent);
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 2px;
}

.mode-card {
  border: 1px solid rgba(18,20,23,0.1);
  border-radius: 22px;
  padding: 18px;
  background: rgba(255,255,255,0.78);
  box-shadow: var(--dr-shadow-soft);
}

.mode-card :deep(.el-segmented) {
  width: 100%;
  margin-bottom: 16px;
}

.search-line,
.ai-line {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 10px;
}

.filter-panel {
  padding: 24px;
}

.filter-row {
  display: grid;
  grid-template-columns: 180px 180px minmax(260px, 1fr);
  gap: 18px;
  align-items: center;
}

.score-scale span {
  display: block;
  margin-bottom: 8px;
  color: var(--dr-muted);
  font-size: 13px;
  font-weight: 800;
}

.quick-row,
.side-panel {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.quick-row {
  margin-top: 18px;
}

.quick-row button,
.side-panel button {
  border: 1px solid rgba(18,20,23,0.12);
  border-radius: 999px;
  padding: 9px 13px;
  color: var(--dr-ink);
  background: #fff;
  cursor: pointer;
  font-weight: 800;
}

.ai-workspace,
.result-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.92fr) minmax(0, 1.08fr);
  gap: 22px;
  align-items: start;
}

.ai-form,
.ai-result {
  padding: 26px;
}

.provider {
  border-radius: 999px;
  padding: 7px 10px;
  color: #fff;
  background: #15171b;
  font-size: 12px;
  font-weight: 900;
}

.advice-list {
  display: grid;
  gap: 12px;
}

.advice-card {
  display: grid;
  gap: 8px;
  border: 1px solid rgba(18,20,23,0.1);
  border-radius: 18px;
  padding: 18px;
  text-align: left;
  color: var(--dr-ink);
  background: #fff;
  cursor: pointer;
}

.advice-card:hover {
  border-color: rgba(199,165,109,0.7);
  transform: translateY(-2px);
}

.advice-card span,
.advice-card em {
  color: var(--dr-muted);
  font-size: 12px;
  font-style: normal;
  font-weight: 900;
}

.advice-card strong {
  font-size: 22px;
}

.advice-card p {
  margin: 0;
  color: var(--dr-muted);
  line-height: 1.7;
}

.tip-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 16px;
}

.tip-row span {
  border-radius: 999px;
  padding: 8px 10px;
  color: #3d3428;
  background: #efe6d7;
  font-size: 12px;
  font-weight: 800;
}

.empty-ai,
.empty-state {
  padding: 24px;
  color: var(--dr-muted);
}

.empty-ai strong {
  display: block;
  margin-bottom: 8px;
  color: var(--dr-ink);
  font-size: 20px;
}

.result-layout {
  grid-template-columns: minmax(0, 1fr) 300px;
}

.result-list {
  display: grid;
  gap: 14px;
}

.result-card {
  display: grid;
  grid-template-columns: 128px minmax(0, 1fr);
  gap: 18px;
  border: 1px solid rgba(18,20,23,0.1);
  border-radius: 22px;
  padding: 14px;
  color: inherit;
  background: rgba(255,255,255,0.82);
  box-shadow: var(--dr-shadow-soft);
}

.poster {
  overflow: hidden;
  border-radius: 16px;
  aspect-ratio: 2 / 3;
  background: #ded8cc;
}

.poster img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.result-card span {
  color: var(--dr-accent);
  font-size: 12px;
  font-weight: 900;
}

.result-card h2 {
  margin: 8px 0 8px;
  color: var(--dr-ink);
  font-size: 24px;
}

.result-card p {
  margin: 0 0 12px;
  color: var(--dr-muted);
  line-height: 1.7;
}

.result-card strong {
  color: var(--dr-ink);
}

.side-panel {
  position: sticky;
  top: 96px;
  flex-direction: column;
  padding: 22px;
}

.side-panel h3 {
  margin: 10px 0 0;
  color: var(--dr-ink);
  font-size: 15px;
}

.clear-button {
  color: var(--dr-danger) !important;
}

@media (max-width: 980px) {
  .search-hero,
  .ai-workspace,
  .result-layout,
  .filter-row {
    grid-template-columns: 1fr;
  }

  .search-line,
  .ai-line {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .result-card {
    grid-template-columns: 92px minmax(0, 1fr);
  }
}
</style>
