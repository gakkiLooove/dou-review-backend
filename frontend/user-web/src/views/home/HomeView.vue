<template>
  <div class="dream-home page-shell" :style="{ '--accent': activeEmotion.tone }">
    <section class="entrance dream-panel">
      <div class="screen-light" />
      <div class="star star-a" />
      <div class="star star-b" />
      <div class="star star-c" />

      <div class="entrance-copy">
        <span class="kicker">今晚不按类型选片，按心情入场</span>
        <h1>梦境影院</h1>
        <p>{{ activeEmotion.copy }}</p>
        <div class="dream-actions">
          <button class="primary-dream" @click="$router.push('/search')">走进梦境走廊</button>
          <button class="ghost-dream" @click="$router.push('/reviews/new')">写一张观影梦票</button>
        </div>
      </div>

      <div class="bubble-stage" aria-label="情绪气泡">
        <button
          v-for="(emotion, index) in emotionOptions"
          :key="emotion.key"
          class="emotion-bubble"
          :class="{ active: selectedEmotion === emotion.key }"
          :style="{ '--bubble': emotion.tone, '--delay': `${index * -0.7}s`, '--x': bubblePoints[index].x, '--y': bubblePoints[index].y }"
          @click="selectedEmotion = emotion.key"
        >
          <span>{{ emotion.label }}</span>
        </button>
      </div>

      <RouterLink :to="`/movies/${featuredMovie.id}`" class="now-showing ticket">
        <span class="ticket-label">NOW DREAMING</span>
        <img :src="featuredMovie.poster" :alt="featuredMovie.title" />
        <div>
          <strong>{{ featuredMovie.title }}</strong>
          <p>{{ featuredMovie.quote }}</p>
          <em>凭 {{ featuredMovie.emotionLabel }} 入场 · ★ {{ featuredMovie.rating }}</em>
        </div>
      </RouterLink>
    </section>

    <section class="floating-reviews">
      <div class="section-title">
        <div>
          <h2>漂浮影评</h2>
          <p>观众离场前留在半空中的句子</p>
        </div>
      </div>
      <div class="note-field">
        <article
          v-for="(review, index) in featuredReviews"
          :key="review.id"
          class="paper-note"
          :style="{ '--r': `${noteRotations[index]}deg` }"
        >
          <span>{{ review.emotionLabel }}</span>
          <h3>{{ review.title }}</h3>
          <p>{{ review.excerpt }}</p>
          <strong>{{ review.likes }} 次共鸣</strong>
        </article>
      </div>
    </section>

    <section class="dream-program">
      <div class="section-title">
        <div>
          <h2>今日梦境放映</h2>
          <p>每一部电影都是一间情绪房间</p>
        </div>
        <button class="text-link" @click="$router.push('/movies')">查看全部胶片</button>
      </div>
      <div class="room-grid">
        <RouterLink v-for="movie in movies" :key="movie.id" :to="`/movies/${movie.id}`" class="room-card">
          <img :src="movie.poster" :alt="movie.title" />
          <div class="room-glow" />
          <div class="room-info">
            <span>{{ movie.emotionLabel }} 房间</span>
            <h3>{{ movie.title }}</h3>
            <p>{{ movie.genre.join(' / ') }} · {{ movie.year }}</p>
          </div>
        </RouterLink>
      </div>
    </section>

    <section class="private-list dream-panel">
      <div>
        <span class="kicker">PRIVATE REEL</span>
        <h2>私人片单不是推荐算法，是今晚的月光路线</h2>
      </div>
      <div class="reel-track">
        <span v-for="movie in rankedMovies" :key="movie.id">◌ {{ movie.title }} / {{ movie.emotionLabel }}</span>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { emotionOptions, getMoviesByEmotion, movies, type EmotionKey } from '@/mock/movies';
import { featuredReviews } from '@/mock/reviews';

