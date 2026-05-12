<template>
  <div class="admin-page config-page">
    <div class="admin-title">
      <div>
        <h1>配置中心</h1>
        <p>敏感词、系统参数、推荐规则权重</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadSensitiveWords">刷新敏感词</el-button>
    </div>

    <section class="config-grid">
      <el-card class="admin-card" shadow="never">
        <template #header>
          <div class="card-head">
            <span>敏感词规则</span>
            <el-tag>{{ sensitiveWords.length }} 条</el-tag>
          </div>
        </template>
        <el-table v-loading="loading" :data="sensitiveWords" row-key="id">
          <el-table-column prop="word" label="词条" min-width="160" />
          <el-table-column label="严重级别" width="120">
            <template #default="{ row }">
              <el-tag :type="row.severity >= 3 ? 'danger' : row.severity === 2 ? 'warning' : 'info'">
                {{ row.severity }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card class="admin-card" shadow="never">
        <template #header>
          <div class="card-head">
            <span>规则说明</span>
            <el-tag type="success">已接入后端</el-tag>
          </div>
        </template>
        <div class="rule-list">
          <div>
            <strong>影评发布</strong>
            <p>发布前调用后端敏感词校验，命中后直接阻断提交。</p>
          </div>
          <div>
            <strong>人工审核</strong>
            <p>后台审核员可在影评审核页通过或驳回待审核内容。</p>
          </div>
          <div>
            <strong>举报处理</strong>
            <p>举报成立后会同步驳回对应影评，并产生用户通知。</p>
          </div>
        </div>
      </el-card>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { querySensitiveWordsApi } from '@/api/modules/admin';
import type { SensitiveWord } from '@/api/types';

const sensitiveWords = ref<SensitiveWord[]>([]);
const loading = ref(false);

const loadSensitiveWords = async () => {
  try {
    loading.value = true;
    const { data } = await querySensitiveWordsApi();
    sensitiveWords.value = data.data;
  } catch (error) {
    console.error(error);
    ElMessage.error('敏感词配置加载失败');
  } finally {
    loading.value = false;
  }
};

onMounted(loadSensitiveWords);
</script>

<style scoped>
.config-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(320px, 0.8fr);
  gap: 16px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 900;
}

.rule-list {
  display: grid;
  gap: 16px;
}

.rule-list strong {
  color: #111827;
}

.rule-list p {
  margin: 8px 0 0;
  color: #667085;
  line-height: 1.7;
}

@media (max-width: 860px) {
  .config-grid {
    grid-template-columns: 1fr;
  }
}
</style>
