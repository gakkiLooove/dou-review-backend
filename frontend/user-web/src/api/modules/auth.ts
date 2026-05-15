import http from '@/api/http';
import type { Result } from '@/api/types';

export interface LoginDTO {
  mobile: string;
  password: string;
}

export interface RegisterDTO {
  mobile: string;
  code: string;
  password?: string;
  nickname?: string;
}

export interface SendSmsCodeDTO {
  mobile: string;
  scene: 'LOGIN' | 'REGISTER';
}

export interface SmsLoginDTO {
  mobile: string;
  code: string;
  nickname?: string;
  password?: string;
}

export interface UpdateProfileDTO {
  nickname: string;
}

export interface RefreshTokenDTO {
  refreshToken: string;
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
export const registerApi = (payload: RegisterDTO) => http.post<Result<AuthTokenVO>>('/user/auth/register', payload);
export const sendSmsCodeApi = (payload: SendSmsCodeDTO) => http.post<Result<null>>('/user/auth/sms-code', payload);
export const smsLoginApi = (payload: SmsLoginDTO) => http.post<Result<AuthTokenVO>>('/user/auth/sms-login', payload);
export const refreshApi = (payload: RefreshTokenDTO) => http.post<Result<AuthTokenVO>>('/user/auth/refresh', payload);
export const logoutApi = (payload: RefreshTokenDTO) => http.post<Result<null>>('/user/auth/logout', payload);
export const currentUserApi = () => http.get<Result<UserInfo>>('/user/auth/me');
export const updateProfileApi = (payload: UpdateProfileDTO) => http.put<Result<UserInfo>>('/user/auth/profile', payload);
