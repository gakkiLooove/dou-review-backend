<template>
  <div class="admin-page log-page">
    <div class="admin-title">
      <div>
        <h1>日志审计</h1>
        <p>登录日志、操作日志、异常日志</p>
      </div>
      <div class="filters">
        <el-input v-model="keyword" placeholder="按接口地址过滤" clearable @keyup.enter="loadLogs" />
        <el-button type="primary" @click="loadLogs">查询</el-button>
      </div>
    </div>

    <el-card class="admin-card table-card" shadow="never">
      <el-table v-loading="loading" :data="logs" row-key="id">
        <el-table-column prop="createdAt" label="时间" width="170" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="operationType" label="操作类型" width="140" />
        <el-table-column prop="requestMethod" label="方法" width="90" />
        <el-table-column prop="requestUri" label="接口" min-width="260" />
        <el-table-column label="响应" width="100">
          <template #default="{ row }">
            <el-tag :type="row.responseCode >= 200 && row.responseCode < 400 ? 'success' : 'danger'">
              {{ row.responseCode }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="traceId" label="TraceId" min-width="220" />
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="pageNo"
          v-model:page-size="pageSize"
          layout="prev, pager, next, total"
          :total="total"
          @current-change="loadLogs"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { queryOperationLogsApi } from '@/api/modules/admin';
import type { OperationLogVO } from '@/api/types';

const rawLogs = ref<OperationLogVO[]>([]);
const loading = ref(false);
const keyword = ref('');
const pageNo = ref(1);
const pageSize = ref(10);
const total = ref(0);

const logs = computed(() => {
  if (!keyword.value) return rawLogs.value;
  return rawLogs.value.filter((item) => item.requestUri.includes(keyword.value));
});

const loadLogs = async () => {
  try {
    loading.value = true;
    const { data } = await queryOperationLogsApi({
      pageNo: pageNo.value,
      pageSize: pageSize.value
    });
    rawLogs.value = data.data.records;
    total.value = data.data.total;
  } catch (error) {
    console.error(error);
    ElMessage.error('操作日志加载失败');
  } finally {
    loading.value = false;
  }
};

onMounted(loadLogs);
</script>

<style scoped>
.filters {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
}

.filters .el-input {
  width: 260px;
}

.table-card {
  overflow: hidden;
  padding: 6px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 18px;
}
</style>
