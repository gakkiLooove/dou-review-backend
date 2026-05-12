import type { Router } from 'vue-router';
import { useAuthStore } from '@/stores/auth';

export function setupRoutePermission(router: Router): void {
  router.beforeEach((to) => {
    const authStore = useAuthStore();
    const isPublic = to.meta.public === true;
    if (!isPublic && !authStore.isLoggedIn) {
      return '/login';
    }
    if ((to.path === '/login' || to.path === '/register') && authStore.isLoggedIn) {
      return '/';
    }
    return true;
  });
}
