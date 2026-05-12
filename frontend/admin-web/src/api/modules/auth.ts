import http from '@/api/http';
import type { Result } from '@/api/types';

export interface LoginDTO {
  mobile: string;
  password: string;
}

export interface UserInfo {
  userId: number;
  mobile: string;
  nickname: string;
  roleCode: string;
}

export interface AuthTokenVO {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  userId: number;
  roleCode: string;
  userInfo: UserInfo;
}

export const loginApi = (payload: LoginDTO) => http.post<Result<AuthTokenVO>>('/user/auth/login', payload);
