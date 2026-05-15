<template>
  <button class="page-back-button" type="button" @click="goBack">
    <el-icon><ArrowLeft /></el-icon>
    <span>{{ label }}</span>
  </button>
</template>

<script setup lang="ts">
import { ArrowLeft } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';

const props = withDefaults(defineProps<{
  label?: string;
  fallback?: string;
}>(), {
  label: '返回上一层',
  fallback: '/'
});

const router = useRouter();

const goBack = async () => {
  const previous = window.history.state?.back;
  if (typeof previous === 'string' && previous) {
    router.back();
    return;
  }
  await router.push(props.fallback);
};
</script>

<style scoped>
.page-back-button {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  gap: 6px;
  border: 1px solid rgba(36,48,71,0.12);
  border-radius: 999px;
  padding: 9px 14px;
  color: var(--dr-blue);
  background: #fff;
  cursor: pointer;
  font-weight: 800;
  box-shadow: 0 10px 24px rgba(36,48,71,0.08);
}

.page-back-button:hover {
  color: var(--dr-orange);
  border-color: rgba(255,122,69,0.28);
  background: #fff7ee;
}
</style>
