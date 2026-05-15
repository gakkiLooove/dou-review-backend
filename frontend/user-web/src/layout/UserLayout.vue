<template>
  <el-container class="layout">
    <el-header class="header">
      <RouterLink to="/" class="brand">
        <span class="brand-mark">DR</span>
        <span>梦境影院</span>
      </RouterLink>
      <el-menu class="nav" mode="horizontal" :default-active="activePath" :ellipsis="false" router>
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/movies">电影</el-menu-item>
        <el-menu-item index="/search">搜索</el-menu-item>
        <el-menu-item index="/messages">消息</el-menu-item>
      </el-menu>
      <div class="header-actions">
        <RouterLink to="/profile" class="profile-entry">
          <span class="viewer-name">{{ authStore.userInfo?.nickname || '梦境观众' }}</span>
          <span class="profile-label">我的</span>
        </RouterLink>
        <el-button class="write-btn" type="primary" @click="$router.push('/reviews/new')">造梦</el-button>
        <button class="logout-btn" type="button" @click="logout">离场</button>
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
  background: rgba(9, 8, 20, 0.72);
  border-bottom: 1px solid rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(18px);
}
.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-right: auto;
  font-weight: 700;
  font-size: 18px;
  color: #fff;
  white-space: nowrap;
}
.brand-mark {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 50%;
  color: #090814;
  background: radial-gradient(circle at 30% 20%, #fff, #7dd3fc 68%);
  box-shadow: 0 0 28px rgba(125, 211, 252, 0.7);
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
  color: rgba(248, 251, 255, 0.7);
  border-bottom: 0;
}
.nav :deep(.el-menu-item.is-active),
.nav :deep(.el-menu-item:hover) {
  color: #fff;
  background: rgba(255, 255, 255, 0.08);
}
.write-btn {
  border: 0;
  background: linear-gradient(135deg, #7dd3fc, #f0abfc);
  color: #090814;
  font-weight: 800;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto;
}
.profile-entry {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 999px;
  padding: 7px 10px;
  color: rgba(248, 251, 255, 0.78);
  background: rgba(255, 255, 255, 0.07);
}
.profile-entry:hover {
  color: #fff;
  border-color: rgba(125, 211, 252, 0.42);
  background: rgba(125, 211, 252, 0.12);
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
  color: #cffafe;
  font-size: 13px;
  font-weight: 900;
}
.logout-btn {
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  padding: 8px 13px;
  color: #fef3c7;
  background: rgba(255, 255, 255, 0.08);
  cursor: pointer;
  font-weight: 800;
}
.logout-btn:hover {
  border-color: rgba(253, 230, 138, 0.5);
  background: rgba(253, 230, 138, 0.12);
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
