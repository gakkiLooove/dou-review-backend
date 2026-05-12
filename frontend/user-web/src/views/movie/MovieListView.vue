<template>
  <div class="film-library page-shell">
    <section class="library-head dream-panel">
      <div>
        <span class="kicker">FILM VAULT</span>
        <h1>胶片库</h1>
        <p>这里不是商品列表，是一排等待被点亮的梦境胶片。</p>
      </div>
      <el-input v-model="keyword" placeholder="寻找一卷胶片" clearable />
    </section>

    <section class="library-tools dream-panel">
      <div class="emotion-tags">
        <button
          v-for="emotion in emotionOptions"
          :key="emotion.key"
          :class="{ active: selectedEmotion === emotion.label }"
          :style="{ '--tag': emotion.tone }"
          @click="selectedEmotion = selectedEmotion === emotion.label ? '' : emotion.label"
        >
          {{ emotion.label }}
        </button>
      </div>
      <el-segmented v-model="sortBy" :options="['评分优先', '热度优先', '年份优先']" />
    </section>

    <section class="vault-grid">
      <RouterLink v-for="movie in sortedMovies" :key="movie.id" :to="`/movies/${movie.id}`" class="vault-card">
        <img :src="movie.poster" :alt="movie.title" />
        <div class="vault-info">
          <span>{{ movie.emotionLabel }} 房间</span>
          <h2>{{ movie.title }}</h2>
          <p>{{ movie.quote }}</p>
          <strong>{{ movie.genre.join(' / ') }} · ★ {{ movie.rating }}</strong>
        </div>
      </RouterLink>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { emotionOptions, movies } from '@/mock/movies';

const keyword = ref('');
const selectedEmotion = ref('');
const sortBy = ref('评分优先');

const sortedMovies = computed(() => {
  const list = movies.filter((movie) => {
    const hitKeyword = !keyword.value || movie.title.includes(keyword.value);
    const hitEmotion = !selectedEmotion.value || movie.emotionLabel === selectedEmotion.value;
    return hitKeyword && hitEmotion;
  });
  return [...list].sort((a, b) => {
    if (sortBy.value === '热度优先') return b.heat - a.heat;
    if (sortBy.value === '年份优先') return b.year - a.year;
    return b.rating - a.rating;
  });
});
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
