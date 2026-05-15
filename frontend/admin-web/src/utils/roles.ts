export type AdminRoleCode = 'ADMIN_SUPER' | 'ADMIN_CONTENT' | 'ADMIN_REVIEW' | 'ADMIN_USER' | 'ADMIN_AUDIT';

export const ADMIN_ROLE_LABELS: Record<AdminRoleCode, string> = {
  ADMIN_SUPER: '超级管理员',
  ADMIN_CONTENT: '内容管理员',
  ADMIN_REVIEW: '审核管理员',
  ADMIN_USER: '用户管理员',
  ADMIN_AUDIT: '审计管理员'
};

const ROLE_HOME: Record<AdminRoleCode, string> = {
  ADMIN_SUPER: '/dashboard',
  ADMIN_CONTENT: '/movies',
  ADMIN_REVIEW: '/reviews',
  ADMIN_USER: '/users',
  ADMIN_AUDIT: '/logs'
};

const ROLE_PATHS: Record<AdminRoleCode, string[]> = {
  ADMIN_SUPER: ['/dashboard', '/users', '/movies', '/reviews', '/reports', '/permissions', '/configs', '/logs'],
  ADMIN_CONTENT: ['/dashboard', '/movies', '/reviews', '/reports', '/configs'],
  ADMIN_REVIEW: ['/dashboard', '/reviews', '/reports'],
  ADMIN_USER: ['/dashboard', '/users'],
  ADMIN_AUDIT: ['/dashboard', '/logs']
};

export function isAdminRole(roleCode?: string): roleCode is AdminRoleCode {
  return Boolean(roleCode && roleCode in ADMIN_ROLE_LABELS);
}

export function adminHomeByRole(roleCode?: string): string {
  return isAdminRole(roleCode) ? ROLE_HOME[roleCode] : '/dashboard';
}

export function roleLabel(roleCode?: string): string {
  return isAdminRole(roleCode) ? ADMIN_ROLE_LABELS[roleCode] : '后台角色';
}

export function canAccessAdminPath(roleCode: string | undefined, path: string): boolean {
  if (!isAdminRole(roleCode)) {
    return false;
  }
  return ROLE_PATHS[roleCode].some((allowedPath) => path === allowedPath || path.startsWith(`${allowedPath}/`));
}
