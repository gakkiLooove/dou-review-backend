<template>
  <div class="admin-page permission-page">
    <div class="admin-title">
      <div>
        <h1>权限中心</h1>
        <p>用后台岗位来管理页面入口和接口能力，避免把技术权限码直接暴露给演示用户。</p>
      </div>
      <el-button type="primary" :loading="loading" @click="loadData">刷新权限</el-button>
    </div>

    <section class="role-grid">
      <article
        v-for="role in roles"
        :key="role.roleId"
        class="role-card admin-card"
        :class="{ active: role.roleId === selectedRoleId }"
        @click="selectedRoleId = role.roleId"
      >
        <div class="role-head">
          <span>{{ role.roleName }}</span>
          <el-tag :type="role.roleCode === 'USER' ? 'info' : 'success'">{{ roleCodeText(role.roleCode) }}</el-tag>
        </div>
        <strong>{{ role.permissionCodes.length }}</strong>
        <p>{{ roleSummary(role.roleCode) }}</p>
        <em>{{ scopeLabel(role.scopeType) }}</em>
      </article>
    </section>

    <section class="workspace admin-card" v-if="selectedRole">
      <div class="workspace-head">
        <div>
          <span class="eyebrow">ROLE DETAIL</span>
          <h2>{{ selectedRole.roleName }}</h2>
          <p>{{ selectedRole.roleCode }} · {{ roleSummary(selectedRole.roleCode) }}</p>
        </div>
        <el-tag size="large" type="warning">{{ selectedRole.permissionCodes.length }} 项权限</el-tag>
      </div>

      <div class="scope-panel">
        <div>
          <h3>数据范围</h3>
          <p>当前演示版主要由角色控制接口权限；数据范围用于展示权限模型，后续可扩展为业务查询过滤条件。</p>
        </div>
        <div class="scope-control">
          <el-radio-group v-model="selectedRole.scopeType" @change="updateScope(selectedRole)">
            <el-radio-button v-for="item in scopeOptions" :key="item.value" :label="item.value">
              {{ item.label }}
            </el-radio-button>
          </el-radio-group>
          <el-input
            v-if="selectedRole.scopeType === 'CUSTOM'"
            v-model="selectedRole.scopeValue"
            placeholder="如 CONTENT / REVIEW / USER"
            @blur="updateScope(selectedRole)"
          />
        </div>
      </div>

      <div class="permission-groups">
        <article v-for="group in permissionGroups" :key="group.title" class="permission-group">
          <div class="group-head">
            <h3>{{ group.title }}</h3>
            <span>{{ group.items.length }} 项</span>
          </div>
          <el-checkbox-group v-model="selectedRole.permissionCodes" @change="updatePermissions(selectedRole)">
            <el-checkbox v-for="item in group.items" :key="item.permissionCode" :label="item.permissionCode">
              <strong>{{ item.permissionName }}</strong>
              <small>{{ item.permissionCode }}</small>
            </el-checkbox>
          </el-checkbox-group>
        </article>
      </div>
    </section>

    <section class="create-card admin-card">
      <div>
        <h3>新增演示角色</h3>
        <p>用于答辩展示 RBAC 扩展能力；正式演示建议优先使用内置角色。</p>
      </div>
      <el-input v-model="createForm.roleCode" placeholder="角色编码，如 ADMIN_GUEST" />
      <el-input v-model="createForm.roleName" placeholder="角色名称，如 访客管理员" />
      <el-button type="primary" @click="createRole">创建角色</el-button>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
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
const selectedRoleId = ref<number>();
const loading = ref(false);
const createForm = reactive({
  roleCode: '',
  roleName: ''
});

const scopeOptions = [
  { value: 'ALL', label: '全部数据' },
  { value: 'SELF', label: '本人相关' },
  { value: 'DEPT', label: '业务域范围' },
  { value: 'CUSTOM', label: '自定义范围' }
];

const selectedRole = computed(() => roles.value.find((role) => role.roleId === selectedRoleId.value));
const permissionGroups = computed(() => {
  const groupMap = [
    { title: '权限中心', match: (code: string) => code.includes(':permissions:') },
    { title: '仪表盘', match: (code: string) => code.includes(':dashboard:') },
    { title: '用户管理', match: (code: string) => code.includes(':user:') },
    { title: '电影内容', match: (code: string) => code.includes(':movie:') },
    { title: '影评审核', match: (code: string) => code.includes(':review:') },
    { title: '举报治理', match: (code: string) => code.includes(':report:') },
    { title: '日志审计', match: (code: string) => code.includes(':log:') }
  ];
  return groupMap
    .map((group) => ({ ...group, items: permissions.value.filter((item) => group.match(item.permissionCode)) }))
    .filter((group) => group.items.length > 0);
});

