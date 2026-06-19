<template>
  <el-container class="layout">
    <el-header class="header">
      <RouterLink to="/" class="brand">
        <span class="brand-mark">DR</span>
        <span>豆影时光</span>
      </RouterLink>
      <el-menu class="nav" mode="horizontal" :default-active="activePath" :ellipsis="false" router>
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/movies">电影</el-menu-item>
        <el-menu-item index="/search">搜索</el-menu-item>
        <el-menu-item index="/messages">消息</el-menu-item>
        <el-menu-item index="/about">来源</el-menu-item>
      </el-menu>
      <div class="header-actions">
        <RouterLink to="/profile?tab=movies" class="saved-entry">我的片单</RouterLink>
        <RouterLink to="/profile" class="profile-entry">
          <span class="viewer-name">{{ authStore.userInfo?.nickname || '观影用户' }}</span>
          <span class="profile-label">我的</span>
        </RouterLink>
        <el-button class="write-btn" type="primary" @click="$router.push('/reviews/new')">写影评</el-button>
        <button class="logout-btn" type="button" @click="logout">退出</button>
      </div>
    </el-header>
    <el-main>
      <RouterView />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { logoutApi } from '@/api/modules/auth';
import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const activePath = computed(() => {
  if (route.path === '/') return '/';
  if (route.path.startsWith('/movies')) return '/movies';
  if (route.path.startsWith('/search')) return '/search';
  if (route.path.startsWith('/messages')) return '/messages';
  if (route.path.startsWith('/about')) return '/about';
  return '';
});
const authStore = useAuthStore();

const logout = async () => {
  try {
    if (authStore.refreshToken) {
      await logoutApi({ refreshToken: authStore.refreshToken });
    }
  } finally {
    authStore.clearSession();
    ElMessage.success('已退出登录');
    window.location.href = '/login';
  }
};
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.header {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  gap: 18px;
  justify-content: center;
  height: 72px;
  padding: 0 32px;
  background: rgba(255, 255, 255, 0.88);
  border-bottom: 1px solid rgba(36, 48, 71, 0.08);
  box-shadow: 0 12px 34px rgba(36, 48, 71, 0.08);
  backdrop-filter: blur(16px);
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-right: auto;
  font-weight: 700;
  font-size: 18px;
  color: var(--dr-text);
  white-space: nowrap;
}

.brand-mark {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 13px;
  color: #fff;
  background: linear-gradient(135deg, var(--dr-orange), var(--dr-pink));
  box-shadow: 0 10px 24px rgba(255, 122, 69, 0.24);
  font-size: 13px;
}

.nav {
  flex: 0 1 auto;
  max-width: min(520px, 44vw);
  overflow-x: auto;
  border-bottom: 0;
  background: transparent;
  scrollbar-width: none;
}
.nav::-webkit-scrollbar {
  display: none;
}
.nav :deep(.el-menu-item) {
  flex: 0 0 auto;
  height: 42px;
  color: var(--dr-muted);
  border-bottom: 0;
  font-weight: 800;
}

.nav :deep(.el-menu-item.is-active),
.nav :deep(.el-menu-item:hover) {
  color: var(--dr-orange);
  background: rgba(255, 122, 69, 0.08);
  border-radius: 999px;
}

.write-btn {
  border: 0;
  background: linear-gradient(135deg, var(--dr-orange), var(--dr-pink));
  color: #fff;
  font-weight: 800;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto;
}

.saved-entry {
  border: 1px solid rgba(36, 48, 71, 0.1);
  border-radius: 999px;
  padding: 8px 12px;
  color: var(--dr-text);
  background: #fff;
  font-size: 13px;
  font-weight: 900;
  white-space: nowrap;
}

.saved-entry:hover {
  color: var(--dr-orange);
  border-color: rgba(255, 122, 69, 0.28);
  background: #fff7ee;
}

.profile-entry {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  border: 1px solid rgba(36, 48, 71, 0.1);
  border-radius: 999px;
  padding: 7px 10px;
  color: var(--dr-text);
  background: #fff;
}

.profile-entry:hover {
  color: var(--dr-orange);
  border-color: rgba(255, 122, 69, 0.28);
  background: #fff7ee;
}

.viewer-name {
  max-width: 120px;
  overflow: hidden;
  color: inherit;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.profile-label {
  color: var(--dr-orange);
  font-size: 13px;
  font-weight: 900;
}

.logout-btn {
  border: 1px solid rgba(36, 48, 71, 0.12);
  border-radius: 999px;
  padding: 8px 13px;
  color: var(--dr-muted);
  background: #fff;
  cursor: pointer;
  font-weight: 800;
}

.logout-btn:hover {
  color: var(--dr-orange);
  border-color: rgba(255, 122, 69, 0.28);
  background: #fff7ee;
}
:deep(.el-main) {
  padding: 30px 0 64px;
}

@media (max-width: 760px) {
  .header {
    height: auto;
    flex-wrap: wrap;
    padding: 12px;
  }
  .brand,
  .header-actions {
    margin: 0;
  }
  .nav {
    order: 3;
    width: 100%;
    max-width: 100%;
  }
}
</style>
