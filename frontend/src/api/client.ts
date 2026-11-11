import type { ApiError } from '../types'
import { handleTokenRefresh, isTokenExpired } from './tokenRefresh'

const ACCESS_KEY = 'accessToken'
const REFRESH_KEY = 'refreshToken'

/** Lấy access token từ localStorage */
export function getAccessToken(): string | null {
  return localStorage.getItem(ACCESS_KEY)
}

/** Lưu cặp token sau đăng nhập / refresh */
export function setTokens(accessToken: string, refreshToken: string): void {
  localStorage.setItem(ACCESS_KEY, accessToken)
  localStorage.setItem(REFRESH_KEY, refreshToken)
}

/** Xóa token khi đăng xuất */
export function clearTokens(): void {
  localStorage.removeItem(ACCESS_KEY)
  localStorage.removeItem(REFRESH_KEY)
}

export function getRefreshToken(): string | null {
  return localStorage.getItem(REFRESH_KEY)
}

/** Parse thông báo lỗi từ response JSON */
async function parseError(res: Response): Promise<string> {
  try {
    const body = (await res.json()) as ApiError
    return body.message ?? `HTTP ${res.status}`
  } catch {
    return `HTTP ${res.status}`
  }
}

export class ApiClientError extends Error {
  status: number

  constructor(message: string, status: number) {
    super(message)
    this.name = 'ApiClientError'
    this.status = status
  }
}

export interface RequestOptions extends Omit<RequestInit, 'body'> {
  body?: unknown
  auth?: boolean
}

/**
 * Wrapper fetch chung — tự gắn Bearer token, xử lý lỗi API và tự động refresh token.
 */
export async function apiFetch<T>(
  path: string,
  options: RequestOptions = {},
): Promise<T> {
  const { body, auth = true, headers: extraHeaders, ...rest } = options

  const headers = new Headers(extraHeaders)
  if (body !== undefined && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }

  if (auth && getAccessToken() && isTokenExpired()) {
    const refreshResult = await handleTokenRefresh()
    if (!refreshResult.success) {
      clearTokens()
      window.location.href = '/login'
      throw new ApiClientError('Session expired', 401)
    }
  }

  if (auth) {
    const token = getAccessToken()
    if (token) {
      headers.set('Authorization', `Bearer ${token}`)
    }
  }

  let res = await fetch(path, {
    ...rest,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  // Handle 401 - attempt token refresh and retry once
  if (res.status === 401 && auth) {
    const refreshResult = await handleTokenRefresh()
    if (refreshResult.success && refreshResult.shouldRetry) {
      // Retry with new token
      const newToken = getAccessToken()
      if (newToken) {
        headers.set('Authorization', `Bearer ${newToken}`)
        res = await fetch(path, {
          ...rest,
          headers,
          body: body !== undefined ? JSON.stringify(body) : undefined,
        })
      }
    } else {
      // Refresh failed - clear tokens and redirect to login
      clearTokens()
      window.location.href = '/login'
      throw new ApiClientError('Session expired', 401)
    }
  }

  if (!res.ok) {
    const message = await parseError(res)
    throw new ApiClientError(message, res.status)
  }

  if (res.status === 204) {
    return undefined as T
  }

  return (await res.json()) as T
}
