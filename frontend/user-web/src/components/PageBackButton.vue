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
  border: 1px solid rgba(255,255,255,0.18);
  border-radius: 999px;
  padding: 9px 14px;
  color: #ecfeff;
  background: rgba(255,255,255,0.08);
  cursor: pointer;
  font-weight: 800;
}

.page-back-button:hover {
  border-color: rgba(125,211,252,0.5);
  background: rgba(125,211,252,0.14);
}
</style>
