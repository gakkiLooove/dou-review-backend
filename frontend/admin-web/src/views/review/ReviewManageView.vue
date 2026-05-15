<template>
  <div class="admin-page reel-page">
    <div class="admin-title">
      <div>
        <h1>影评审核</h1>
        <p>查看待审核影评，完成通过、驳回和剧透标记治理。</p>
      </div>
      <div class="filters">
        <el-input v-model="keyword" placeholder="搜索影评内容" clearable @keyup.enter="loadReviews" />
        <el-select v-model="statusFilter" placeholder="审核状态" style="width: 140px" @change="loadReviews">
          <el-option label="全部" :value="undefined" />
          <el-option label="待审核" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="已驳回" :value="2" />
        </el-select>
        <el-button type="primary" @click="loadReviews">查询</el-button>
      </div>
    </div>

    <section class="reel-summary">
      <div class="admin-card summary-card"><span>当前结果</span><strong>{{ total }}</strong></div>
      <div class="admin-card summary-card"><span>剧透封条</span><strong>{{ spoilerCount }}</strong></div>
      <div class="admin-card summary-card"><span>待复核</span><strong>{{ pendingCount }}</strong></div>
    </section>

    <el-card class="admin-card table-card" shadow="never">
      <el-table v-loading="loading" :data="reviews" row-key="reviewId">
        <el-table-column label="影评内容" min-width="260">
          <template #default="{ row }">
            <strong>{{ row.movieTitle || '未知电影' }}</strong>
            <p class="content-preview">{{ row.content }}</p>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="观众" width="140" />
        <el-table-column prop="rating" label="星光" width="90" />
        <el-table-column label="互动" width="150">
          <template #default="{ row }">
            <span>{{ row.likeCount }} 赞 / {{ row.commentCount }} 评</span>
          </template>
        </el-table-column>
        <el-table-column label="封条" width="90">
          <template #default="{ row }">
            <el-tag :type="row.spoiler ? 'warning' : 'success'">{{ row.spoiler ? '剧透' : '正常' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发布时间" width="170" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :loading="aiLoadingId === row.reviewId" @click="summarizeReview(row.reviewId)">AI 摘要</el-button>
            <el-button link type="primary" :disabled="row.status === 1" @click="moderate(row.reviewId, 'APPROVE')">通过</el-button>
            <el-button link type="danger" :disabled="row.status === 2" @click="moderate(row.reviewId, 'REJECT')">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="pageNo"
          v-model:page-size="pageSize"
          layout="prev, pager, next, total"
          :total="total"
          @current-change="loadReviews"
        />
      </div>
    </el-card>

    <el-drawer v-model="summaryVisible" title="AI 治理摘要" size="420px">
      <div v-if="summary" class="summary-drawer">
        <span :class="['risk-level', summary.riskLevel.toLowerCase()]">{{ riskText(summary.riskLevel) }}</span>
        <h2>{{ summary.summary }}</h2>
        <section>
          <h3>风险原因</h3>
          <p v-for="item in summary.riskReasons" :key="item">{{ item }}</p>
        </section>
        <section>
          <h3>建议动作</h3>
          <p>{{ summary.suggestedAction }}</p>
        </section>
        <section>
          <h3>管理员备注</h3>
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
import { moderateReviewApi, moderationSummaryApi, queryAdminReviewsApi } from '@/api/modules/admin';
import type { ModerationSummaryVO, ReviewListItemVO } from '@/api/types';

const reviews = ref<ReviewListItemVO[]>([]);
const loading = ref(false);
const keyword = ref('');
const statusFilter = ref<number | undefined>(0);
const pageNo = ref(1);
const pageSize = ref(10);
const total = ref(0);
const aiLoadingId = ref<number | null>(null);
const summaryVisible = ref(false);
const summary = ref<ModerationSummaryVO | null>(null);

const spoilerCount = computed(() => reviews.value.filter((row) => row.spoiler).length);
const pendingCount = computed(() => reviews.value.filter((row) => row.status === 0).length);

const statusText = (status: number) => {
  if (status === 1) return '已发布';
  if (status === 2) return '已驳回';
  return '待审核';
};

const statusType = (status: number) => {
  if (status === 1) return 'success';
  if (status === 2) return 'danger';
  return 'warning';
};

const riskText = (riskLevel: string) => {
  if (riskLevel === 'HIGH') return '高风险';
  if (riskLevel === 'MEDIUM') return '中风险';
  if (riskLevel === 'LOW') return '低风险';
  return riskLevel;
};

const loadReviews = async () => {
  try {
    loading.value = true;
    const { data } = await queryAdminReviewsApi({
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      status: statusFilter.value,
      keyword: keyword.value || undefined
    });
    reviews.value = data.data.records;
    total.value = data.data.total;
  } catch (error) {
    console.error(error);
    ElMessage.error('影评列表加载失败');
  } finally {
    loading.value = false;
  }
};

const moderate = async (reviewId: number, action: 'APPROVE' | 'REJECT') => {
  try {
    await moderateReviewApi(reviewId, action, action === 'APPROVE' ? '后台审核通过' : '后台审核不通过');
    ElMessage.success(action === 'APPROVE' ? '影评已通过' : '影评已驳回');
    await loadReviews();
  } catch (error) {
    console.error(error);
    ElMessage.error('审核操作失败');
  }
};

const summarizeReview = async (reviewId: number) => {
  try {
    aiLoadingId.value = reviewId;
    const { data } = await moderationSummaryApi({ reviewId });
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

onMounted(loadReviews);
</script>

<style scoped>
.filters {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
}

.filters .el-input {
  width: 280px;
}

.reel-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.summary-card {
  padding: 20px;
}

.summary-card span {
  color: var(--admin-muted);
}

.summary-card strong {
  display: block;
  margin-top: 10px;
  color: var(--admin-text);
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
  --el-table-bg-color: rgba(255,255,255,0.82);
  --el-table-tr-bg-color: rgba(255,255,255,0.82);
  --el-table-header-bg-color: #f0eee8;
  --el-table-text-color: var(--admin-text);
  --el-table-header-text-color: var(--admin-muted);
  --el-table-border-color: var(--admin-line);
}

.content-preview {
  display: -webkit-box;
  overflow: hidden;
  margin: 8px 0 0;
  color: var(--admin-muted);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 18px;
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

@media (max-width: 760px) {
  .reel-summary {
    grid-template-columns: 1fr;
  }
}
</style>
