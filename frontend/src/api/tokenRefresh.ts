import * as authApi from './auth'
import { setTokens, getAccessToken, getRefreshToken } from './client'

const TOKEN_EXPIRY_BUFFER_MS = 60_000 // Refresh 1 minute before expiry

let isRefreshing = false
let refreshSubscribers: Array<(token: string) => void> = []

function subscribeTokenRefresh(cb: (token: string) => void): void {
  refreshSubscribers.push(cb)
}

function onRefreshComplete(newToken: string): void {
  refreshSubscribers.forEach((cb) => cb(newToken))
  refreshSubscribers = []
}

/**
 * Handle token refresh on 401 errors.
 * Returns { success: true, shouldRetry: true } if refresh succeeded and request should be retried.
 * Returns { success: false, shouldRetry: false } if refresh failed and user should be logged out.
 */
export async function handleTokenRefresh(): Promise<{ success: boolean; shouldRetry: boolean }> {
  if (isRefreshing) {
    // Another request is already refreshing, wait for it
    return new Promise((resolve) => {
      subscribeTokenRefresh(() => resolve({ success: true, shouldRetry: true }))
    })
  }

  isRefreshing = true
  const refreshToken = getRefreshToken()

  if (!refreshToken) {
    isRefreshing = false
    return { success: false, shouldRetry: false }
  }

  try {
    const tokens = await authApi.refresh(refreshToken)
    setTokens(tokens.accessToken, tokens.refreshToken)
    onRefreshComplete(tokens.accessToken)
    isRefreshing = false
    return { success: true, shouldRetry: true }
  } catch {
    isRefreshing = false
    return { success: false, shouldRetry: false }
  }
}

/**
 * Check if the current access token is expired or about to expire.
 */
export function isTokenExpired(): boolean {
  const token = getAccessToken()
  if (!token) return true
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
    const expMs = payload.exp * 1000
    return Date.now() >= expMs - TOKEN_EXPIRY_BUFFER_MS
  } catch {
    return true
  }
}
