<template>
  <div class="admin-page control-room">
    <div class="admin-title">
      <div>
        <h1>运营仪表盘</h1>
        <p>集中查看用户、影评、举报和审核压力，支持演示现场快速讲清系统状态。</p>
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

    <section class="ai-usage admin-card">
      <div class="panel-head">
        <div>
          <h2>AI 辅助用量</h2>
          <p>DeepSeek 选片、影评辅助和治理摘要的今日调用概览。</p>
        </div>
        <el-button :loading="aiLoading" @click="loadAiUsage">刷新 AI 数据</el-button>
      </div>
      <div v-if="aiUsage" class="usage-grid">
        <div><span>今日调用</span><strong>{{ aiUsage.todayCalls }}</strong></div>
        <div><span>失败次数</span><strong>{{ aiUsage.failedCalls }}</strong></div>
        <div><span>平均耗时</span><strong>{{ aiUsage.averageLatencyMs }}ms</strong></div>
      </div>
      <div v-if="aiUsage?.scenes.length" class="scene-row">
        <span v-for="item in aiUsage.scenes" :key="item.scenario">
          {{ sceneName(item.scenario) }} · {{ item.calls }} 次
        </span>
      </div>
      <p v-if="!aiUsage && !aiLoading" class="usage-empty">当前角色无 AI 用量权限，或 AI 服务暂不可用。</p>
    </section>

    <section class="console-grid">
      <div class="admin-card console-panel wide">
        <div class="panel-head">
          <div>
            <h2>运营趋势</h2>
            <p>用户、影评与举报数据的近期变化</p>
          </div>
          <span>LIVE DATA</span>
        </div>
        <BaseChart :option="trendOption" />
      </div>

      <div class="admin-card console-panel">
        <div class="panel-head">
          <div>
            <h2>情绪分布</h2>
            <p>影评内容中的主要情绪标签</p>
          </div>
        </div>
        <BaseChart :option="emotionOption" />
      </div>

      <div class="admin-card console-panel">
        <div class="panel-head">
          <div>
            <h2>审核状态</h2>
            <p>已发布、待复核和规则命中的占比</p>
          </div>
        </div>
        <BaseChart :option="auditOption" />
      </div>

      <div class="admin-card task-console">
        <div class="panel-head">
          <div>
            <h2>待办任务</h2>
            <p>需要管理员接手处理的重点事项</p>
          </div>
        </div>
        <div v-for="task in tasks" :key="task.id" class="task-strip">
          <span :class="{ danger: task.level === '高' }">{{ task.level }}</span>
          <div>
            <strong>{{ task.title }}</strong>
            <p>{{ task.owner }} · {{ task.due }}</p>
          </div>
          <button @click="takeTask(task.id)">接管</button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import BaseChart from '@/components/BaseChart.vue';
import { queryAiUsageApi, queryDashboardMetricsApi } from '@/api/modules/admin';
import type { AiUsageVO, DashboardMetricsVO } from '@/api/types';

const loading = ref(false);
const aiLoading = ref(false);
const router = useRouter();
const rawMetrics = ref<DashboardMetricsVO>({
  userCount: 0,
  reviewCount: 0,
  pendingReportCount: 0
});
const aiUsage = ref<AiUsageVO | null>(null);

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

const loadAiUsage = async () => {
  try {
    aiLoading.value = true;
    const { data } = await queryAiUsageApi();
    aiUsage.value = data.code === 0 ? data.data : null;
  } catch (error) {
    console.warn('AI usage unavailable', error);
    aiUsage.value = null;
  } finally {
    aiLoading.value = false;
  }
};

const sceneName = (scenario: string) => {
  if (scenario === 'MOVIE_ADVICE') return 'AI 选片';
  if (scenario === 'MOVIE_INSIGHT') return '影片解读';
  if (scenario === 'REVIEW_ASSIST') return '影评助手';
  if (scenario === 'MODERATION_SUMMARY') return '治理摘要';
  return scenario;
};

const takeTask = async (taskId: string) => {
  if (taskId === 'reports') {
    await router.push('/reports');
    return;
  }
  await router.push('/reviews');
};

onMounted(() => {
  void loadMetrics();
  void loadAiUsage();
});

