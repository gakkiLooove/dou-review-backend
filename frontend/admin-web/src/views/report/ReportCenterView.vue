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
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { decideReportApi, queryReportsApi } from '@/api/modules/admin';
import type { ReportVO } from '@/api/types';

const statusOptions = ['全部', '待处理', '已成立', '已驳回'];
const status = ref('待处理');
const reports = ref<ReportVO[]>([]);
const loading = ref(false);
const pageNo = ref(1);
const pageSize = ref(9);
const total = ref(0);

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
  margin: 0;
  color: rgba(234,244,255,0.7);
  line-height: 1.8;
}

.anomaly-card > p:first-of-type {
  flex: 1;
}

.evidence {
  border-left: 3px solid rgba(125,211,252,0.42);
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
  color: #070b15;
  background: #fb7185;
}

.risk-mid {
  color: #070b15;
  background: #fde68a;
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

.actions button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.actions .repair {
  color: #070b15;
  background: linear-gradient(135deg, #7dd3fc, #86efac);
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
