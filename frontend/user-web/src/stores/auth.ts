import { defineStore } from 'pinia';
import type { AuthTokenVO, UserInfo } from '@/api/modules/auth';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    accessToken: '',
    refreshToken: '',
    expiresAt: 0,
    userInfo: null as UserInfo | null
  }),
  getters: {
    isTokenValid: (state) => Boolean(state.accessToken) && Date.now() < state.expiresAt,
    isLoggedIn(): boolean {
      return this.isTokenValid && Boolean(this.refreshToken);
    }
  },
  actions: {
    hydrate() {
      const raw = localStorage.getItem('dou-review-user-auth');
      if (!raw) {
        return;
      }
      try {
        const parsed = JSON.parse(raw) as {
          accessToken: string;
          refreshToken: string;
          expiresAt: number;
          userInfo: UserInfo | null;
        };
        this.accessToken = parsed.accessToken ?? '';
        this.refreshToken = parsed.refreshToken ?? '';
        this.expiresAt = parsed.expiresAt ?? 0;
        this.userInfo = parsed.userInfo ?? null;
      } catch {
        this.clearSession();
      }
    },
    setSession(authData: AuthTokenVO) {
      this.accessToken = authData.accessToken;
      this.refreshToken = authData.refreshToken;
      this.expiresAt = Date.now() + authData.expiresIn * 1000;
      this.userInfo = authData.userInfo;
      localStorage.setItem(
        'dou-review-user-auth',
        JSON.stringify({
          accessToken: this.accessToken,
          refreshToken: this.refreshToken,
          expiresAt: this.expiresAt,
          userInfo: this.userInfo
        })
      );
    },
    setDemoSession(roleCode: 'USER' | 'CONTENT_AUDITOR' | 'SUPER_ADMIN' = 'USER') {
      const demoMap = {
        USER: { userId: 1, mobile: '13800000000', nickname: '梦境观众' },
        CONTENT_AUDITOR: { userId: 2, mobile: '13800000001', nickname: '内容审核员' },
        SUPER_ADMIN: { userId: 3, mobile: '13800000002', nickname: '超级管理员' }
      };
      const user = demoMap[roleCode];
      this.setSession({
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
      });
    },
    clearSession() {
      this.accessToken = '';
      this.refreshToken = '';
      this.expiresAt = 0;
      this.userInfo = null;
      localStorage.removeItem('dou-review-user-auth');
    }
  }
});
