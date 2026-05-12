<template>
  <el-card>
    <template #header>
      <div class="head">
        <span>权限中心</span>
        <el-button type="primary" @click="createRole">新建角色</el-button>
      </div>
    </template>

    <el-form :inline="true" class="toolbar">
      <el-form-item label="角色编码">
        <el-input v-model="createForm.roleCode" placeholder="如 ADMIN_CONTENT" />
      </el-form-item>
      <el-form-item label="角色名称">
        <el-input v-model="createForm.roleName" placeholder="如 内容管理员" />
      </el-form-item>
    </el-form>

    <el-table :data="roles" border>
      <el-table-column prop="roleCode" label="角色编码" width="180" />
      <el-table-column prop="roleName" label="角色名称" width="180" />
      <el-table-column label="数据范围" width="240">
        <template #default="scope">
          <el-select v-model="scope.row.scopeType" style="width: 120px" @change="updateScope(scope.row)">
            <el-option label="ALL" value="ALL" />
            <el-option label="DEPT" value="DEPT" />
            <el-option label="SELF" value="SELF" />
            <el-option label="CUSTOM" value="CUSTOM" />
          </el-select>
          <el-input
            v-if="scope.row.scopeType === 'CUSTOM'"
            v-model="scope.row.scopeValue"
            style="width: 100px; margin-left: 8px"
            placeholder="scope"
            @blur="updateScope(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="权限码">
        <template #default="scope">
          <el-select
            v-model="scope.row.permissionCodes"
            multiple
            collapse-tags
            collapse-tags-tooltip
            style="width: 100%"
            @change="updatePermissions(scope.row)"
          >
            <el-option
              v-for="p in permissions"
              :key="p.permissionCode"
              :label="`${p.permissionCode} - ${p.permissionName}`"
              :value="p.permissionCode"
            />
          </el-select>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import {
  createRoleApi,
  queryPermissionsApi,
  queryRolesApi,
  updateDataScopeApi,
  updateRolePermissionsApi,
  type PermissionVO,
  type RolePermissionVO
} from '@/api/modules/permission';

const roles = ref<RolePermissionVO[]>([]);
const permissions = ref<PermissionVO[]>([]);
const createForm = reactive({
  roleCode: '',
  roleName: ''
});

const loadData = async () => {
  const [roleRes, permissionRes] = await Promise.all([queryRolesApi(), queryPermissionsApi()]);
  if (roleRes.data.code === 0) {
    roles.value = roleRes.data.data;
  }
  if (permissionRes.data.code === 0) {
    permissions.value = permissionRes.data.data;
  }
};

const createRole = async () => {
  if (!createForm.roleCode || !createForm.roleName) {
    ElMessage.warning('请先填写角色编码和角色名称');
    return;
  }
  const res = await createRoleApi(createForm);
  if (res.data.code !== 0) {
    ElMessage.error(res.data.message || '创建角色失败');
    return;
  }
  createForm.roleCode = '';
  createForm.roleName = '';
  ElMessage.success('角色创建成功');
  await loadData();
};

const updatePermissions = async (row: RolePermissionVO) => {
  const res = await updateRolePermissionsApi(row.roleId, { permissionCodes: row.permissionCodes });
  if (res.data.code !== 0) {
    ElMessage.error(res.data.message || '更新权限失败');
    return;
  }
  ElMessage.success('权限已更新');
};

const updateScope = async (row: RolePermissionVO) => {
  const res = await updateDataScopeApi(row.roleId, {
    scopeType: row.scopeType,
    scopeValue: row.scopeValue || undefined
  });
  if (res.data.code !== 0) {
    ElMessage.error(res.data.message || '更新数据权限失败');
    return;
  }
  ElMessage.success('数据权限已更新');
};

onMounted(loadData);
</script>

<style scoped>
.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.toolbar {
  margin-bottom: 12px;
}
</style>
