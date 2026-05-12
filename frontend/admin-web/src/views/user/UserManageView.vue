<template>
  <div class="admin-page user-page">
    <div class="admin-title">
      <div>
        <h1>用户管理</h1>
        <p>用户检索、状态控制、角色识别和处罚前置管理</p>
      </div>
      <div class="filters">
        <el-input v-model="keyword" placeholder="搜索手机号 / 昵称" clearable @keyup.enter="loadUsers" />
        <el-select v-model="roleCode" placeholder="角色" style="width: 150px" @change="loadUsers">
          <el-option label="全部角色" :value="undefined" />
          <el-option label="普通用户" value="USER" />
          <el-option label="内容管理员" value="ADMIN_CONTENT" />
          <el-option label="审核管理员" value="ADMIN_REVIEW" />
          <el-option label="用户管理员" value="ADMIN_USER" />
          <el-option label="审计管理员" value="ADMIN_AUDIT" />
          <el-option label="超级管理员" value="ADMIN_SUPER" />
        </el-select>
        <el-button type="primary" @click="loadUsers">查询</el-button>
      </div>
    </div>

    <el-card class="admin-card table-card" shadow="never">
      <el-table v-loading="loading" :data="users" row-key="userId">
        <el-table-column prop="userId" label="ID" width="90" />
        <el-table-column prop="nickname" label="昵称" min-width="160" />
        <el-table-column prop="mobile" label="手机号" min-width="150" />
        <el-table-column label="角色" min-width="150">
          <template #default="{ row }">
            <el-tag>{{ roleText(row.roleCode) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="150">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="启用"
              inactive-text="禁用"
              @change="changeStatus(row, row.status)"
            />
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination
          v-model:current-page="pageNo"
          v-model:page-size="pageSize"
          layout="prev, pager, next, total"
          :total="total"
          @current-change="loadUsers"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { queryUsersApi, updateUserStatusApi } from '@/api/modules/admin';
import type { UserAdminVO } from '@/api/types';

const users = ref<UserAdminVO[]>([]);
const loading = ref(false);
const keyword = ref('');
const roleCode = ref<string | undefined>();
const pageNo = ref(1);
const pageSize = ref(10);
const total = ref(0);

const roleText = (code: string) => ({
  USER: '普通用户',
  ADMIN_CONTENT: '内容管理员',
  ADMIN_REVIEW: '审核管理员',
  ADMIN_USER: '用户管理员',
  ADMIN_AUDIT: '审计管理员',
  ADMIN_SUPER: '超级管理员'
}[code] ?? code);

const loadUsers = async () => {
  try {
    loading.value = true;
    const { data } = await queryUsersApi({
      pageNo: pageNo.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      roleCode: roleCode.value
    });
    users.value = data.data.records;
    total.value = data.data.total;
  } catch (error) {
    console.error(error);
    ElMessage.error('用户列表加载失败');
  } finally {
    loading.value = false;
  }
};

const changeStatus = async (row: UserAdminVO, status: number) => {
  const oldStatus = status === 1 ? 0 : 1;
  try {
    await updateUserStatusApi(row.userId, status);
    ElMessage.success(status === 1 ? '用户已启用' : '用户已禁用');
  } catch (error) {
    row.status = oldStatus;
    console.error(error);
    ElMessage.error('用户状态更新失败');
  }
};

onMounted(loadUsers);
</script>

<style scoped>
.filters {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 10px;
}

.filters .el-input {
  width: 240px;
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
