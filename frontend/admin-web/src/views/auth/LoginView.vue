<template>
  <div class="admin-stargate">
    <section class="control-gate">
      <div class="scan-line" />
      <div class="core">DR</div>
      <h1>放映后台星门</h1>
      <p>审核员进入异常梦境处理台，管理员进入梦境控制室。</p>
    </section>

    <section class="login-console admin-card">
      <span>CONTROL AUTH</span>
      <h2>身份校验</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="form.mobile" maxlength="11" placeholder="13800000001 / 13800000002" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="演示密码：Demo123456" />
        </el-form-item>
        <button type="button" class="login-button" :disabled="loading" @click="submit">
          {{ loading ? '校验中...' : '进入控制室' }}
        </button>
      </el-form>

      <div class="demo-row">
        <button type="button" @click="demoLogin('ADMIN_CONTENT')">
          <span>审核员</span>
          <strong>异常梦境处理台</strong>
        </button>
        <button type="button" @click="demoLogin('ADMIN_SUPER')">
          <span>超级管理员</span>
          <strong>梦境控制室</strong>
        </button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { loginApi } from '@/api/modules/auth';
import { useAuthStore } from '@/stores/auth';

type AdminRole = 'ADMIN_CONTENT' | 'ADMIN_SUPER';

const router = useRouter();
const authStore = useAuthStore();
const loading = ref(false);
const formRef = ref<FormInstance>();
const form = reactive({
  mobile: '',
  password: ''
});
const rules: FormRules<typeof form> = {
  mobile: [{ required: true, pattern: /^1\d{10}$/, message: '请输入有效手机号', trigger: 'blur' }],
  password: [{ required: true, min: 8, message: '密码至少8位', trigger: 'blur' }]
};

const homeByRole = (roleCode: string) => roleCode === 'ADMIN_CONTENT' || roleCode === 'ADMIN_REVIEW' ? '/reports' : '/dashboard';
const demoAccountMap: Record<AdminRole, { mobile: string; password: string }> = {
  ADMIN_CONTENT: { mobile: '13800000001', password: 'Demo123456' },
  ADMIN_SUPER: { mobile: '13800000002', password: 'Demo123456' }
};

const submit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate();
  loading.value = true;
  try {
    const res = await loginApi(form);
    if (res.data.code !== 0 || !res.data.data) {
      ElMessage.error(res.data.message || '登录失败');
      return;
    }
    const roleCode = res.data.data.roleCode || res.data.data.userInfo?.roleCode;
    if (roleCode === 'USER') {
      ElMessage.error('普通观众请从用户端星门进入');
      return;
    }
    authStore.setSessionFromAuth(res.data.data);
    ElMessage.success('控制室星门已打开');
    await router.push(homeByRole(roleCode));
  } finally {
    loading.value = false;
  }
};

const demoLogin = async (roleCode: AdminRole) => {
  loading.value = true;
  try {
    const res = await loginApi(demoAccountMap[roleCode]);
    if (res.data.code !== 0 || !res.data.data) {
      ElMessage.error(res.data.message || '演示账号登录失败，请确认后端和数据库已启动');
      return;
    }
    authStore.setSessionFromAuth(res.data.data);
    ElMessage.success('已登录后台演示身份');
    await router.push(homeByRole(res.data.data.roleCode));
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.admin-stargate {
  display: grid;
  grid-template-columns: minmax(360px, 1fr) minmax(360px, 500px);
  gap: 36px;
  min-height: 100vh;
  padding: clamp(24px, 6vw, 70px);
  background:
    radial-gradient(circle at 22% 18%, rgba(125,211,252,0.2), transparent 30%),
    radial-gradient(circle at 80% 12%, rgba(240,171,252,0.14), transparent 30%),
    #070b15;
}

.control-gate {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  overflow: hidden;
  border: 1px solid rgba(125,211,252,0.18);
  border-radius: 26px;
  padding: 40px;
  background:
    linear-gradient(90deg, rgba(125,211,252,0.08) 1px, transparent 1px),
    linear-gradient(0deg, rgba(125,211,252,0.06) 1px, transparent 1px),
    rgba(14,22,40,0.78);
  background-size: 44px 44px;
}

.scan-line {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent, rgba(125,211,252,0.16), transparent);
  animation: scan 3.8s linear infinite;
}

.core {
  display: grid;
  width: 96px;
  height: 96px;
  place-items: center;
  border-radius: 50%;
  color: #070b15;
  background: radial-gradient(circle at 30% 20%, #fff, #7dd3fc 70%);
  box-shadow: 0 0 60px rgba(125,211,252,0.58);
  font-size: 26px;
  font-weight: 900;
}

.control-gate h1 {
  position: relative;
  margin: 28px 0 12px;
  color: #fff;
  font-size: clamp(48px, 8vw, 96px);
  line-height: 0.94;
}

.control-gate p {
  position: relative;
  max-width: 560px;
  color: rgba(234,244,255,0.7);
  line-height: 1.8;
}

.login-console {
  align-self: center;
  padding: 32px;
}

.login-console > span {
  color: #7dd3fc;
  font-weight: 900;
  letter-spacing: 2px;
}

.login-console h2 {
  margin: 16px 0 20px;
  color: #fff;
  font-size: 36px;
}

.login-button {
  width: 100%;
  border: 0;
  border-radius: 999px;
  padding: 14px 18px;
  color: #070b15;
  background: linear-gradient(135deg, #7dd3fc, #86efac);
  cursor: pointer;
  font-weight: 900;
}

.demo-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-top: 18px;
}

.demo-row button {
  border: 1px solid rgba(125,211,252,0.22);
  border-radius: 18px;
  padding: 14px 12px;
  color: #eaf4ff;
  background: rgba(125,211,252,0.08);
  cursor: pointer;
}

.demo-row span,
.demo-row strong {
  display: block;
}

.demo-row strong {
  margin-top: 6px;
  color: #fde68a;
  font-size: 12px;
}

@keyframes scan {
  0% { transform: translateY(-100%); }
  100% { transform: translateY(100%); }
}

@media (max-width: 900px) {
  .admin-stargate {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 520px) {
  .admin-stargate {
    padding: 16px;
  }

  .demo-row {
    grid-template-columns: 1fr;
  }
}
</style>
