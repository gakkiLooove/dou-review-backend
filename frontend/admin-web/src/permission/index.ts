import type { Router } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '@/stores/auth';
import { redirectToUnifiedLogin } from '@/utils/authRedirect';
import { adminHomeByRole, canAccessAdminPath, isAdminRole } from '@/utils/roles';

export function setupRoutePermission(router: Router): void {
  router.beforeEach((to) => {
    const authStore = useAuthStore();
    const isPublic = to.meta.public === true;
    if (to.path === '/login' && authStore.isLoggedIn) {
      return adminHomeByRole(authStore.primaryRole);
    }
    if (to.path === '/login' && !authStore.isLoggedIn) {
      redirectToUnifiedLogin();
      return false;
    }
    if (!isPublic && !authStore.isLoggedIn) {
      redirectToUnifiedLogin(to.fullPath);
      return false;
    }
    if (!isPublic && authStore.primaryRole && !isAdminRole(authStore.primaryRole)) {
      ElMessage.warning('当前角色无后台访问权限');
      authStore.clearSession();
      redirectToUnifiedLogin(to.fullPath);
      return false;
    }
    if (!isPublic && !canAccessAdminPath(authStore.primaryRole, to.path)) {
      ElMessage.warning('当前账号无权访问该后台页面');
      return adminHomeByRole(authStore.primaryRole);
    }
    return true;
  });
}
