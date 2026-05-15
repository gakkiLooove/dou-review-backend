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
      this.persist();
    },
    setUserInfo(userInfo: UserInfo | null) {
      this.userInfo = userInfo;
      this.persist();
    },
    persist() {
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
    clearSession() {
      this.accessToken = '';
      this.refreshToken = '';
      this.expiresAt = 0;
      this.userInfo = null;
      localStorage.removeItem('dou-review-user-auth');
    }
  }
});
