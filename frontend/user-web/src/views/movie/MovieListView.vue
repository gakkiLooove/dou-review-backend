<template>
  <div class="film-library page-shell">
    <section class="library-head dream-panel">
      <div>
        <span class="kicker">电影库</span>
        <h1>按片名、类型和评分找电影</h1>
        <p>优先展示完整海报和关键信息，点进详情页再看剧情、导演、演员和影评。</p>
      </div>
      <el-input v-model="keyword" size="large" placeholder="搜索电影名称" clearable />
    </section>

    <section class="library-tools dream-panel">
      <div class="tool-field">
        <span>类型</span>
        <el-select v-model="selectedCategory" placeholder="全部类型" clearable>
          <el-option v-for="category in categories" :key="category" :label="category" :value="category" />
        </el-select>
      </div>
      <div class="tool-field sort-field">
        <span>排序</span>
        <el-segmented v-model="sortBy" :options="['评分优先', '热度优先', '年份优先']" />
      </div>
      <button v-if="selectedCategory || keyword" type="button" class="reset-button" @click="resetFilters">重置</button>
    </section>

    <section v-loading="loading" class="poster-grid">
      <RouterLink v-for="movie in movies" :key="movie.id" :to="`/movies/${movie.id}`" class="poster-card">
        <div class="poster-frame">
          <img :src="movie.poster" :alt="movie.title" />
          <span class="score-badge">★ {{ movie.rating.toFixed(1) }}</span>
        </div>
        <div class="poster-info">
          <h2>{{ movie.title }}</h2>
          <div class="meta-row">
            <span>{{ movie.year }}</span>
            <span>{{ movie.genre.slice(0, 2).join(' / ') }}</span>
          </div>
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
import { DEFAULT_MOVIE_CATEGORIES, movieGenres, movieYear, posterForMovie } from '@/utils/moviePresentation';

const keyword = ref('');
const selectedCategory = ref('');
const sortBy = ref('评分优先');
const loading = ref(false);
const rows = ref<MovieListItemVO[]>([]);
const categories = computed(() => Array.from(new Set([
  ...rows.value.flatMap((movie) => movie.categories),
  ...DEFAULT_MOVIE_CATEGORIES
])).slice(0, 18));

const movies = computed(() => rows.value.map((movie) => ({
  id: movie.id,
  title: movie.title,
  poster: posterForMovie(movie),
  genre: movieGenres(movie),
  year: movieYear(movie),
  rating: movie.score ?? 0
})));

const sortParam = computed(() => {
  if (sortBy.value === '年份优先') return 'releaseDate';
  if (sortBy.value === '热度优先') return 'popularity';
  return 'score';
});

const loadMovies = async () => {
  loading.value = true;
  try {
    const res = await queryMoviesApi({
      pageNo: 1,
      pageSize: 36,
      keyword: keyword.value,
      categoryName: selectedCategory.value,
      sortBy: sortParam.value
    });
    rows.value = res.data.code === 0 && res.data.data ? res.data.data.records : [];
  } finally {
    loading.value = false;
  }
};

const resetFilters = () => {
  keyword.value = '';
  selectedCategory.value = '';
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

.library-head h1 {
  max-width: 720px;
  margin: 14px 0 8px;
  font-size: 44px;
  line-height: 1.12;
}

.library-head p {
  max-width: 680px;
  color: var(--dr-muted);
  line-height: 1.7;
}

.library-tools {
  display: grid;
  grid-template-columns: 240px minmax(300px, 1fr) auto;
  gap: 18px;
  align-items: end;
  padding: 18px;
}

.tool-field {
  display: grid;
  gap: 8px;
}

.tool-field > span {
  color: var(--dr-muted);
  font-size: 13px;
  font-weight: 900;
}

.sort-field {
  justify-self: start;
}

.reset-button {
  min-height: 34px;
  border: 1px solid var(--dr-line);
  border-radius: 999px;
  padding: 7px 13px;
  color: var(--dr-text);
  background: #fff;
  cursor: pointer;
  font-weight: 900;
}

.poster-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 18px;
  min-height: 240px;
}

.poster-card {
  display: grid;
  grid-template-rows: auto 1fr;
  min-width: 0;
  border: 1px solid var(--dr-line);
  border-radius: 12px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 14px 34px rgba(15, 17, 21, 0.06);
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.poster-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 20px 44px rgba(15, 17, 21, 0.12);
}

.poster-frame {
  position: relative;
  overflow: hidden;
  aspect-ratio: 2 / 3;
  background: #ece8df;
}

.poster-frame img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.score-badge {
  position: absolute;
  right: 8px;
  top: 8px;
  border-radius: 999px;
  padding: 5px 8px;
  color: #fff;
  background: rgba(15, 17, 21, 0.86);
  font-size: 12px;
  font-weight: 900;
}

.poster-info {
  display: grid;
  gap: 10px;
  padding: 13px;
}

.poster-info h2 {
  margin: 0;
  min-height: 44px;
  font-size: 17px;
  line-height: 1.3;
}

.meta-row {
  display: grid;
  gap: 5px;
  color: var(--dr-muted);
  font-size: 12px;
  line-height: 1.35;
}

.meta-row span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 1120px) {
  .poster-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .library-head,
  .library-tools {
    grid-template-columns: 1fr;
  }

  .sort-field {
    justify-self: stretch;
  }

  .poster-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 560px) {
  .library-head {
    padding: 24px;
  }

  .library-head h1 {
    font-size: 32px;
  }

  .poster-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
  }
}
</style>
