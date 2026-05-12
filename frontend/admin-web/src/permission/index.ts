import type { Router } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '@/stores/auth';

const AUDITOR_ALLOWED_PATHS = ['/dashboard', '/reports', '/reviews'];
const ADMIN_ROLES = ['SUPER_ADMIN', 'ADMIN'];

export function setupRoutePermission(router: Router): void {
  router.beforeEach((to) => {
    const authStore = useAuthStore();
    const isPublic = to.meta.public === true;
    if (!isPublic && !authStore.isLoggedIn) {
      return '/login';
    }
    if (to.path === '/login' && authStore.isLoggedIn) {
      return authStore.primaryRole === 'CONTENT_AUDITOR' ? '/reports' : '/dashboard';
    }
    if (!isPublic && authStore.primaryRole === 'CONTENT_AUDITOR' && !AUDITOR_ALLOWED_PATHS.includes(to.path)) {
      ElMessage.warning('内容审核员只能进入审核相关页面');
      return '/reports';
    }
    if (!isPublic && authStore.primaryRole && authStore.primaryRole !== 'CONTENT_AUDITOR' && !ADMIN_ROLES.includes(authStore.primaryRole)) {
      ElMessage.warning('当前角色无后台访问权限');
      return '/login';
    }
    return true;
  });
}
