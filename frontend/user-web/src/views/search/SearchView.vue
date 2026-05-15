<template>
  <div class="corridor page-shell">
    <section class="corridor-hero dream-panel">
      <div>
        <span class="kicker">MOVIE SEARCH</span>
        <h1>找电影和影评</h1>
        <p>输入片名、导演、标签或情绪关键词，快速找到适合今天的内容。</p>
      </div>
      <div class="search-stack">
        <div class="search-line">
          <el-input v-model="keyword" size="large" placeholder="输入电影、导演、标签或关键词" clearable @keyup.enter="commitSearch(keyword)" />
          <el-button type="primary" size="large" @click="commitSearch(keyword)">搜索</el-button>
        </div>
        <div class="hint-row">
          <button v-for="item in suggestionKeywords" :key="item" @click="commitSearch(item)">{{ item }}</button>
        </div>
      </div>
    </section>

    <section class="door-panel dream-panel">
      <div class="door-row">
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
      <div class="emotion-doors">
        <button
          v-for="item in emotionOptions"
          :key="item.key"
          :class="{ active: selectedEmotions.includes(item.label) }"
          :style="{ '--door': item.tone }"
          @click="toggleEmotion(item.label)"
        >
          {{ item.label }}
        </button>
      </div>
    </section>

    <section class="archive-layout">
      <div class="archive-list">
        <RouterLink v-for="item in filteredMovies" :key="`${item.type}-${item.id}`" :to="item.href" class="archive-card">
          <div class="archive-poster"><img :src="item.poster" :alt="item.title" /></div>
          <div>
            <span class="emotion-chip">{{ item.label }} 结果</span>
            <h2>{{ item.title }}</h2>
            <p>{{ item.summary }}</p>
            <strong>{{ item.meta }}</strong>
          </div>
        </RouterLink>
        <div v-if="filteredMovies.length === 0" class="empty-dream dream-panel">
          <h2>暂时没有匹配结果</h2>
          <p>换一个关键词，或减少筛选条件后再试。</p>
        </div>
      </div>
      <aside class="side-map dream-panel">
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
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import { queryMoviesApi } from '@/api/modules/movie';
import { searchApi } from '@/api/modules/search';
import type { MovieListItemVO, SearchResultVO } from '@/api/types';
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

const keyword = ref('');
const genre = ref('');
const year = ref<number | ''>('');
const ratingRange = ref<[number, number]>([7, 10]);
const selectedEmotions = ref<string[]>([]);
const movieRows = ref<MovieListItemVO[]>([]);
const searchRows = ref<SearchResultVO[]>([]);
const searchHistory = ref<string[]>([]);
const SEARCH_HISTORY_KEY = 'dou-review-search-history';
let searchTimer: number | undefined;

const genres = ['科幻', '悬疑', '剧情', '动画', '爱情', '音乐', '家庭'];
const years = [2026, 2025, 2024, 2019, 2014, 2010, 2001];
const hotKeywords = ['星际穿越', '反转', '亲情', '音乐', '高分'];
const recommendedTags = ['科幻', '悬疑', '动画', '剧情'];
const emotionOptions = [
  { key: 'heal', label: '治愈', tone: '#3fbf8f' },
  { key: 'burn', label: '热血', tone: '#f25f4c' },
  { key: 'mystery', label: '悬疑', tone: '#6c63ff' },
  { key: 'romance', label: '浪漫', tone: '#ed6ea0' },
  { key: 'alone', label: '孤独', tone: '#64748b' },
  { key: 'shock', label: '震撼', tone: '#f59e0b' }
];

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
      const genres = movieGenres(movie);
      const hitGenre = !genre.value || genres.includes(genre.value);
      const hitYear = !year.value || Number(movieYear(movie)) === year.value;
      const hitRating = movie.score >= ratingRange.value[0] && movie.score <= ratingRange.value[1];
      const hitEmotion = selectedEmotions.value.length === 0 || selectedEmotions.value.includes(movieEmotionLabel(movie));
      return hitGenre && hitYear && hitRating && hitEmotion;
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

