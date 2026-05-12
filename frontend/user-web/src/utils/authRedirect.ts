import type { AuthTokenVO } from '@/api/modules/auth';
import { useAuthStore } from '@/stores/auth';

const ADMIN_BASE_URL = 'http://127.0.0.1:5174';

export function isAdminRole(roleCode?: string): boolean {
  return Boolean(roleCode && roleCode.startsWith('ADMIN_'));
}

export function adminHomeByRole(roleCode?: string): string {
  return roleCode === 'ADMIN_REVIEW' || roleCode === 'ADMIN_CONTENT' ? '/reports' : '/dashboard';
}

export function writeAdminHandoff(authData: AuthTokenVO): void {
  const payload = encodeURIComponent(JSON.stringify(authData));
  document.cookie = `dou_review_auth_handoff=${payload}; Max-Age=90; Path=/; SameSite=Lax`;
}

export async function redirectByRole(authData: AuthTokenVO): Promise<void> {
  const roleCode = authData.roleCode || authData.userInfo?.roleCode;
  if (isAdminRole(roleCode)) {
    writeAdminHandoff(authData);
    window.location.href = `${ADMIN_BASE_URL}${adminHomeByRole(roleCode)}`;
    return;
  }
  useAuthStore().setSession(authData);
  window.location.href = '/';
}

export function buildDemoAuth(roleCode: 'USER' | 'ADMIN_CONTENT' | 'ADMIN_SUPER'): AuthTokenVO {
  const demoMap = {
    USER: { userId: 1, mobile: '13800000000', nickname: '梦境观众' },
    ADMIN_CONTENT: { userId: 2, mobile: '13800000001', nickname: '内容管理员' },
    ADMIN_SUPER: { userId: 3, mobile: '13800000002', nickname: '超级管理员' }
  };
  const user = demoMap[roleCode];
  return {
    accessToken: `demo-${roleCode.toLowerCase()}-access-token`,
    refreshToken: `demo-${roleCode.toLowerCase()}-refresh-token`,
    expiresIn: 60 * 60 * 24,
    userId: user.userId,
    roleCode,
    userInfo: {
      userId: user.userId,
      mobile: user.mobile,
      nickname: user.nickname,
      roleCode
    }
  };
}
