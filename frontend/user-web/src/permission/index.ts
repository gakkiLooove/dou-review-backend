import type { Router } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

function safeUserPath(value: unknown): string {
  if (typeof value !== 'string' || !value.startsWith('/') || value.startsWith('//')) {
    return '/';
  }
  if (value === '/login' || value === '/register' || value.startsWith('/login?') || value.startsWith('/register?')) {
    return '/';
  }
  return value;
}

export function setupRoutePermission(router: Router): void {
  router.beforeEach((to) => {
    const authStore = useAuthStore();
    const isPublic = to.meta.public === true;
    if (!isPublic && !authStore.isLoggedIn) {
      return { path: '/login', query: { redirect: to.fullPath } };
    }
    if ((to.path === '/login' || to.path === '/register') && authStore.isLoggedIn) {
      return safeUserPath(to.query.redirect);
    }
    return true;
  });
}
