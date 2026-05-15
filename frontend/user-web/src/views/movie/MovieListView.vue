<template>
  <div class="film-library page-shell">
    <section class="library-head dream-panel">
      <div>
        <span class="kicker">MOVIE LIBRARY</span>
        <h1>电影库</h1>
        <p>按类型、评分和热度浏览电影，快速找到下一部想看的片子。</p>
      </div>
      <el-input v-model="keyword" placeholder="搜索电影名称" clearable />
    </section>

    <section class="library-tools dream-panel">
      <div class="emotion-tags">
        <button
          v-for="category in categories"
          :key="category"
          :class="{ active: selectedCategory === category }"
          :style="{ '--tag': categoryTone(category) }"
          @click="selectedCategory = selectedCategory === category ? '' : category"
        >
          {{ category }}
        </button>
      </div>
      <el-segmented v-model="sortBy" :options="['评分优先', '热度优先', '年份优先']" />
    </section>

    <section class="vault-grid">
      <RouterLink v-for="movie in movies" :key="movie.id" :to="`/movies/${movie.id}`" class="vault-card">
        <img :src="movie.poster" :alt="movie.title" />
        <div class="vault-info">
          <span>{{ movie.emotionLabel }} 推荐</span>
          <h2>{{ movie.title }}</h2>
          <p>{{ movie.quote }}</p>
          <strong>{{ movie.genre.join(' / ') }} · ★ {{ movie.rating }}</strong>
        </div>
      </RouterLink>
    </section>
    <el-empty v-if="!loading && movies.length === 0" description="暂无电影数据" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import { queryMoviesApi } from '@/api/modules/movie';
import type { MovieListItemVO } from '@/api/types';
import { movieEmotionLabel, movieGenres, posterForMovie } from '@/utils/moviePresentation';

const keyword = ref('');
const selectedCategory = ref('');
const sortBy = ref('评分优先');
const loading = ref(false);
const rows = ref<MovieListItemVO[]>([]);
const categories = computed(() => Array.from(new Set(rows.value.flatMap((movie) => movie.categories))).slice(0, 8));

const movies = computed(() => rows.value.map((movie) => ({
  id: movie.id,
  title: movie.title,
  poster: posterForMovie(movie.id),
  genre: movieGenres(movie),
  rating: movie.score ?? 0,
  emotionLabel: movieEmotionLabel(movie),
  quote: movie.summary || '暂无简介'
})));

const sortParam = computed(() => {
  if (sortBy.value === '年份优先') return 'releaseDate';
  return 'score';
});

const categoryTone = (category: string) => {
  const tones: Record<string, string> = {
    科幻: '#f59e0b',
    动画: '#3fbf8f',
    悬疑: '#6c63ff',
    爱情: '#ed6ea0',
    剧情: '#64748b',
    冒险: '#7dd3fc'
  };
  return tones[category] ?? '#7dd3fc';
};

const loadMovies = async () => {
  loading.value = true;
  try {
    const res = await queryMoviesApi({
      pageNo: 1,
      pageSize: 30,
      keyword: keyword.value,
      categoryName: selectedCategory.value,
      sortBy: sortParam.value
    });
    rows.value = res.data.code === 0 && res.data.data ? res.data.data.records : [];
  } finally {
    loading.value = false;
  }
};

watch([keyword, selectedCategory, sortBy], loadMovies);
onMounted(loadMovies);
</script>

<style scoped>
.film-library {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.library-head {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 24px;
  align-items: end;
  padding: 34px;
}

.kicker {
  color: #cffafe;
  font-weight: 900;
  letter-spacing: 2px;
}

.library-head h1 {
  margin: 14px 0 8px;
  font-size: clamp(48px, 8vw, 96px);
}

.library-head p {
  color: rgba(248,251,255,0.72);
}

.library-tools {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 18px;
}

.emotion-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.emotion-tags button {
  border: 1px solid color-mix(in srgb, var(--tag) 54%, transparent);
  border-radius: 999px;
  padding: 10px 14px;
  color: #fff;
  background: rgba(255,255,255,0.07);
  cursor: pointer;
  font-weight: 900;
}

.emotion-tags button.active {
  color: #090814;
  background: color-mix(in srgb, var(--tag) 78%, #fff);
}

.vault-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.vault-card {
  position: relative;
  min-height: 420px;
  overflow: hidden;
  border: 1px solid rgba(255,255,255,0.14);
  border-radius: 24px;
  background: #11172b;
  transition: transform 0.22s ease;
}

.vault-card:hover {
  transform: translateY(-8px) rotate(-1deg);
}

.vault-card img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0.82;
}

.vault-card::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(9,8,20,0.05), rgba(9,8,20,0.92));
}

.vault-card::after {
  content: "";
  position: absolute;
  top: 12px;
  bottom: 12px;
  left: 12px;
  width: 10px;
  border-radius: 999px;
  background: repeating-linear-gradient(180deg, rgba(255,255,255,0.62) 0 8px, transparent 8px 16px);
}

.vault-info {
  position: absolute;
  inset: auto 20px 20px 36px;
}

.vault-info span {
  color: #cffafe;
  font-weight: 900;
}

.vault-info h2 {
  margin: 10px 0;
  font-size: 30px;
}

.vault-info p {
  color: rgba(248,251,255,0.72);
  line-height: 1.7;
}

.vault-info strong {
  color: #fef3c7;
}

@media (max-width: 900px) {
  .library-head,
  .library-tools,
  .vault-grid {
    grid-template-columns: 1fr;
  }

  .library-tools {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
