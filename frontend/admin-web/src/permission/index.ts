import type { Router } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '@/stores/auth';

const AUDITOR_ALLOWED_PATHS = ['/dashboard', '/reports', '/reviews'];
const ADMIN_ROLES = ['ADMIN_SUPER', 'ADMIN_CONTENT', 'ADMIN_REVIEW', 'ADMIN_USER', 'ADMIN_AUDIT'];

export function setupRoutePermission(router: Router): void {
  router.beforeEach((to) => {
    const authStore = useAuthStore();
    const isPublic = to.meta.public === true;
    if (!isPublic && !authStore.isLoggedIn) {
      return '/login';
    }
    if (to.path === '/login' && authStore.isLoggedIn) {
      return authStore.primaryRole === 'ADMIN_CONTENT' || authStore.primaryRole === 'ADMIN_REVIEW' ? '/reports' : '/dashboard';
    }
    if (!isPublic && (authStore.primaryRole === 'ADMIN_CONTENT' || authStore.primaryRole === 'ADMIN_REVIEW') && !AUDITOR_ALLOWED_PATHS.includes(to.path)) {
      ElMessage.warning('内容审核员只能进入审核相关页面');
      return '/reports';
    }
    if (!isPublic && authStore.primaryRole && !ADMIN_ROLES.includes(authStore.primaryRole)) {
      ElMessage.warning('当前角色无后台访问权限');
      return '/login';
    }
    return true;
  });
}
