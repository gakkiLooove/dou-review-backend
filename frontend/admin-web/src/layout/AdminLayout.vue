<template>
  <el-container class="layout">
    <el-aside width="236px" class="aside">
      <div class="title">
        <span class="mark">DR</span>
        <span>豆影管理台</span>
      </div>
      <el-menu :default-active="activePath" router>
        <el-menu-item v-for="item in visibleMenus" :key="item.path" :index="item.path">
          {{ item.label }}
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-title">
          <strong>运营工作台</strong>
          <span>内容、用户、审核和系统配置统一管理</span>
        </div>
        <div class="header-actions">
          <el-tag type="success" effect="dark">{{ displayName }}</el-tag>
          <el-tag effect="plain">{{ roleDisplay }}</el-tag>
          <button class="logout-btn" type="button" @click="logout">退出后台</button>
        </div>
      </el-header>
      <el-main>
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { ElMessage } from 'element-plus';
import { useRoute } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { redirectToUnifiedLogin } from '@/utils/authRedirect';
import { canAccessAdminPath, roleLabel } from '@/utils/roles';

const route = useRoute();
const authStore = useAuthStore();
const activePath = computed(() => route.path);
const menuItems = [
  { path: '/dashboard', label: '仪表盘' },
  { path: '/users', label: '用户管理' },
  { path: '/movies', label: '内容管理' },
  { path: '/reviews', label: '影评管理' },
  { path: '/reports', label: '举报中心' },
  { path: '/permissions', label: '权限中心' },
  { path: '/configs', label: '配置中心' },
  { path: '/logs', label: '日志审计' }
];
const visibleMenus = computed(() => menuItems.filter((item) => canAccessAdminPath(authStore.primaryRole, item.path)));
const displayName = computed(() => {
  const user = authStore.userInfo;
  return user?.nickname?.trim() || user?.mobile || roleLabel(authStore.primaryRole);
});
const roleDisplay = computed(() => roleLabel(authStore.primaryRole));

const logout = async () => {
  authStore.clearSession();
  ElMessage.success('已退出控制室');
  redirectToUnifiedLogin();
};
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: var(--admin-bg);
}

.aside {
  background: #fff;
  color: var(--admin-text);
  border-right: 1px solid var(--admin-line);
  box-shadow: 12px 0 30px rgba(31, 42, 68, 0.04);
}

.title {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px;
  color: var(--admin-text);
  font-weight: 900;
}

.mark {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--admin-blue), var(--admin-orange));
  color: #fff;
  box-shadow: 0 12px 26px rgba(47, 128, 237, 0.22);
  font-size: 13px;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: var(--admin-text);
  background: rgba(255, 255, 255, 0.88);
  border-bottom: 1px solid var(--admin-line);
  box-shadow: 0 12px 28px rgba(31, 42, 68, 0.05);
  backdrop-filter: blur(16px);
}

.header-title strong {
  color: var(--admin-text);
}

.header-title span {
  margin-left: 12px;
  color: var(--admin-muted);
  font-size: 13px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.logout-btn {
  border: 1px solid var(--admin-line);
  border-radius: 999px;
  padding: 8px 13px;
  color: var(--admin-muted);
  background: #fff;
  cursor: pointer;
  font-weight: 800;
}

.logout-btn:hover {
  color: var(--admin-blue);
  border-color: rgba(47, 128, 237, 0.28);
  background: #f4f8ff;
}

:deep(.el-menu) {
  border-right: 0;
  background: transparent;
}

:deep(.el-menu-item) {
  margin: 4px 10px;
  border-radius: 12px;
  color: var(--admin-muted);
  font-weight: 800;
}

:deep(.el-menu-item.is-active),
:deep(.el-menu-item:hover) {
  color: var(--admin-blue);
  background: #eef5ff;
}

@media (max-width: 760px) {
  .layout {
    display: block;
  }

  .aside {
    width: 100% !important;
    border-right: 0;
    border-bottom: 1px solid var(--admin-line);
  }

  .title {
    justify-content: flex-start;
    padding: 14px 16px 8px;
  }

  .header {
    height: auto !important;
    align-items: flex-start;
    flex-direction: column;
    gap: 10px;
    padding: 12px 16px;
  }

  .header-title span {
    display: none;
  }

  .header-actions {
    flex-wrap: wrap;
  }

  :deep(.el-menu) {
    display: flex;
    gap: 6px;
    overflow-x: auto;
    padding: 0 8px 10px;
  }

  :deep(.el-menu-item) {
    flex: 0 0 auto;
    height: 44px;
    padding: 0 10px !important;
    font-size: 12px;
  }
}
</style>
