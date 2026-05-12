<template>
  <div class="admin-page anomaly-page">
    <div class="admin-title">
      <div>
        <h1>异常梦境处理台</h1>
        <p>把剧透、引战和异常行为当作故障胶片来修复。</p>
      </div>
      <el-segmented v-model="status" :options="['全部', '待处理', '处理中', '待复核']" />
    </div>

    <section class="anomaly-board">
      <article v-for="item in filteredRows" :key="item.id" class="anomaly-card admin-card">
        <div class="perforation" />
        <div class="report-top">
          <div>
            <span class="case-no">FAULT #{{ item.id }}</span>
            <h2>{{ item.target }}</h2>
          </div>
          <span class="risk" :class="item.risk === '高' ? 'risk-high' : 'risk-mid'">{{ item.risk }}风险</span>
        </div>
        <p>{{ item.summary }}</p>
        <div class="report-meta">
          <span>{{ item.type }}</span>
          <span>举报人：{{ item.reporter }}</span>
          <span>{{ item.createdAt }}</span>
          <strong>{{ item.status }}</strong>
        </div>
        <div class="actions">
          <button class="repair">修复梦境</button>
          <button>贴封条</button>
          <button>查看证据</button>
        </div>
      </article>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { reportRows } from '@/mock/governance';

const status = ref('全部');
const filteredRows = computed(() => status.value === '全部' ? reportRows : reportRows.filter((item) => item.status === status.value));
</script>

<style scoped>
.anomaly-board {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.anomaly-card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
  min-height: 360px;
  padding: 22px 22px 22px 40px;
}

.perforation {
  position: absolute;
  top: 16px;
  bottom: 16px;
  left: 14px;
  width: 10px;
  background: repeating-linear-gradient(180deg, rgba(234,244,255,0.48) 0 8px, transparent 8px 16px);
}

.report-top {
  display: flex;
  justify-content: space-between;
  gap: 14px;
}

.case-no {
  color: #7dd3fc;
  font-weight: 900;
  letter-spacing: 1px;
}

.anomaly-card h2 {
  margin: 10px 0 0;
  color: #fff;
  font-size: 20px;
  line-height: 1.4;
}

.anomaly-card p {
  flex: 1;
  margin: 0;
  color: rgba(234,244,255,0.7);
  line-height: 1.8;
}

.risk {
  align-self: flex-start;
  border-radius: 999px;
  padding: 6px 10px;
  white-space: nowrap;
  font-weight: 900;
}

.report-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  color: rgba(234,244,255,0.62);
  font-size: 13px;
}

.report-meta span {
  border: 1px dashed rgba(125,211,252,0.28);
  border-radius: 999px;
  padding: 6px 10px;
}

.report-meta strong {
  color: #fde68a;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.actions button {
  border: 1px solid rgba(125,211,252,0.34);
  border-radius: 999px;
  padding: 9px 12px;
  color: #eaf4ff;
  background: rgba(125,211,252,0.08);
  cursor: pointer;
  font-weight: 800;
}

.actions .repair {
  color: #070b15;
  background: linear-gradient(135deg, #7dd3fc, #86efac);
}

@media (max-width: 1100px) {
  .anomaly-board {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .anomaly-board {
    grid-template-columns: 1fr;
  }
}
</style>
