<template>
  <el-container class="layout">
    <el-aside width="236px" class="aside">
      <div class="title">
        <span class="mark">DR</span>
        <span>梦境控制室</span>
      </div>
      <el-menu :default-active="activePath" router>
        <el-menu-item index="/dashboard">仪表盘</el-menu-item>
        <el-menu-item index="/users">用户管理</el-menu-item>
        <el-menu-item index="/movies">内容管理</el-menu-item>
        <el-menu-item index="/reviews">影评管理</el-menu-item>
        <el-menu-item index="/reports">举报中心</el-menu-item>
        <el-menu-item index="/permissions">权限中心</el-menu-item>
        <el-menu-item index="/configs">配置中心</el-menu-item>
        <el-menu-item index="/logs">日志审计</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div>
          <strong>放映后台</strong>
          <span>调度梦境、情绪潮汐与异常信号</span>
        </div>
        <div class="header-actions">
          <el-tag type="success">{{ authStore.userInfo?.nickname || '梦境在线' }}</el-tag>
          <button class="logout-btn" type="button" @click="logout">退出控制室</button>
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
import { useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const activePath = computed(() => route.path);

const logout = async () => {
  authStore.clearSession();
  ElMessage.success('已退出控制室');
  await router.push('/login');
};
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: #070b15;
}
.aside {
  background:
    linear-gradient(180deg, rgba(125,211,252,0.08), transparent 28%),
    #0a1020;
  color: #fff;
  border-right: 1px solid rgba(125,211,252,0.18);
}
.title {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px;
  font-weight: 700;
}
.mark {
  display: grid;
  width: 34px;
  height: 34px;
  place-items: center;
  border-radius: 50%;
  background: radial-gradient(circle at 30% 20%, #fff, #7dd3fc 70%);
  color: #070b15;
  box-shadow: 0 0 24px rgba(125,211,252,0.55);
  font-size: 13px;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #eaf4ff;
  background: rgba(7,11,21,0.78);
  border-bottom: 1px solid rgba(125,211,252,0.18);
  backdrop-filter: blur(16px);
}
.header span {
  margin-left: 12px;
  color: rgba(234,244,255,0.56);
  font-size: 13px;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.logout-btn {
  border: 1px solid rgba(125, 211, 252, 0.28);
  border-radius: 999px;
  padding: 8px 13px;
  color: #eaf4ff;
  background: rgba(125, 211, 252, 0.08);
  cursor: pointer;
  font-weight: 800;
}
.logout-btn:hover {
  border-color: rgba(125, 211, 252, 0.55);
  background: rgba(125, 211, 252, 0.16);
}
:deep(.el-menu) {
  border-right: 0;
  background: transparent;
}
:deep(.el-menu-item) {
  color: rgba(234,244,255,0.66);
}
:deep(.el-menu-item.is-active),
:deep(.el-menu-item:hover) {
  color: #fff;
  background: rgba(125, 211, 252, 0.12);
}

@media (max-width: 760px) {
  .aside {
    width: 88px !important;
  }

  .title {
    justify-content: center;
    padding: 14px 8px;
  }

  .title span:last-child,
    .header > div:first-child span {
    display: none;
  }

  :deep(.el-menu-item) {
    height: 44px;
    padding: 0 10px !important;
    font-size: 12px;
  }
}
</style>
