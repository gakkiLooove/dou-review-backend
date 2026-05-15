<template>
  <div class="admin-page anomaly-page">
    <div class="admin-title">
      <div>
        <h1>举报治理</h1>
        <p>集中处理剧透、引战和异常行为，保证社区内容质量。</p>
      </div>
      <el-segmented v-model="status" :options="statusOptions" @change="loadReports" />
    </div>

    <section v-loading="loading" class="anomaly-board">
      <article v-for="item in reports" :key="item.reportId" class="anomaly-card admin-card">
        <div class="perforation" />
        <div class="report-top">
          <div>
            <span class="case-no">FAULT #{{ item.reportId }}</span>
            <h2>{{ item.targetType }} · {{ item.targetId }}</h2>
          </div>
          <span class="risk" :class="item.status === 0 ? 'risk-high' : 'risk-mid'">{{ item.status === 0 ? '高' : '中' }}风险</span>
        </div>
        <p>{{ item.reason }}</p>
        <p v-if="item.evidence" class="evidence">{{ item.evidence }}</p>
        <div class="report-meta">
          <span>{{ statusText(item.status) }}</span>
          <span>举报人：{{ item.reporterNickname || item.reporterId }}</span>
          <span>{{ item.createdAt }}</span>
          <strong>{{ item.targetType }}</strong>
        </div>
        <div class="actions">
          <button :disabled="aiLoadingId === item.reportId" @click="summarizeReport(item.reportId)">AI 摘要</button>
          <button class="repair" :disabled="item.status !== 0" @click="decide(item.reportId, 'ACCEPT')">举报成立</button>
          <button :disabled="item.status !== 0" @click="decide(item.reportId, 'REJECT')">驳回举报</button>
        </div>
      </article>

      <el-empty v-if="!loading && reports.length === 0" description="暂无举报数据" />
    </section>

    <div class="pager">
      <el-pagination
        v-model:current-page="pageNo"
        v-model:page-size="pageSize"
        layout="prev, pager, next, total"
        :total="total"
        @current-change="loadReports"
      />
    </div>

    <el-drawer v-model="summaryVisible" title="AI 举报判断" size="420px">
      <div v-if="summary" class="summary-drawer">
        <span :class="['risk-level', summary.riskLevel.toLowerCase()]">{{ riskText(summary.riskLevel) }}</span>
        <h2>{{ summary.summary }}</h2>
        <section>
          <h3>判断依据</h3>
          <p v-for="item in summary.riskReasons" :key="item">{{ item }}</p>
        </section>
        <section>
          <h3>建议动作</h3>
          <p>{{ summary.suggestedAction }}</p>
        </section>
        <section>
          <h3>备注</h3>
          <p>{{ summary.adminNote }}</p>
        </section>
        <small>{{ summary.aiAvailable ? summary.model : 'DeepSeek 不可用，当前为降级摘要' }}</small>
      </div>
      <el-empty v-else description="暂无 AI 摘要" />
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { decideReportApi, moderationSummaryApi, queryReportsApi } from '@/api/modules/admin';
import type { ModerationSummaryVO, ReportVO } from '@/api/types';

const statusOptions = ['全部', '待处理', '已成立', '已驳回'];
const status = ref('待处理');
const reports = ref<ReportVO[]>([]);
const loading = ref(false);
const pageNo = ref(1);
const pageSize = ref(9);
const total = ref(0);
const aiLoadingId = ref<number | null>(null);
const summaryVisible = ref(false);
const summary = ref<ModerationSummaryVO | null>(null);

const statusValue = computed(() => {
  if (status.value === '待处理') return 0;
  if (status.value === '已成立') return 1;
  if (status.value === '已驳回') return 2;
  return undefined;
});

const statusText = (value: number) => {
  if (value === 1) return '举报成立';
  if (value === 2) return '已驳回';
  return '待处理';
};

const riskText = (riskLevel: string) => {
  if (riskLevel === 'HIGH') return '高风险';
  if (riskLevel === 'MEDIUM') return '中风险';
  if (riskLevel === 'LOW') return '低风险';
  return riskLevel;
};

