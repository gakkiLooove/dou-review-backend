<template>
  <div class="admin-page reel-page">
    <div class="admin-title">
      <div>
        <h1>影评胶片库</h1>
        <p>每一条影评都是一段胶片：可精选、可复核、可封存。</p>
      </div>
      <el-input v-model="keyword" placeholder="搜索胶片标题 / 电影 / 作者" clearable style="max-width: 340px" />
    </div>

    <section class="reel-summary">
      <div class="admin-card summary-card"><span>公开胶片</span><strong>2,418</strong></div>
      <div class="admin-card summary-card"><span>剧透封条</span><strong>126</strong></div>
      <div class="admin-card summary-card"><span>待复核</span><strong>37</strong></div>
    </section>

    <el-card class="admin-card table-card" shadow="never">
      <el-table :data="filteredRows" row-key="id">
        <el-table-column prop="title" label="梦票标题" min-width="220" />
        <el-table-column prop="movie" label="放映间" width="150" />
        <el-table-column prop="author" label="观众" width="140" />
        <el-table-column label="情绪" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.emotion }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rating" label="星光" width="90" />
        <el-table-column label="风险" width="120">
          <template #default="{ row }">
            <el-tag :type="row.sensitive === '无' ? 'success' : 'warning'">{{ row.sensitive }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="spoiler" label="封条" width="90" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === '已发布' ? 'success' : 'danger'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default>
            <el-button link type="primary">置顶放映</el-button>
            <el-button link>复核</el-button>
            <el-button link type="danger">封存</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { reviewRows } from '@/mock/governance';

const keyword = ref('');
const filteredRows = computed(() => reviewRows.filter((row) => {
  const text = `${row.title}${row.movie}${row.author}`;
  return !keyword.value || text.includes(keyword.value);
}));
</script>

<style scoped>
.reel-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.summary-card {
  padding: 20px;
}

.summary-card span {
  color: rgba(234,244,255,0.62);
}

.summary-card strong {
  display: block;
  margin-top: 10px;
  color: #fff;
  font-size: 30px;
}

.table-card {
  overflow: hidden;
  padding: 6px;
}

.table-card :deep(.el-card__body) {
  background: transparent;
}

.table-card :deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: rgba(125,211,252,0.08);
  --el-table-text-color: #eaf4ff;
  --el-table-header-text-color: #fff;
  --el-table-border-color: rgba(125,211,252,0.14);
}

@media (max-width: 760px) {
  .reel-summary {
    grid-template-columns: 1fr;
  }
}
</style>
