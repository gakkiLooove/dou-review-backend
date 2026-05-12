<template>
  <div class="admin-page">
    <div class="admin-title">
      <div>
        <h1>内容管理</h1>
        <p>维护电影资料、情绪标签、推荐位和上下架状态</p>
      </div>
      <el-button type="primary">新增电影</el-button>
    </div>

    <section class="content-grid">
      <article v-for="movie in movies" :key="movie.id" class="movie-admin-card admin-card">
        <img :src="movie.poster" :alt="movie.title" />
        <div>
          <div class="topline">
            <el-tag>{{ movie.emotionLabel }}</el-tag>
            <strong>{{ movie.rating }}</strong>
          </div>
          <h2>{{ movie.title }}</h2>
          <p>{{ movie.genre.join(' / ') }} · {{ movie.year }} · {{ movie.director }}</p>
          <div class="ops">
            <el-button size="small">编辑</el-button>
            <el-button size="small">推荐位</el-button>
            <el-button size="small" type="danger" plain>下架</el-button>
          </div>
        </div>
      </article>
    </section>
  </div>
</template>

<script setup lang="ts">
import { movies } from '@/mock/movies';
</script>

<style scoped>
.content-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.movie-admin-card {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 16px;
  padding: 16px;
}

.movie-admin-card img {
  width: 120px;
  height: 160px;
  border-radius: 8px;
  object-fit: cover;
}

.topline,
.ops {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: space-between;
}

.topline strong {
  color: #b54708;
  font-size: 22px;
}

.movie-admin-card h2 {
  margin: 14px 0 8px;
  font-size: 18px;
}

.movie-admin-card p {
  color: #667085;
  line-height: 1.6;
}

.ops {
  flex-wrap: wrap;
  justify-content: flex-start;
}

@media (max-width: 1100px) {
  .content-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
