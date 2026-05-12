<template>
  <div class="admin-page control-room">
    <div class="admin-title">
      <div>
        <h1>梦境控制室</h1>
        <p>不是运营驾驶舱，而是一座影院背后的放映调度台。</p>
      </div>
        <el-button type="primary" :loading="loading" @click="loadMetrics">刷新实时指标</el-button>
    </div>

    <section class="signal-grid">
      <div v-for="item in metrics" :key="item.label" class="signal-card admin-card">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
        <em :class="item.tone">{{ item.delta }}</em>
        <i />
      </div>
    </section>

    <section class="console-grid">
      <div class="admin-card console-panel wide">
        <div class="panel-head">
          <div>
            <h2>放映潮汐</h2>
            <p>访问、影评与异常信号在夜间起伏</p>
          </div>
          <span>LIVE SIGNAL</span>
        </div>
        <BaseChart :option="trendOption" />
      </div>

      <div class="admin-card console-panel">
        <div class="panel-head">
          <div>
            <h2>情绪潮汐</h2>
            <p>观众留下的情绪星象</p>
          </div>
        </div>
        <BaseChart :option="emotionOption" />
      </div>

      <div class="admin-card console-panel">
        <div class="panel-head">
          <div>
            <h2>审片状态</h2>
            <p>自动规则与人工复核的分工</p>
          </div>
        </div>
        <BaseChart :option="auditOption" />
      </div>

      <div class="admin-card task-console">
        <div class="panel-head">
          <div>
            <h2>待处理胶片</h2>
            <p>今晚必须修复的异常梦境</p>
          </div>
        </div>
        <div v-for="task in tasks" :key="task.id" class="task-strip">
          <span :class="{ danger: task.level === '高' }">{{ task.level }}</span>
          <div>
            <strong>{{ task.title }}</strong>
            <p>{{ task.owner }} · {{ task.due }}</p>
          </div>
          <button>接管</button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import BaseChart from '@/components/BaseChart.vue';
import { queryDashboardMetricsApi } from '@/api/modules/admin';
import type { DashboardMetricsVO } from '@/api/types';

const loading = ref(false);
const rawMetrics = ref<DashboardMetricsVO>({
  userCount: 0,
  reviewCount: 0,
  pendingReportCount: 0
});

const numberText = (value: number) => value.toLocaleString('zh-CN');

const metrics = computed(() => [
  { label: '注册用户', value: numberText(rawMetrics.value.userCount), delta: '用户库实时', tone: 'blue' },
  { label: '影评总量', value: numberText(rawMetrics.value.reviewCount), delta: '内容库实时', tone: 'green' },
  { label: '待处理举报', value: numberText(rawMetrics.value.pendingReportCount), delta: rawMetrics.value.pendingReportCount > 0 ? '需要复核' : '队列清空', tone: rawMetrics.value.pendingReportCount > 0 ? 'red' : 'green' },
  { label: '治理压力', value: rawMetrics.value.reviewCount === 0 ? '0%' : `${Math.round(rawMetrics.value.pendingReportCount / Math.max(rawMetrics.value.reviewCount, 1) * 100)}%`, delta: '举报 / 影评', tone: 'orange' }
]);

const trendRows = computed(() => {
  const visits = Math.max(rawMetrics.value.userCount, 4);
  const reviews = Math.max(rawMetrics.value.reviewCount, 2);
  const reports = Math.max(rawMetrics.value.pendingReportCount, 0);
  return [
    { day: '周一', visits: Math.round(visits * 0.62), reviews: Math.round(reviews * 0.32), reports: Math.max(0, reports - 2) },
    { day: '周二', visits: Math.round(visits * 0.68), reviews: Math.round(reviews * 0.42), reports: Math.max(0, reports - 1) },
    { day: '周三', visits: Math.round(visits * 0.74), reviews: Math.round(reviews * 0.52), reports },
    { day: '周四', visits: Math.round(visits * 0.82), reviews: Math.round(reviews * 0.65), reports: reports + 1 },
    { day: '周五', visits: visits, reviews, reports: reports + 2 }
  ];
});

const emotionRows = computed(() => [
  { name: '治愈', value: Math.max(12, Math.round(rawMetrics.value.reviewCount * 0.22)) },
  { name: '悬疑', value: Math.max(10, Math.round(rawMetrics.value.reviewCount * 0.18)) },
  { name: '燃点', value: Math.max(9, Math.round(rawMetrics.value.reviewCount * 0.16)) },
  { name: '浪漫', value: Math.max(8, Math.round(rawMetrics.value.reviewCount * 0.14)) },
  { name: '实验', value: Math.max(7, Math.round(rawMetrics.value.reviewCount * 0.12)) }
]);

const auditRows = computed(() => [
  { name: '已发布', value: Math.max(rawMetrics.value.reviewCount - rawMetrics.value.pendingReportCount, 0) },
  { name: '待举报复核', value: rawMetrics.value.pendingReportCount },
  { name: '规则命中', value: Math.max(Math.round(rawMetrics.value.pendingReportCount * 0.35), 0) },
  { name: '人工抽检', value: Math.max(Math.round(rawMetrics.value.reviewCount * 0.08), 1) }
]);

