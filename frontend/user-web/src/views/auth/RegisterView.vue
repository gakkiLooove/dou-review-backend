<template>
  <div class="ticket-register">
    <section class="register-card dream-panel">
      <span class="kicker">DREAM TICKET</span>
      <h1>领取梦票</h1>
      <p>注册后你会以普通观众身份进入梦境影院，管理员账号由系统预置。</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="form.mobile" maxlength="11" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" maxlength="32" placeholder="给你的放映席起个名字" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="至少8位，包含字母和数字" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password placeholder="再次输入密码" />
        </el-form-item>
        <button type="button" class="register-beam" :disabled="loading" @click="submit">
          {{ loading ? '正在打印梦票...' : '打印我的梦票' }}
        </button>
      </el-form>

      <RouterLink class="back-login" to="/login">已有梦票，返回星门</RouterLink>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { RouterLink } from 'vue-router';
import type { FormInstance, FormRules } from 'element-plus';
import { ElMessage } from 'element-plus';
import { registerApi } from '@/api/modules/auth';
import { redirectByRole } from '@/utils/authRedirect';

const formRef = ref<FormInstance>();
const loading = ref(false);
const form = reactive({
  mobile: '',
  nickname: '',
  password: '',
  confirmPassword: ''
});
const rules: FormRules<typeof form> = {
  mobile: [{ required: true, pattern: /^1\d{10}$/, message: '请输入有效手机号', trigger: 'blur' }],
  password: [{ required: true, min: 8, message: '密码至少8位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次密码不一致'));
          return;
        }
        callback();
      },
      trigger: 'blur'
    }
  ]
};

const submit = async () => {
  if (!formRef.value) return;
  await formRef.value.validate();
  loading.value = true;
  try {
    const res = await registerApi({
      mobile: form.mobile,
      password: form.password,
      nickname: form.nickname || undefined
    });
    if (res.data.code !== 0 || !res.data.data) {
      ElMessage.error(res.data.message || '注册失败');
      return;
    }
    ElMessage.success('梦票已打印');
    await redirectByRole(res.data.data);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.ticket-register {
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 24px;
  background:
    radial-gradient(circle at 24% 16%, rgba(253,230,138,0.2), transparent 28%),
    radial-gradient(circle at 78% 22%, rgba(125,211,252,0.18), transparent 32%),
    #090814;
}

.register-card {
  width: min(560px, 100%);
  padding: 34px;
}

.kicker {
  color: #fef3c7;
  font-weight: 900;
  letter-spacing: 2px;
}

.register-card h1 {
  margin: 16px 0 10px;
  font-size: clamp(46px, 8vw, 82px);
  line-height: 0.92;
}

.register-card p {
  color: rgba(248,251,255,0.72);
  line-height: 1.8;
}

.register-beam {
  width: 100%;
  border: 0;
  border-radius: 999px;
  padding: 14px 18px;
  color: #090814;
  background: linear-gradient(135deg, #fde68a, #7dd3fc);
  cursor: pointer;
  font-weight: 900;
}

.back-login {
  display: block;
  margin-top: 18px;
  color: #cffafe;
  text-align: center;
  font-weight: 900;
}
</style>