const selectedEmotion = ref<EmotionKey>('heal');
const bubblePoints = [
  { x: '8%', y: '14%' },
  { x: '58%', y: '6%' },
  { x: '32%', y: '36%' },
  { x: '72%', y: '36%' },
  { x: '14%', y: '62%' },
  { x: '52%', y: '70%' }
];
const noteRotations = [-3, 2.6, -1.5];

const activeEmotion = computed(() => emotionOptions.find((item) => item.key === selectedEmotion.value) ?? emotionOptions[0]);
const featuredMovie = computed(() => getMoviesByEmotion(selectedEmotion.value)[0] ?? movies[0]);
const rankedMovies = computed(() => [...movies].sort((a, b) => b.rating - a.rating).slice(0, 5));
</script>

<style scoped>
.dream-home {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.entrance {
  min-height: calc(100vh - 132px);
  padding: clamp(28px, 5vw, 56px);
}

.screen-light {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at 58% 24%, color-mix(in srgb, var(--accent) 30%, transparent), transparent 32%),
    conic-gradient(from 238deg at 72% 10%, transparent 0deg, rgba(255,255,255,0.16) 18deg, transparent 36deg);
  opacity: 0.9;
}

.star {
  position: absolute;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #fff;
  box-shadow: 0 0 18px #fff;
}

.star-a { left: 20%; top: 18%; }
.star-b { right: 18%; top: 28%; }
.star-c { left: 52%; bottom: 18%; }

.entrance-copy {
  position: relative;
  z-index: 2;
  max-width: 520px;
  padding-top: 40px;
}

.kicker {
  display: inline-flex;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  padding: 8px 13px;
  color: #cffafe;
  background: rgba(255, 255, 255, 0.08);
  font-size: 13px;
  font-weight: 800;
}

.entrance h1 {
  margin: 22px 0 14px;
  font-size: clamp(58px, 11vw, 132px);
  line-height: 0.9;
  letter-spacing: 0;
  text-shadow: 0 0 34px color-mix(in srgb, var(--accent) 55%, transparent);
}

.entrance p {
  max-width: 520px;
  color: rgba(248, 251, 255, 0.76);
  font-size: 18px;
  line-height: 1.9;
}

.dream-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}

.primary-dream,
.ghost-dream,
.text-link {
  border: 0;
  cursor: pointer;
  font-weight: 900;
}