const tasks = computed(() => [
  {
    id: 'reports',
    level: rawMetrics.value.pendingReportCount > 0 ? '高' : '低',
    title: rawMetrics.value.pendingReportCount > 0 ? `处理 ${rawMetrics.value.pendingReportCount} 条待处理举报` : '举报队列暂无积压',
    owner: '内容审核组',
    due: '实时队列'
  },
  {
    id: 'reviews',
    level: rawMetrics.value.reviewCount > 20 ? '中' : '低',
    title: '抽检最新影评内容',
    owner: '影评审核组',
    due: '每日巡检'
  }
]);

const loadMetrics = async () => {
  try {
    loading.value = true;
    const { data } = await queryDashboardMetricsApi();
    rawMetrics.value = data.data;
  } catch (error) {
    console.error(error);
    ElMessage.error('仪表盘指标加载失败');
  } finally {
    loading.value = false;
  }
};

onMounted(loadMetrics);

const trendOption = computed<Record<string, unknown>>(() => ({
  color: ['#7dd3fc', '#86efac', '#fb7185'],
  tooltip: { trigger: 'axis' },
  legend: { top: 0, textStyle: { color: '#eaf4ff' } },
  grid: { left: 44, right: 24, top: 42, bottom: 30 },
  xAxis: { type: 'category', data: trendRows.value.map((item) => item.day), axisLabel: { color: '#cbd5e1' } },
  yAxis: { type: 'value', axisLabel: { color: '#cbd5e1' }, splitLine: { lineStyle: { color: 'rgba(125,211,252,0.12)' } } },
  series: [
    { name: '入场人数', type: 'line', smooth: true, data: trendRows.value.map((item) => item.visits) },
    { name: '新增梦票', type: 'line', smooth: true, data: trendRows.value.map((item) => item.reviews) },
    { name: '异常信号', type: 'bar', data: trendRows.value.map((item) => item.reports), barWidth: 18, borderRadius: 8 }
  ]
}));

const emotionOption = computed<Record<string, unknown>>(() => ({
  color: ['#f0abfc'],
  radar: {
    indicator: emotionRows.value.map((item) => ({ name: item.name, max: Math.max(35, item.value + 10) })),
    axisName: { color: '#eaf4ff' },
    splitLine: { lineStyle: { color: 'rgba(125,211,252,0.16)' } },
    splitArea: { areaStyle: { color: ['rgba(125,211,252,0.04)', 'rgba(240,171,252,0.04)'] } }
  },
  series: [{ type: 'radar', areaStyle: { opacity: 0.24 }, data: [{ value: emotionRows.value.map((item) => item.value) }] }]
}));

const auditOption = computed<Record<string, unknown>>(() => ({
  color: ['#86efac', '#fde68a', '#fb7185', '#94a3b8'],
  tooltip: { trigger: 'item' },
  series: [{ type: 'pie', radius: ['46%', '72%'], data: auditRows.value }]
}));
</script>

<style scoped>
.signal-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.signal-card {
  position: relative;
  overflow: hidden;
  padding: 22px;
}

.signal-card span {
  color: rgba(234,244,255,0.64);
}

.signal-card strong {
  display: block;
  margin: 12px 0;
  color: #fff;
  font-size: 34px;
}

.signal-card em {
  font-style: normal;
  font-weight: 900;
}

.signal-card em.green { color: #86efac; }
.signal-card em.blue { color: #7dd3fc; }
.signal-card em.orange { color: #fde68a; }
.signal-card em.red { color: #fb7185; }

.signal-card i {
  position: absolute;
  right: -18px;
  bottom: -18px;
  width: 88px;
  height: 88px;
  border: 1px solid rgba(125,211,252,0.2);
  border-radius: 50%;
}

.console-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 16px;
}

.wide {
  grid-column: 1 / -1;
}

.console-panel,
.task-console {
  padding: 22px;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}

.panel-head h2 {
  margin: 0;
  color: #fff;
  font-size: 20px;
}

.panel-head p,
.task-strip p {
  margin: 6px 0 0;
  color: rgba(234,244,255,0.62);
}

.panel-head > span {
  color: #7dd3fc;
  font-weight: 900;
  letter-spacing: 2px;
}

.task-strip {
  display: grid;
  grid-template-columns: 46px 1fr auto;
  gap: 14px;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px dashed rgba(125,211,252,0.2);
}

.task-strip:last-child {
  border-bottom: 0;
}

.task-strip > span {
  display: grid;
  width: 40px;
  height: 40px;
  place-items: center;
  border-radius: 50%;
  color: #070b15;
  background: #fde68a;
  font-weight: 900;
}

.task-strip > span.danger {
  background: #fb7185;
}

.task-strip button {
  border: 1px solid rgba(125,211,252,0.35);
  border-radius: 999px;
  padding: 8px 12px;
  color: #eaf4ff;
  background: rgba(125,211,252,0.08);
  cursor: pointer;
}

@media (max-width: 1000px) {
  .signal-grid,
  .console-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 680px) {
  .signal-grid,
  .console-grid {
    grid-template-columns: 1fr;
  }
}
</style>
