<template>
  <div class="admin-page config-page">
    <div class="admin-title">
      <div>
        <h1>配置中心</h1>
        <p>敏感词、系统参数、推荐规则权重</p>
      </div>
      <div class="header-actions">
        <el-button :loading="loading" @click="loadSensitiveWords">刷新敏感词</el-button>
        <el-button type="primary" @click="saveLocalConfig">保存演示策略</el-button>
      </div>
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

      <el-card class="admin-card" shadow="never">
        <template #header>
          <div class="card-head">
            <span>系统开关</span>
            <el-tag type="success">Local</el-tag>
          </div>
        </template>
        <div class="switch-list">
          <div v-for="item in switchRows" :key="item.key" class="switch-row">
            <div>
              <strong>{{ item.label }}</strong>
              <p>{{ item.desc }}</p>
            </div>
            <el-switch v-model="systemSwitches[item.key]" @change="saveLocalConfig(false)" />
          </div>
        </div>
      </el-card>

      <el-card class="admin-card" shadow="never">
        <template #header>
          <div class="card-head">
            <span>推荐权重</span>
            <el-tag :type="weightTotal === 100 ? 'success' : 'warning'">{{ weightTotal }}%</el-tag>
          </div>
        </template>
        <div class="weight-list">
          <div v-for="item in weightRows" :key="item.key" class="weight-row">
            <div class="weight-label">
              <strong>{{ item.label }}</strong>
              <span>{{ recommendationWeights[item.key] }}%</span>
            </div>
            <el-slider v-model="recommendationWeights[item.key]" :min="0" :max="80" :step="5" @change="saveLocalConfig(false)" />
          </div>
        </div>
      </el-card>

      <el-card class="admin-card ops-card" shadow="never">
        <template #header>
          <div class="card-head">
            <span>搜索索引运维</span>
            <el-tag type="warning">Elasticsearch</el-tag>
          </div>
        </template>
        <div class="ops-content">
          <div>
            <p>电影导入、电影上下架或影评审核后，可手动重建搜索索引，确保用户端搜索结果与 MySQL 主数据一致。</p>
            <div class="ops-tags">
              <el-tag>敏感词 {{ sensitiveWords.length }}</el-tag>
              <el-tag :type="systemSwitches.reviewModeration ? 'success' : 'info'">审核 {{ systemSwitches.reviewModeration ? '开启' : '关闭' }}</el-tag>
              <el-tag :type="systemSwitches.recommendation ? 'success' : 'info'">推荐 {{ systemSwitches.recommendation ? '开启' : '关闭' }}</el-tag>
            </div>
          </div>
          <el-button type="primary" :loading="reindexing" @click="reindexSearch">重建搜索索引</el-button>
        </div>
      </el-card>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { querySensitiveWordsApi, reindexSearchApi } from '@/api/modules/admin';
import type { SensitiveWord } from '@/api/types';

type SwitchKey = 'reviewModeration' | 'smsLogin' | 'recommendation' | 'searchFallback';
type WeightKey = 'score' | 'hot' | 'interaction' | 'freshness';

const sensitiveWords = ref<SensitiveWord[]>([]);
const loading = ref(false);
const reindexing = ref(false);
const CONFIG_KEY = 'dou-review-admin-config-center';
const systemSwitches = reactive<Record<SwitchKey, boolean>>({
  reviewModeration: true,
  smsLogin: true,
  recommendation: true,
  searchFallback: true
});
const recommendationWeights = reactive<Record<WeightKey, number>>({
  score: 35,
  hot: 25,
  interaction: 25,
  freshness: 15
});
const switchRows: Array<{ key: SwitchKey; label: string; desc: string }> = [
  { key: 'reviewModeration', label: '影评审核', desc: '新影评进入待审核队列' },
  { key: 'smsLogin', label: '短信登录', desc: '用户可通过验证码登录或注册' },
  { key: 'recommendation', label: '个性推荐', desc: '首页与个人片单读取推荐结果' },
  { key: 'searchFallback', label: '搜索降级', desc: 'ES 不可用时回退 MySQL 查询' }
];
const weightRows: Array<{ key: WeightKey; label: string }> = [
  { key: 'score', label: '电影评分' },
  { key: 'hot', label: '热度反馈' },
  { key: 'interaction', label: '用户互动' },
  { key: 'freshness', label: '内容新鲜度' }
];
const weightTotal = computed(() => Object.values(recommendationWeights).reduce((sum, item) => sum + item, 0));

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

const reindexSearch = async () => {
  try {
    reindexing.value = true;
    const { data } = await reindexSearchApi();
    if (data.code !== 0) {
      ElMessage.error(data.message || '搜索索引重建失败');
      return;
    }
    ElMessage.success('搜索索引重建任务已完成');
  } catch (error) {
    console.error(error);
    ElMessage.error('搜索索引重建失败，请确认后端和 Elasticsearch 已启动');
  } finally {
    reindexing.value = false;
  }
};

const loadLocalConfig = () => {
  try {
    const raw = localStorage.getItem(CONFIG_KEY);
    if (!raw) return;
    const parsed = JSON.parse(raw) as {
      switches?: Partial<Record<SwitchKey, boolean>>;
      weights?: Partial<Record<WeightKey, number>>;
    };
    Object.assign(systemSwitches, parsed.switches ?? {});
    Object.assign(recommendationWeights, parsed.weights ?? {});
  } catch (error) {
    console.warn('配置中心本地策略读取失败', error);
  }
};

const saveLocalConfig = (showMessage = true) => {
  localStorage.setItem(CONFIG_KEY, JSON.stringify({
    switches: systemSwitches,
    weights: recommendationWeights,
    savedAt: new Date().toISOString()
  }));
  if (showMessage) {
    ElMessage.success('演示策略已保存');
  }
};

onMounted(() => {
  loadLocalConfig();
  void loadSensitiveWords();
});
</script>

<style scoped>
.header-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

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

.rule-list strong,
.switch-row strong,
.weight-label strong {
  color: #111827;
}

.rule-list p,
.switch-row p {
  margin: 8px 0 0;
  color: #667085;
  line-height: 1.7;
}

.switch-list,
.weight-list {
  display: grid;
  gap: 16px;
}

.switch-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.weight-label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.weight-label span {
  color: #2563eb;
  font-weight: 900;
}

.ops-card {
  grid-column: 1 / -1;
}

.ops-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
}

.ops-content p {
  max-width: 720px;
  margin: 0;
  color: #667085;
  line-height: 1.7;
}

.ops-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

@media (max-width: 720px) {
  .ops-content {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (max-width: 860px) {
  .config-grid {
    grid-template-columns: 1fr;
  }
}
</style>
