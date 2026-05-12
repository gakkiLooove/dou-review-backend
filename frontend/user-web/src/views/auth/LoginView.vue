<template>
  <div class="stargate-auth">
    <div class="gate-visual">
      <div class="orbit orbit-a" />
      <div class="orbit orbit-b" />
      <div class="gate-core">DR</div>
      <div class="floating-ticket ticket">
        <span>TONIGHT</span>
        <strong>梦境影院</strong>
        <p>登录后，系统会根据角色把你送往对应放映厅。</p>
      </div>
    </div>

    <section class="auth-panel dream-panel">
      <span class="kicker">STARGATE LOGIN</span>
      <h1>星门登录</h1>
      <p>观众进入梦境影院，审核员与管理员进入放映后台。</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="auth-form">
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="form.mobile" maxlength="11" placeholder="13800000000 / 13800000001 / 13800000002" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="演示密码：Demo123456" />
        </el-form-item>
        <button type="button" class="login-beam" :disabled="loading" @click="submit">
          {{ loading ? '星门校验中...' : '穿过星门' }}
        </button>
      </el-form>

      <div class="demo-identities">
        <button v-for="identity in demoIdentities" :key="identity.roleCode" type="button" @click="demoLogin(identity.roleCode)">
          <span>{{ identity.name }}</span>
          <strong>{{ identity.target }}</strong>
        </button>
      </div>

      <div class="auth-links">
        <RouterLink to="/register">还没有梦票？去领取</RouterLink>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { RouterLink } from 'vue-router';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import { loginApi } from '@/api/modules/auth';
import { redirectByRole } from '@/utils/authRedirect';

type DemoRole = 'USER' | 'ADMIN_CONTENT' | 'ADMIN_SUPER';

const loading = ref(false);
const formRef = ref<FormInstance>();
const form = reactive({
  mobile: '',
  password: ''
});
const demoIdentities: Array<{ roleCode: DemoRole; name: string; target: string }> = [
  { roleCode: 'USER', name: '普通观众', target: '梦境影院' },
  { roleCode: 'ADMIN_CONTENT', name: '内容管理员', target: '异常梦境处理台' },
  { roleCode: 'ADMIN_SUPER', name: '超级管理员', target: '梦境控制室' }
];
const demoAccountMap: Record<DemoRole, { mobile: string; password: string }> = {
  USER: { mobile: '13800000000', password: 'Demo123456' },
  ADMIN_CONTENT: { mobile: '13800000001', password: 'Demo123456' },
  ADMIN_SUPER: { mobile: '13800000002', password: 'Demo123456' }
};
const rules: FormRules<typeof form> = {
  mobile: [{ required: true, pattern: /^1\d{10}$/, message: '请输入有效手机号', trigger: 'blur' }],
  password: [{ required: true, min: 8, message: '密码至少8位', trigger: 'blur' }]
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
    ElMessage.success('星门已打开');
    await redirectByRole(res.data.data);
  } finally {
    loading.value = false;
  }
};

const demoLogin = async (roleCode: DemoRole) => {
  loading.value = true;
  try {
    const res = await loginApi(demoAccountMap[roleCode]);
    if (res.data.code !== 0 || !res.data.data) {
      ElMessage.error(res.data.message || '演示账号登录失败，请确认后端和数据库已启动');
      return;
    }
    ElMessage.success('已登录演示身份');
    await redirectByRole(res.data.data);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.stargate-auth {
  position: relative;
  display: grid;
  grid-template-columns: minmax(360px, 0.9fr) minmax(360px, 520px);
  gap: 42px;
  min-height: 100vh;
  overflow: hidden;
  padding: clamp(24px, 6vw, 70px);
  background:
    radial-gradient(circle at 24% 22%, rgba(125,211,252,0.22), transparent 32%),
    radial-gradient(circle at 72% 12%, rgba(240,171,252,0.18), transparent 30%),
    #090814;
}

.gate-visual {
  position: relative;
  min-height: 560px;
}

.orbit {
  position: absolute;
  left: 50%;
  top: 50%;
  border: 1px solid rgba(125,211,252,0.26);
  border-radius: 50%;
  transform: translate(-50%, -50%);
}

.orbit-a {
  width: min(52vw, 560px);
  height: min(52vw, 560px);
  box-shadow: 0 0 80px rgba(125,211,252,0.26);
}

.orbit-b {
  width: min(36vw, 380px);
  height: min(36vw, 380px);
  border-color: rgba(240,171,252,0.34);
  animation: pulse 4s ease-in-out infinite;
}

.gate-core {
  position: absolute;
  left: 50%;
  top: 50%;
  display: grid;
  width: 148px;
  height: 148px;
  place-items: center;
  border-radius: 50%;
  color: #090814;
  background: radial-gradient(circle at 30% 20%, #fff, #7dd3fc 64%, #f0abfc);
  box-shadow: 0 0 80px rgba(125,211,252,0.7);
  font-size: 36px;
  font-weight: 900;
  transform: translate(-50%, -50%);
}

.floating-ticket {
  position: absolute;
  right: 5%;
  bottom: 12%;
  width: min(320px, 78%);
  padding: 22px;
  transform: rotate(-4deg);
  animation: floaty 4.8s ease-in-out infinite;
}

.floating-ticket span {
  color: #7c2d12;
  font-weight: 900;
}

.floating-ticket strong {
  display: block;
  margin: 8px 0;
  font-size: 28px;
}

.floating-ticket p {
  color: rgba(49,37,19,0.72);
  line-height: 1.6;
}

.auth-panel {
  align-self: center;
  padding: 34px;
}

.kicker {
  color: #cffafe;
  font-weight: 900;
  letter-spacing: 2px;
}

.auth-panel h1 {
  margin: 16px 0 10px;
  font-size: clamp(48px, 7vw, 82px);
  line-height: 0.92;
}

.auth-panel > p {
  color: rgba(248,251,255,0.72);
  line-height: 1.8;
}

.auth-form {
  margin-top: 24px;
}

.login-beam {
  width: 100%;
  border: 0;
  border-radius: 999px;
  padding: 14px 18px;
  color: #090814;
  background: linear-gradient(135deg, #7dd3fc, #f0abfc, #fde68a);
  cursor: pointer;
  font-weight: 900;
  box-shadow: 0 0 38px rgba(125,211,252,0.32);
}

.login-beam:disabled {
  cursor: not-allowed;
  opacity: 0.7;
}

.demo-identities {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-top: 18px;
}

.demo-identities button {
  border: 1px solid rgba(255,255,255,0.14);
  border-radius: 18px;
  padding: 14px 10px;
  color: #fff;
  background: rgba(255,255,255,0.08);
  cursor: pointer;
}

.demo-identities span,
.demo-identities strong {
  display: block;
}

.demo-identities strong {
  margin-top: 6px;
  color: #fef3c7;
  font-size: 12px;
}

.auth-links {
  margin-top: 18px;
  text-align: center;
}

.auth-links a {
  color: #cffafe;
  font-weight: 800;
}

@keyframes pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.72; }
  50% { transform: translate(-50%, -50%) scale(1.08); opacity: 1; }
}

@media (max-width: 920px) {
  .stargate-auth {
    grid-template-columns: 1fr;
  }

  .gate-visual {
    min-height: 300px;
  }
}

@media (max-width: 560px) {
  .stargate-auth {
    padding: 16px;
  }

  .demo-identities {
    grid-template-columns: 1fr;
  }
}
</style>
