<template>
  <div class="admin-login-redirect">
    <section class="redirect-card admin-card">
      <span>UNIFIED LOGIN</span>
      <h1>正在前往统一登录页</h1>
      <p>管理端不再单独展示登录表单，身份校验统一从用户端星门进入。</p>
      <el-button type="primary" @click="goLogin">立即前往</el-button>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { redirectToUnifiedLogin } from '@/utils/authRedirect';

const goLogin = () => {
  redirectToUnifiedLogin();
};

onMounted(goLogin);
</script>

<style scoped>
.admin-login-redirect {
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 24px;
  background:
    radial-gradient(circle at 24% 18%, rgba(47,128,237,0.16), transparent 30%),
    radial-gradient(circle at 78% 12%, rgba(255,138,61,0.14), transparent 28%),
    #f5f7fb;
}

.redirect-card {
  width: min(520px, 100%);
  padding: 34px;
}

.redirect-card > span {
  color: var(--admin-blue);
  font-weight: 900;
  letter-spacing: 2px;
}

.redirect-card h1 {
  margin: 16px 0 12px;
  color: var(--admin-text);
  font-size: clamp(34px, 6vw, 58px);
  line-height: 1;
}

.redirect-card p {
  margin: 0 0 24px;
  color: var(--admin-muted);
  line-height: 1.8;
}
</style>
