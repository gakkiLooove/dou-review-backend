<template>
  <div class="profile-page page-shell">
    <section class="dream-panel profile-card">
      <el-skeleton v-if="loading" :rows="5" animated />
      <template v-else>
        <div class="avatar">{{ initials }}</div>
        <div class="profile-main">
          <span class="emotion-chip">{{ roleText(user?.roleCode) }}</span>
          <h1>{{ user?.nickname || '未登录观众' }}</h1>
          <p>{{ user?.mobile || '登录后可查看账号资料、通知和影评互动记录。' }}</p>
          <div class="profile-actions">
            <el-button type="primary" @click="refreshProfile">刷新资料</el-button>
            <el-button @click="$router.push('/messages')">消息中心</el-button>
            <el-button @click="$router.push('/reviews/new')">写影评</el-button>
          </div>
        </div>
      </template>
    </section>

    <section class="profile-grid">
      <article class="dream-panel stat-panel">
        <strong>{{ user?.userId ?? '-' }}</strong>
        <span>用户编号</span>
      </article>
      <article class="dream-panel stat-panel">
        <strong>{{ user?.roleCode ?? '-' }}</strong>
        <span>角色码</span>
      </article>
      <article class="dream-panel stat-panel">
        <strong>API</strong>
        <span>资料来自 /user/auth/me</span>
      </article>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { currentUserApi, type UserInfo } from '@/api/modules/auth';
import { useAuthStore } from '@/stores/auth';

const authStore = useAuthStore();
const user = ref<UserInfo | null>(authStore.userInfo);
const loading = ref(false);

const initials = computed(() => (user.value?.nickname || '梦').slice(0, 1));

const roleText = (roleCode?: string) => ({
  USER: '普通用户',
  ADMIN_CONTENT: '内容管理员',
  ADMIN_REVIEW: '审核管理员',
  ADMIN_USER: '用户管理员',
  ADMIN_AUDIT: '审计管理员',
  ADMIN_SUPER: '超级管理员'
}[roleCode || ''] ?? '访客');

const refreshProfile = async () => {
  try {
    loading.value = true;
    const { data } = await currentUserApi();
    user.value = data.data;
    authStore.userInfo = data.data;
    ElMessage.success('资料已刷新');
  } catch (error) {
    console.error(error);
    ElMessage.error('资料加载失败，请重新登录');
  } finally {
    loading.value = false;
  }
};

onMounted(refreshProfile);
</script>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.profile-card {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 24px;
  align-items: center;
  padding: 32px;
}

.avatar {
  display: grid;
  width: 112px;
  height: 112px;
  place-items: center;
  border: 1px solid rgba(255,255,255,0.22);
  border-radius: 50%;
  color: #08111f;
  background: linear-gradient(135deg, #7dd3fc, #fde68a);
  font-size: 44px;
  font-weight: 900;
}

.profile-main h1 {
  margin: 16px 0 8px;
  font-size: clamp(34px, 6vw, 64px);
}

.profile-main p {
  color: rgba(248,251,255,0.72);
}

.profile-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.profile-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.stat-panel {
  padding: 24px;
}

.stat-panel strong {
  display: block;
  color: #fff;
  font-size: 30px;
}

.stat-panel span {
  color: rgba(248,251,255,0.62);
}

@media (max-width: 760px) {
  .profile-card,
  .profile-grid {
    grid-template-columns: 1fr;
  }
}
</style>