const toggleEmotion = (label: string) => {
  const index = selectedEmotions.value.indexOf(label);
  if (index >= 0) {
    selectedEmotions.value.splice(index, 1);
    return;
  }
  selectedEmotions.value.push(label);
};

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
  keyword.value = next;
  saveSearchHistory(next);
  void doSearch();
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
.corridor {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.corridor-hero {
  display: grid;
  grid-template-columns: 1fr 420px;
  gap: 28px;
  align-items: center;
  min-height: 280px;
  padding: 36px;
  background:
    linear-gradient(90deg, rgba(125,211,252,0.12) 1px, transparent 1px),
    linear-gradient(135deg, rgba(255, 209, 102, 0.24), rgba(255, 255, 255, 0.95));
  background-size: 88px 88px, auto;
}

.kicker {
  color: #9a3412;
  font-weight: 900;
  letter-spacing: 2px;
}

.corridor-hero h1 {
  margin: 16px 0 12px;
  font-size: 72px;
  line-height: 1.05;
}

.corridor-hero p {
  max-width: 640px;
  color: #667085;
  line-height: 1.8;
}

.search-stack {
  display: grid;
  gap: 12px;
}

.search-line {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 10px;
}

.hint-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.hint-row button {
  border: 1px solid rgba(125,211,252,0.28);
  border-radius: 999px;
  padding: 8px 12px;
  color: #cffafe;
  background: rgba(125,211,252,0.08);
  cursor: pointer;
}

.door-panel {
  padding: 22px;
}

.door-row {
  display: grid;
  grid-template-columns: 160px 160px minmax(220px, 1fr);
  gap: 16px;
  align-items: center;
}

.score-scale span {
  display: block;
  margin-bottom: 6px;
  color: var(--dream-text);
  font-weight: 900;
}

.emotion-doors {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.emotion-doors button {
  border: 1px solid color-mix(in srgb, var(--door) 58%, transparent);
  border-radius: 999px;
  padding: 16px 18px;
  color: var(--dream-text);
  background: color-mix(in srgb, var(--door) 12%, #fff);
  cursor: pointer;
  font-weight: 900;
}

.emotion-doors button.active {
  box-shadow: 0 0 28px color-mix(in srgb, var(--door) 48%, transparent);
  transform: translateY(-4px);
}

.archive-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 290px;
  gap: 20px;
}

.archive-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.archive-card {
  display: grid;
  grid-template-columns: 160px 1fr;
  gap: 20px;
  overflow: hidden;
  border: 1px solid rgba(255,255,255,0.14);
  border-radius: 22px;
  padding: 16px;
  background: rgba(255,255,255,0.07);
  transition: transform 0.2s ease, border-color 0.2s ease;
}

.archive-card:hover {
  border-color: rgba(255,255,255,0.36);
  transform: translateX(8px);
}

.archive-poster {
  position: relative;
}

.archive-poster::before,
.archive-poster::after {
  content: "";
  position: absolute;
  left: -7px;
  width: 7px;
  height: 100%;
  background: repeating-linear-gradient(180deg, rgba(255,255,255,0.6) 0 8px, transparent 8px 16px);
}

.archive-poster::after {
  left: auto;
  right: -7px;
}

.archive-card img {
  width: 160px;
  height: 210px;
  border-radius: 14px;
  object-fit: cover;
}

.archive-card h2 {
  margin: 14px 0 10px;
  font-size: 30px;
}

.archive-card p {
  color: rgba(248,251,255,0.72);
  line-height: 1.8;
}

.archive-card strong {
  color: #fef3c7;
}

.side-map {
  align-self: start;
  padding: 22px;
}

.side-map h3 {
  margin: 18px 0 12px;
}

.side-map h3:first-child {
  margin-top: 0;
}

.side-map button {
  display: inline-flex;
  margin: 0 8px 10px 0;
  border: 1px dashed rgba(253,230,138,0.45);
  border-radius: 999px;
  padding: 9px 12px;
  color: #fef3c7;
  background: rgba(253,230,138,0.08);
  cursor: pointer;
}

.side-map .clear-button {
  border-style: solid;
  color: #fecaca;
  border-color: rgba(248,113,113,0.44);
  background: rgba(248,113,113,0.08);
}

.empty-dream {
  padding: 30px;
}

@media (max-width: 900px) {
  .corridor-hero,
  .door-row,
  .archive-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .corridor-hero h1 {
    font-size: 46px;
  }

  .archive-card {
    grid-template-columns: 1fr;
  }

  .archive-card img {
    width: 100%;
    height: 250px;
  }
}
</style>
