import { apiFetch } from './client'
import type { TokenResponse, UserResponse } from '../types'

/** Đăng nhập — không gửi Bearer token */
export function login(email: string, password: string): Promise<TokenResponse> {
  return apiFetch<TokenResponse>('/api/v1/auth/login', {
    method: 'POST',
    auth: false,
    body: { email, password },
  })
}

/** Đăng ký tài khoản mới */
export function register(
  email: string,
  phone: string,
  password: string,
): Promise<UserResponse> {
  return apiFetch<UserResponse>('/api/v1/auth/register', {
    method: 'POST',
    auth: false,
    body: { email, phone, password },
  })
}

/** Làm mới access token bằng refresh token */
export function refresh(refreshToken: string): Promise<TokenResponse> {
  return apiFetch<TokenResponse>('/api/v1/auth/refresh', {
    method: 'POST',
    auth: false,
    body: { refreshToken },
  })
}
