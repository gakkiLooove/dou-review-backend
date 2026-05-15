<template>
  <div class="stargate-auth">
    <div class="gate-visual">
      <div class="orbit orbit-a" />
      <div class="orbit orbit-b" />
      <div class="gate-core">DR</div>
      <div class="floating-ticket ticket">
        <span>TONIGHT</span>
        <strong>豆影时光</strong>
        <p>登录后按角色进入用户社区或管理后台。</p>
      </div>
    </div>

    <section class="auth-panel dream-panel">
      <span class="kicker">WELCOME BACK</span>
      <h1>欢迎回来</h1>
      <p>登录后可以写影评、收藏好片；管理员会自动进入后台工作台。</p>

      <div class="login-mode-switch" role="tablist" aria-label="登录方式">
        <button
          type="button"
          :class="{ active: loginMode === 'password' }"
          role="tab"
          :aria-selected="loginMode === 'password'"
          @click="setLoginMode('password')"
        >
          密码登录
        </button>
        <button
          type="button"
          :class="{ active: loginMode === 'sms' }"
          role="tab"
          :aria-selected="loginMode === 'sms'"
          @click="setLoginMode('sms')"
        >
          验证码登录
        </button>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="auth-form">
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="form.mobile" maxlength="11" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item v-if="loginMode === 'password'" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入登录密码" />
        </el-form-item>
        <el-form-item v-else label="验证码" prop="code">
          <div class="sms-row">
            <el-input v-model="form.code" maxlength="6" placeholder="请输入短信验证码" />
            <el-button :disabled="smsCountdown > 0 || smsSending" @click="sendCode">
              {{ smsCountdown > 0 ? `${smsCountdown}s` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <button type="button" class="login-beam" :disabled="loading" @click="submit">
          {{ loading ? '正在登录...' : loginMode === 'password' ? '进入豆影时光' : '验证码登录' }}
        </button>
      </el-form>

      <div class="auth-links">
        <RouterLink to="/register">还没有账号？立即注册</RouterLink>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue';
import { RouterLink } from 'vue-router';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import { loginApi, sendSmsCodeApi, smsLoginApi } from '@/api/modules/auth';
import { redirectByRole } from '@/utils/authRedirect';

const loading = ref(false);
const smsSending = ref(false);
const smsCountdown = ref(0);
const loginMode = ref<'password' | 'sms'>('password');
const formRef = ref<FormInstance>();
const form = reactive({
  mobile: '',
  password: '',
  code: ''
});
const rules = computed<FormRules<typeof form>>(() => ({
  mobile: [{ required: true, pattern: /^1\d{10}$/, message: '请输入有效手机号', trigger: 'blur' }],
  password: loginMode.value === 'password' ? [{ required: true, min: 8, message: '密码至少8位', trigger: 'blur' }] : [],
  code: loginMode.value === 'sms' ? [{ required: true, len: 6, message: '请输入6位验证码', trigger: 'blur' }] : []
}));

let smsTimer: number | undefined;

const setLoginMode = (mode: 'password' | 'sms') => {
  loginMode.value = mode;
  formRef.value?.clearValidate();
};

const startCountdown = () => {
  smsCountdown.value = 60;
  window.clearInterval(smsTimer);
  smsTimer = window.setInterval(() => {
    smsCountdown.value -= 1;
    if (smsCountdown.value <= 0) {
      window.clearInterval(smsTimer);
    }
  }, 1000);
};

const sendCode = async () => {
  if (!/^1\d{10}$/.test(form.mobile)) {
    ElMessage.warning('请先输入有效手机号');
    return;
  }
  smsSending.value = true;
  try {
    const res = await sendSmsCodeApi({ mobile: form.mobile, scene: 'LOGIN' });
    if (res.data.code !== 0) {
      ElMessage.error(res.data.message || '验证码发送失败');
      return;
    }
    ElMessage.success('验证码已发送');
    startCountdown();
  } finally {
    smsSending.value = false;
  }
};

const submit = async () => {
  if (!formRef.value) return;
  const valid = await formRef.value.validate().catch(() => false);
  if (!valid) return;
  loading.value = true;
  try {
    const res = loginMode.value === 'password'
      ? await loginApi({ mobile: form.mobile, password: form.password })
      : await smsLoginApi({ mobile: form.mobile, code: form.code });
    if (res.data.code !== 0 || !res.data.data) {
      ElMessage.error(res.data.message || '登录失败');
      return;
    }
    ElMessage.success('星门已打开');
    await redirectByRole(res.data.data);
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '登录请求失败，请确认后端服务已启动');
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

.login-mode-switch {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  margin-top: 20px;
  padding: 6px;
  border: 1px solid rgba(255,255,255,0.16);
  border-radius: 18px;
  background: rgba(255,255,255,0.08);
}

.login-mode-switch button {
  min-height: 42px;
  border: 0;
  border-radius: 13px;
  color: rgba(248,251,255,0.78);
  background: transparent;
  cursor: pointer;
  font-weight: 900;
}

.login-mode-switch button.active {
  color: #090814;
  background: linear-gradient(135deg, #7dd3fc, #f0abfc);
  box-shadow: 0 10px 24px rgba(125,211,252,0.22);
}

.login-mode-switch button:not(.active):hover {
  color: #fff;
  background: rgba(255,255,255,0.1);
}

.sms-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 116px;
  gap: 10px;
  width: 100%;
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
}
</style>
