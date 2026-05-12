<template>
  <div class="corridor page-shell">
    <section class="corridor-hero dream-panel">
      <div>
        <span class="kicker">DREAM CORRIDOR</span>
        <h1>梦境走廊</h1>
        <p>每个筛选条件都是一扇门。推开它，找到今晚真正想进入的放映间。</p>
      </div>
      <el-input v-model="keyword" size="large" placeholder="说出一段电影、导演或梦境关键词" clearable />
    </section>

    <section class="door-panel dream-panel">
      <div class="door-row">
        <el-select v-model="genre" placeholder="类型门牌" clearable>
          <el-option v-for="item in genres" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="year" placeholder="年份胶片" clearable>
          <el-option v-for="item in years" :key="item" :label="item" :value="item" />
        </el-select>
        <div class="score-scale">
          <span>心跳刻度</span>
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
        <RouterLink v-for="movie in filteredMovies" :key="movie.id" :to="`/movies/${movie.id}`" class="archive-card">
          <div class="archive-poster"><img :src="movie.poster" :alt="movie.title" /></div>
          <div>
            <span class="emotion-chip">{{ movie.emotionLabel }} 档案</span>
            <h2>{{ movie.title }}</h2>
            <p>{{ movie.synopsis }}</p>
            <strong>{{ movie.genre.join(' / ') }} · {{ movie.year }} · {{ movie.director }}</strong>
          </div>
        </RouterLink>
        <div v-if="filteredMovies.length === 0" class="empty-dream dream-panel">
          <h2>这条走廊暂时没有放映</h2>
          <p>减少一两个门牌，梦境会重新亮起来。</p>
        </div>
      </div>
      <aside class="side-map dream-panel">
        <h3>墙上的涂鸦</h3>
        <button v-for="item in hotKeywords" :key="item" @click="keyword = item">{{ item }}</button>
        <h3>隐藏门牌</h3>
        <button v-for="item in recommendedTags" :key="item" @click="genre = item">{{ item }}</button>
      </aside>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { emotionOptions, movies } from '@/mock/movies';

const keyword = ref('');
const genre = ref('');
const year = ref<number | ''>('');
const ratingRange = ref<[number, number]>([7, 10]);
const selectedEmotions = ref<string[]>([]);

const genres = ['科幻', '悬疑', '剧情', '动画', '爱情', '音乐', '家庭'];
const years = [2026, 2025, 2024, 2017, 2016, 2014];
const hotKeywords = ['星际穿越', '反转', '亲情', '音乐', '高分'];
const recommendedTags = ['科幻', '悬疑', '动画', '剧情'];

const filteredMovies = computed(() => movies.filter((movie) => {
  const hitKeyword = !keyword.value || `${movie.title}${movie.originalTitle}${movie.director}${movie.synopsis}`.includes(keyword.value);
  const hitGenre = !genre.value || movie.genre.includes(genre.value);
  const hitYear = !year.value || movie.year === year.value;
  const hitRating = movie.rating >= ratingRange.value[0] && movie.rating <= ratingRange.value[1];
  const hitEmotion = selectedEmotions.value.length === 0 || selectedEmotions.value.includes(movie.emotionLabel);
  return hitKeyword && hitGenre && hitYear && hitRating && hitEmotion;
}));

const toggleEmotion = (label: string) => {
  const index = selectedEmotions.value.indexOf(label);
  if (index >= 0) {
    selectedEmotions.value.splice(index, 1);
    return;
  }
  selectedEmotions.value.push(label);
};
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
  align-items: end;
  min-height: 360px;
  padding: 36px;
  background:
    linear-gradient(90deg, rgba(125,211,252,0.12) 1px, transparent 1px),
    radial-gradient(circle at 68% 18%, rgba(240,171,252,0.22), transparent 30%),
    rgba(12,15,31,0.78);
  background-size: 88px 88px, auto, auto;
}

.kicker {
  color: #cffafe;
  font-weight: 900;
  letter-spacing: 2px;
}

.corridor-hero h1 {
  margin: 16px 0 12px;
  font-size: clamp(52px, 9vw, 112px);
  line-height: 0.9;
}

.corridor-hero p {
  max-width: 640px;
  color: rgba(248,251,255,0.72);
  line-height: 1.8;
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
  color: #fef3c7;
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
  border-radius: 18px 18px 4px 4px;
  padding: 16px 18px;
  color: #fff;
  background:
    linear-gradient(180deg, color-mix(in srgb, var(--door) 28%, transparent), rgba(255,255,255,0.06));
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
  margin: 0 0 12px;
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
  .archive-card {
    grid-template-columns: 1fr;
  }

  .archive-card img {
    width: 100%;
    height: 250px;
  }
}
</style>