const loadReports = async () => {
  try {
    loading.value = true;
    const { data } = await queryReportsApi({
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      status: statusValue.value
    });
    reports.value = data.data.records;
    total.value = data.data.total;
  } catch (error) {
    console.error(error);
    ElMessage.error('举报列表加载失败');
  } finally {
    loading.value = false;
  }
};

const decide = async (reportId: number, decision: 'ACCEPT' | 'REJECT') => {
  try {
    await decideReportApi(reportId, decision, decision === 'ACCEPT' ? '后台判定举报成立' : '后台判定举报不成立');
    ElMessage.success(decision === 'ACCEPT' ? '举报已处理为成立' : '举报已驳回');
    await loadReports();
  } catch (error) {
    console.error(error);
    ElMessage.error('举报处理失败');
  }
};

const summarizeReport = async (reportId: number) => {
  try {
    aiLoadingId.value = reportId;
    const { data } = await moderationSummaryApi({ reportId });
    if (data.code !== 0 || !data.data) {
      ElMessage.error(data.message || 'AI 摘要生成失败');
      return;
    }
    summary.value = data.data;
    summaryVisible.value = true;
    if (!data.data.aiAvailable) {
      ElMessage.warning('DeepSeek 未配置或不可用，当前展示降级摘要');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('AI 摘要服务暂不可用');
  } finally {
    aiLoadingId.value = null;
  }
};

onMounted(loadReports);
</script>

<style scoped>
.anomaly-board {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  min-height: 300px;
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
  background: repeating-linear-gradient(180deg, rgba(21,23,27,0.18) 0 8px, transparent 8px 16px);
}

.report-top {
  display: flex;
  justify-content: space-between;
  gap: 14px;
}

.case-no {
  color: var(--admin-orange);
  font-weight: 900;
  letter-spacing: 1px;
}

.anomaly-card h2 {
  margin: 10px 0 0;
  color: var(--admin-text);
  font-size: 20px;
  line-height: 1.4;
}

.anomaly-card p {
  margin: 0;
  color: var(--admin-muted);
  line-height: 1.8;
}

.anomaly-card > p:first-of-type {
  flex: 1;
}

.evidence {
  border-left: 3px solid rgba(185,135,69,0.42);
  padding-left: 10px;
}

.risk {
  align-self: flex-start;
  border-radius: 999px;
  padding: 6px 10px;
  white-space: nowrap;
  font-weight: 900;
}

.risk-high {
  color: #fff;
  background: var(--admin-red);
}

.risk-mid {
  color: #3f2c00;
  background: var(--admin-yellow);
}

.report-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  color: var(--admin-muted);
  font-size: 13px;
}

.report-meta span {
  border: 1px solid rgba(21,23,27,0.1);
  border-radius: 999px;
  padding: 6px 10px;
  background: rgba(255,255,255,0.68);
}

.report-meta strong {
  color: var(--admin-orange);
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.actions button {
  border: 1px solid rgba(21,23,27,0.14);
  border-radius: 999px;
  padding: 9px 12px;
  color: var(--admin-text);
  background: #fff;
  cursor: pointer;
  font-weight: 800;
}

.actions button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.actions .repair {
  color: #fff;
  background: var(--admin-text);
}

.summary-drawer {
  display: grid;
  gap: 18px;
}

.summary-drawer h2 {
  margin: 0;
  color: var(--admin-text);
  line-height: 1.4;
}

.summary-drawer section {
  border: 1px solid rgba(21,23,27,0.08);
  border-radius: 16px;
  padding: 14px;
  background: #f7f5f1;
}

.summary-drawer h3 {
  margin: 0 0 8px;
  color: var(--admin-text);
  font-size: 15px;
}

.summary-drawer p {
  margin: 6px 0;
  color: var(--admin-muted);
  line-height: 1.7;
}

.risk-level {
  justify-self: start;
  border-radius: 999px;
  padding: 8px 12px;
  color: #fff;
  background: var(--admin-green);
  font-size: 12px;
  font-weight: 900;
}

.risk-level.high {
  background: var(--admin-red);
}

.risk-level.medium {
  color: #3f2c00;
  background: var(--admin-yellow);
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 22px;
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