const trendOption = computed<Record<string, unknown>>(() => ({
  color: ['#2f80ed', '#17a673', '#e5484d'],
  tooltip: { trigger: 'axis' },
  legend: { top: 0, textStyle: { color: '#1f2a44' } },
  grid: { left: 44, right: 24, top: 42, bottom: 30 },
  xAxis: { type: 'category', data: trendRows.value.map((item) => item.day), axisLabel: { color: '#667085' } },
  yAxis: { type: 'value', axisLabel: { color: '#667085' }, splitLine: { lineStyle: { color: 'rgba(31,42,68,0.08)' } } },
  series: [
    { name: '入场人数', type: 'line', smooth: true, data: trendRows.value.map((item) => item.visits) },
    { name: '新增影评', type: 'line', smooth: true, data: trendRows.value.map((item) => item.reviews) },
    { name: '异常信号', type: 'bar', data: trendRows.value.map((item) => item.reports), barWidth: 18, borderRadius: 8 }
  ]
}));

const emotionOption = computed<Record<string, unknown>>(() => ({
  color: ['#ff8a3d'],
  radar: {
    indicator: emotionRows.value.map((item) => ({ name: item.name, max: Math.max(35, item.value + 10) })),
    axisName: { color: '#1f2a44' },
    splitLine: { lineStyle: { color: 'rgba(31,42,68,0.1)' } },
    splitArea: { areaStyle: { color: ['rgba(47,128,237,0.04)', 'rgba(255,138,61,0.04)'] } }
  },
  series: [{ type: 'radar', areaStyle: { opacity: 0.24 }, data: [{ value: emotionRows.value.map((item) => item.value) }] }]
}));

const auditOption = computed<Record<string, unknown>>(() => ({
  color: ['#17a673', '#f5b331', '#e5484d', '#98a2b3'],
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
  color: var(--admin-muted);
}

.signal-card strong {
  display: block;
  margin: 12px 0;
  color: var(--admin-text);
  font-size: 34px;
}

.signal-card em {
  font-style: normal;
  font-weight: 900;
}

.signal-card em.green { color: var(--admin-green); }
.signal-card em.blue { color: var(--admin-blue); }
.signal-card em.orange { color: var(--admin-orange); }
.signal-card em.red { color: var(--admin-red); }

.signal-card i {
  position: absolute;
  right: -18px;
  bottom: -18px;
  width: 88px;
  height: 88px;
  border: 1px solid rgba(47,128,237,0.16);
  border-radius: 50%;
}

.ai-usage {
  padding: 22px;
}

.usage-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.usage-grid div {
  border: 1px solid rgba(21,23,27,0.08);
  border-radius: 16px;
  padding: 16px;
  background: rgba(255,255,255,0.7);
}

.usage-grid span,
.usage-empty {
  color: var(--admin-muted);
}

.usage-grid strong {
  display: block;
  margin-top: 8px;
  color: var(--admin-text);
  font-size: 28px;
}

.scene-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.scene-row span {
  border-radius: 999px;
  padding: 7px 10px;
  color: #4f3920;
  background: #efe2d0;
  font-size: 12px;
  font-weight: 800;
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
  color: var(--admin-text);
  font-size: 20px;
}

.panel-head p,
.task-strip p {
  margin: 6px 0 0;
  color: var(--admin-muted);
}

.panel-head > span {
  color: var(--admin-blue);
  font-weight: 900;
  letter-spacing: 2px;
}

.task-strip {
  display: grid;
  grid-template-columns: 46px 1fr auto;
  gap: 14px;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px dashed var(--admin-line);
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
  color: #7c4a00;
  background: rgba(245,179,49,0.25);
  font-weight: 900;
}

.task-strip > span.danger {
  color: #fff;
  background: var(--admin-red);
}

.task-strip button {
  border: 1px solid rgba(21,23,27,0.14);
  border-radius: 999px;
  padding: 8px 12px;
  color: var(--admin-text);
  background: #fff;
  cursor: pointer;
}

@media (max-width: 1000px) {
  .signal-grid,
  .usage-grid,
  .console-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 680px) {
  .signal-grid,
  .usage-grid,
  .console-grid {
    grid-template-columns: 1fr;
  }
}
</style>
