const USER_BASE_URL = (import.meta.env.VITE_USER_BASE_URL || 'http://127.0.0.1:5173').replace(/\/$/, '');
const LOGIN_PATH = '/login';

function adminOrigin(): string {
  return window.location.origin;
}

function pathWithQueryAndHash(path: string): string {
  if (!path.startsWith('/') || path.startsWith('//')) {
    return '/dashboard';
  }
  return path;
}

export function unifiedLoginUrl(adminTarget?: string): string {
  const loginUrl = new URL(LOGIN_PATH, USER_BASE_URL);
  if (adminTarget) {
    const target = new URL(pathWithQueryAndHash(adminTarget), adminOrigin());
    loginUrl.searchParams.set('redirect', target.toString());
  }
  return loginUrl.toString();
}

export function redirectToUnifiedLogin(adminTarget?: string): void {
  window.location.href = unifiedLoginUrl(adminTarget);
}