const loadData = async () => {
  loading.value = true;
  try {
    const [roleRes, permissionRes] = await Promise.all([queryRolesApi(), queryPermissionsApi()]);
    if (roleRes.data.code === 0) {
      roles.value = roleRes.data.data;
      selectedRoleId.value = selectedRoleId.value ?? roles.value[0]?.roleId;
    }
    if (permissionRes.data.code === 0) {
      permissions.value = permissionRes.data.data;
    }
  } finally {
    loading.value = false;
  }
};

const createRole = async () => {
  if (!createForm.roleCode || !createForm.roleName) {
    ElMessage.warning('请先填写角色编码和角色名称');
    return;
  }
  const res = await createRoleApi(createForm);
  if (res.data.code !== 0 || !res.data.data) {
    ElMessage.error(res.data.message || '创建角色失败');
    return;
  }
  createForm.roleCode = '';
  createForm.roleName = '';
  ElMessage.success('角色创建成功');
  await loadData();
  selectedRoleId.value = res.data.data.roleId;
};

const updatePermissions = async (row: RolePermissionVO) => {
  const res = await updateRolePermissionsApi(row.roleId, { permissionCodes: row.permissionCodes });
  if (res.data.code !== 0) {
    ElMessage.error(res.data.message || '更新权限失败');
    await loadData();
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
    ElMessage.error(res.data.message || '更新数据范围失败');
    await loadData();
    return;
  }
  ElMessage.success('数据范围已更新');
};

const roleCodeText = (code: string) => code === 'USER' ? '用户端' : '后台';
const roleSummary = (code: string) => ({
  ADMIN_SUPER: '拥有后台全部菜单和权限中心维护能力。',
  ADMIN_CONTENT: '负责电影内容、搜索配置和举报协同处理。',
  ADMIN_REVIEW: '负责影评审核、举报判断和内容复核。',
  ADMIN_USER: '负责用户列表、账号状态和用户治理。',
  ADMIN_AUDIT: '负责审计日志查看和操作追踪。',
  USER: '普通用户角色，不进入后台管理端。'
}[code] ?? '自定义演示角色。');
const scopeLabel = (value: string) => scopeOptions.find((item) => item.value === value)?.label ?? value;

onMounted(loadData);
</script>

<style scoped>
.role-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.role-card {
  padding: 18px;
  cursor: pointer;
  transition: transform 0.18s ease, border-color 0.18s ease, box-shadow 0.18s ease;
}

.role-card:hover,
.role-card.active {
  transform: translateY(-2px);
  border-color: rgba(47, 128, 237, 0.32);
  box-shadow: 0 18px 42px rgba(47, 128, 237, 0.14);
}

.role-head,
.workspace-head,
.group-head,
.create-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}

.role-head span,
.role-card strong,
.workspace h2,
.scope-panel h3,
.permission-group h3,
.create-card h3 {
  color: var(--admin-text);
}

.role-card strong {
  display: block;
  margin: 16px 0 8px;
  font-size: 34px;
}

.role-card p,
.role-card em,
.workspace-head p,
.scope-panel p,
.create-card p {
  margin: 0;
  color: var(--admin-muted);
  line-height: 1.7;
}

.role-card em {
  display: inline-flex;
  margin-top: 12px;
  border-radius: 999px;
  padding: 6px 10px;
  background: #f4f8ff;
  font-style: normal;
  font-weight: 800;
}

.workspace {
  padding: 24px;
}

.eyebrow {
  color: var(--admin-blue);
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.08em;
}

.workspace h2 {
  margin: 6px 0 4px;
  font-size: 30px;
}

.scope-panel {
  display: grid;
  grid-template-columns: minmax(240px, 0.8fr) minmax(0, 1.2fr);
  gap: 18px;
  margin: 22px 0;
  border: 1px solid var(--admin-line);
  border-radius: 14px;
  padding: 18px;
  background: #fbfdff;
}

.scope-control {
  display: grid;
  gap: 12px;
}

.permission-groups {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
}

.permission-group {
  border: 1px solid var(--admin-line);
  border-radius: 14px;
  padding: 16px;
  background: #fff;
}

.group-head {
  margin-bottom: 10px;
}

.group-head h3 {
  margin: 0;
}

.group-head span {
  color: var(--admin-muted);
  font-size: 13px;
}

.permission-group :deep(.el-checkbox) {
  display: flex;
  align-items: flex-start;
  height: auto;
  margin: 8px 0;
  white-space: normal;
}

.permission-group :deep(.el-checkbox__label) {
  display: grid;
  gap: 3px;
  color: var(--admin-text);
}

.permission-group small {
  color: var(--admin-muted);
  font-family: ui-monospace, SFMono-Regular, Menlo, monospace;
}

.create-card {
  flex-wrap: wrap;
  padding: 18px;
}

.create-card > div {
  min-width: 240px;
  flex: 1;
}

.create-card .el-input {
  max-width: 260px;
}

@media (max-width: 860px) {
  .workspace-head,
  .scope-panel {
    grid-template-columns: 1fr;
  }

  .workspace-head,
  .create-card {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
