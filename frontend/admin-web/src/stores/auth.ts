import { defineStore } from 'pinia';
import type { AuthTokenVO, UserInfo } from '@/api/modules/auth';

const STORAGE_KEY = 'dou-review-admin-auth';
const HANDOFF_COOKIE = 'dou_review_auth_handoff';

function roleCodesFromAuth(authData: AuthTokenVO): string[] {
  const roleCode = authData.roleCode || authData.userInfo?.roleCode;
  return roleCode ? [roleCode] : [];
}

function readCookie(name: string): string | null {
  const item = document.cookie
    .split('; ')
    .find((row) => row.startsWith(`${name}=`));
  return item ? item.slice(name.length + 1) : null;
}

function clearCookie(name: string): void {
  document.cookie = `${name}=; Max-Age=0; Path=/; SameSite=Lax`;
}

export const useAuthStore = defineStore('admin-auth', {
  state: () => ({
    accessToken: '',
    refreshToken: '',
    expiresAt: 0,
    roleCodes: [] as string[],
    userInfo: null as UserInfo | null
  }),
  getters: {
    token: (state) => state.accessToken,
    isLoggedIn: (state) => Boolean(state.accessToken) && Date.now() < state.expiresAt,
    primaryRole: (state) => state.roleCodes[0] ?? state.userInfo?.roleCode ?? ''
  },
  actions: {
    hydrate() {
      this.consumeHandoff();
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) {
        return;
      }
      try {
        const parsed = JSON.parse(raw) as {
          accessToken: string;
          refreshToken: string;
          expiresAt: number;
          roleCodes: string[];
          userInfo: UserInfo | null;
        };
        this.accessToken = parsed.accessToken ?? '';
        this.refreshToken = parsed.refreshToken ?? '';
        this.expiresAt = parsed.expiresAt ?? 0;
        this.roleCodes = parsed.roleCodes ?? [];
        this.userInfo = parsed.userInfo ?? null;
      } catch {
        this.clearSession();
      }
    },
    consumeHandoff() {
      const raw = readCookie(HANDOFF_COOKIE);
      if (!raw) {
        return;
      }
      try {
        const parsed = JSON.parse(decodeURIComponent(raw)) as AuthTokenVO;
        this.setSessionFromAuth(parsed);
      } finally {
        clearCookie(HANDOFF_COOKIE);
      }
    },
    setSessionFromAuth(authData: AuthTokenVO) {
      this.accessToken = authData.accessToken;
      this.refreshToken = authData.refreshToken;
      this.expiresAt = Date.now() + authData.expiresIn * 1000;
      this.roleCodes = roleCodesFromAuth(authData);
      this.userInfo = authData.userInfo;
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({
          accessToken: this.accessToken,
          refreshToken: this.refreshToken,
          expiresAt: this.expiresAt,
          roleCodes: this.roleCodes,
          userInfo: this.userInfo
        })
      );
    },
    setSession(token: string, roleCodes: string[]) {
      this.accessToken = token;
      this.refreshToken = '';
      this.expiresAt = Date.now() + 60 * 60 * 24 * 1000;
      this.roleCodes = roleCodes;
      this.userInfo = {
        userId: 0,
        mobile: '',
        nickname: roleCodes.includes('CONTENT_AUDITOR') ? '内容审核员' : '超级管理员',
        roleCode: roleCodes[0] ?? 'SUPER_ADMIN'
      };
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({
          accessToken: this.accessToken,
          refreshToken: this.refreshToken,
          expiresAt: this.expiresAt,
          roleCodes: this.roleCodes,
          userInfo: this.userInfo
        })
      );
    },
    setDemoSession(roleCode: 'CONTENT_AUDITOR' | 'SUPER_ADMIN' = 'SUPER_ADMIN') {
      this.setSession(`demo-${roleCode.toLowerCase()}-token`, [roleCode]);
    },
    clearSession() {
      this.accessToken = '';
      this.refreshToken = '';
      this.expiresAt = 0;
      this.roleCodes = [];
      this.userInfo = null;
      localStorage.removeItem(STORAGE_KEY);
    }
  }
});