.primary-dream {
  border-radius: 999px;
  padding: 14px 20px;
  color: #090814;
  background: linear-gradient(135deg, var(--accent), #fff);
  box-shadow: 0 0 34px color-mix(in srgb, var(--accent) 45%, transparent);
}

.ghost-dream {
  border: 1px solid rgba(255,255,255,0.2);
  border-radius: 999px;
  padding: 14px 20px;
  color: #fff;
  background: rgba(255,255,255,0.08);
}

.bubble-stage {
  position: absolute;
  z-index: 3;
  inset: 80px 34px 150px 48%;
}

.emotion-bubble {
  position: absolute;
  left: var(--x);
  top: var(--y);
  display: grid;
  width: clamp(86px, 10vw, 132px);
  aspect-ratio: 1;
  place-items: center;
  border: 1px solid rgba(255,255,255,0.34);
  border-radius: 50%;
  color: #fff;
  background:
    radial-gradient(circle at 32% 24%, rgba(255,255,255,0.85), transparent 18%),
    radial-gradient(circle at 50% 58%, color-mix(in srgb, var(--bubble) 80%, transparent), rgba(255,255,255,0.08));
  box-shadow: 0 0 36px color-mix(in srgb, var(--bubble) 52%, transparent);
  cursor: pointer;
  animation: floaty 4.6s ease-in-out infinite;
  animation-delay: var(--delay);
}

.emotion-bubble.active {
  transform: scale(1.08);
  outline: 3px solid rgba(255, 255, 255, 0.34);
}

.emotion-bubble span {
  font-size: 18px;
  font-weight: 900;
}

.now-showing {
  position: absolute;
  z-index: 4;
  right: clamp(24px, 6vw, 72px);
  bottom: 34px;
  display: grid;
  grid-template-columns: 96px minmax(0, 1fr);
  gap: 16px;
  width: min(480px, calc(100% - 48px));
  padding: 18px;
  transition: transform 0.25s ease;
}

.now-showing:hover {
  transform: translateY(-8px) rotate(-1deg);
}

.ticket-label {
  position: absolute;
  top: -13px;
  left: 22px;
  border-radius: 999px;
  padding: 5px 10px;
  color: #090814;
  background: var(--dream-gold);
  font-size: 12px;
  font-weight: 900;
}

.now-showing img {
  width: 96px;
  height: 126px;
  border-radius: 10px;
  object-fit: cover;
}

.now-showing strong {
  display: block;
  font-size: 22px;
}

.now-showing p {
  margin: 8px 0;
  color: rgba(49, 37, 19, 0.72);
  line-height: 1.5;
}

.now-showing em {
  color: #7c2d12;
  font-style: normal;
  font-weight: 800;
}

.note-field {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.paper-note {
  --r: 0deg;
  min-height: 250px;
  border-radius: 18px;
  padding: 24px;
  color: var(--paper-ink);
  background:
    linear-gradient(90deg, rgba(49,37,19,0.08) 1px, transparent 1px),
    linear-gradient(var(--paper), #fff1bd);
  background-size: 26px 26px, auto;
  box-shadow: 0 18px 45px rgba(0, 0, 0, 0.24);
  transform: rotate(var(--r));
  transition: transform 0.25s ease;
}

.paper-note:hover {
  transform: rotate(0deg) translateY(-8px);
}

.paper-note span {
  color: #7c2d12;
  font-weight: 900;
}

.paper-note h3 {
  margin: 14px 0 10px;
  font-size: 22px;
}

.paper-note p {
  line-height: 1.8;
}

.paper-note strong {
  color: #854d0e;
}

.text-link {
  color: #cffafe;
  background: transparent;
}

.room-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.room-card {
  position: relative;
  min-height: 360px;
  overflow: hidden;
  border: 1px solid rgba(255,255,255,0.14);
  border-radius: 24px;
  background: #11172b;
  transform-style: preserve-3d;
  transition: transform 0.25s ease, border-color 0.25s ease;
}

.room-card:hover {
  border-color: rgba(255,255,255,0.42);
  transform: translateY(-8px) rotateX(2deg);
}

.room-card img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0.78;
}

.room-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 12%, rgba(9,8,20,0.34), rgba(9,8,20,0.94));
}

.room-info {
  position: absolute;
  inset: auto 18px 18px;
}

.room-info span {
  color: #cffafe;
  font-weight: 900;
}

.room-info h3 {
  margin: 10px 0 8px;
  font-size: 26px;
}

.room-info p {
  color: rgba(248,251,255,0.72);
}

.private-list {
  display: grid;
  grid-template-columns: 0.8fr 1.2fr;
  gap: 24px;
  padding: 28px;
}

.private-list h2 {
  margin: 14px 0 0;
  font-size: 28px;
}

.reel-track {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-content: center;
}

.reel-track span {
  border: 1px dashed rgba(253, 230, 138, 0.5);
  border-radius: 999px;
  padding: 10px 14px;
  color: #fef3c7;
  background: rgba(253, 230, 138, 0.08);
}

@media (max-width: 980px) {
  .bubble-stage {
    position: relative;
    inset: auto;
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 14px;
    margin: 28px 0 160px;
  }

  .emotion-bubble {
    position: static;
    width: 100%;
  }

  .note-field,
  .room-grid,
  .private-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 620px) {
  .entrance {
    min-height: auto;
    padding: 24px;
  }

  .bubble-stage {
    grid-template-columns: repeat(2, 1fr);
  }

  .now-showing {
    position: relative;
    right: auto;
    bottom: auto;
    grid-template-columns: 72px 1fr;
    width: 100%;
    margin-top: 22px;
  }

  .now-showing img {
    width: 72px;
    height: 98px;
  }
}
</style>
