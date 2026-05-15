import type { AuthTokenVO } from '@/api/modules/auth';
import { useAuthStore } from '@/stores/auth';

const ADMIN_BASE_URL = (import.meta.env.VITE_ADMIN_BASE_URL || 'http://127.0.0.1:5174').replace(/\/$/, '');
const ADMIN_PROBE_TIMEOUT_MS = 1500;
const REDIRECT_QUERY_KEY = 'redirect';

export function isAdminRole(roleCode?: string): boolean {
  return Boolean(roleCode && roleCode.startsWith('ADMIN_'));
}

export function adminHomeByRole(roleCode?: string): string {
  if (roleCode === 'ADMIN_CONTENT') {
    return '/movies';
  }
  if (roleCode === 'ADMIN_REVIEW') {
    return '/reviews';
  }
  return '/dashboard';
}

export function writeAdminHandoff(authData: AuthTokenVO): void {
  const payload = encodeURIComponent(JSON.stringify(authData));
  document.cookie = `dou_review_auth_handoff=${payload}; Max-Age=90; Path=/; SameSite=Lax`;
}

export async function redirectByRole(authData: AuthTokenVO): Promise<void> {
  const roleCode = authData.roleCode || authData.userInfo?.roleCode;
  if (isAdminRole(roleCode)) {
    const reachable = await canReachAdminWeb();
    if (!reachable) {
      throw new Error(`管理端未启动，请先运行 admin-web 并打开 ${ADMIN_BASE_URL}`);
    }
    writeAdminHandoff(authData);
    window.location.href = resolveAdminRedirect(roleCode);
    return;
  }
  useAuthStore().setSession(authData);
  window.location.href = resolveUserRedirect();
}

function currentRedirectParam(): string | null {
  return new URLSearchParams(window.location.search).get(REDIRECT_QUERY_KEY);
}

function pathWithQueryAndHash(url: URL): string {
  return `${url.pathname}${url.search}${url.hash}`;
}

function isAuthPage(path: string): boolean {
  return path === '/login' || path === '/register' || path.startsWith('/login?') || path.startsWith('/register?');
}

function resolveUserRedirect(): string {
  const rawRedirect = currentRedirectParam();
  if (!rawRedirect) {
    return '/';
  }
  try {
    const target = new URL(rawRedirect, window.location.origin);
    const path = pathWithQueryAndHash(target);
    if (target.origin !== window.location.origin || isAuthPage(path)) {
      return '/';
    }
    return path;
  } catch {
    return '/';
  }
}

function resolveAdminRedirect(roleCode?: string): string {
  const rawRedirect = currentRedirectParam();
  const fallbackPath = adminHomeByRole(roleCode);
  if (!rawRedirect) {
    return `${ADMIN_BASE_URL}${fallbackPath}`;
  }
  try {
    const adminBase = new URL(ADMIN_BASE_URL);
    const target = new URL(rawRedirect, ADMIN_BASE_URL);
    const path = pathWithQueryAndHash(target);
    if (target.origin !== adminBase.origin || path === '/login' || path.startsWith('/login?')) {
      return `${ADMIN_BASE_URL}${fallbackPath}`;
    }
    return `${ADMIN_BASE_URL}${path}`;
  } catch {
    return `${ADMIN_BASE_URL}${fallbackPath}`;
  }
}

async function canReachAdminWeb(): Promise<boolean> {
  const controller = new AbortController();
  const timeout = window.setTimeout(() => controller.abort(), ADMIN_PROBE_TIMEOUT_MS);
  try {
    await fetch(ADMIN_BASE_URL, {
      method: 'GET',
      mode: 'no-cors',
      cache: 'no-store',
      signal: controller.signal
    });
    return true;
  } catch {
    return false;
  } finally {
    window.clearTimeout(timeout);
  }
}
