import http from '@/api/http';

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

export interface Result<T> {
  code: number;
  message: string;
  data: T;
  traceId: string;
  timestamp: string;
}

export const loginApi = (payload: LoginDTO) => http.post<Result<AuthTokenVO>>('/user/auth/login', payload);
