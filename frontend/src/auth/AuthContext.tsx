import {
  createContext,
  useCallback,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import * as authApi from '../api/auth'
import { clearTokens, setTokens } from '../api/client'
import type { JwtPayload, RoleCode } from '../types'

interface AuthState {
  email: string | null
  userId: number | null
  roles: RoleCode[]
  isAuthenticated: boolean
}

interface AuthContextValue extends AuthState {
  login: (email: string, password: string) => Promise<void>
  register: (email: string, phone: string, password: string) => Promise<void>
  logout: () => void
  hasRole: (...roles: RoleCode[]) => boolean
}

const AuthContext = createContext<AuthContextValue | null>(null)

/** Giải mã payload JWT (phần base64 giữa) — không verify chữ ký phía client */
function decodeJwt(token: string): JwtPayload | null {
  try {
    const parts = token.split('.')
    if (parts.length < 2) return null
    const json = atob(parts[1].replace(/-/g, '+').replace(/_/g, '/'))
    return JSON.parse(json) as JwtPayload
  } catch {
    return null
  }
}

/** Khôi phục session từ localStorage khi reload trang */
function stateFromStorage(): AuthState {
  const token = localStorage.getItem('accessToken')
  if (!token) {
    return { email: null, userId: null, roles: [], isAuthenticated: false }
  }
  const payload = decodeJwt(token)
  if (!payload?.sub) {
    return { email: null, userId: null, roles: [], isAuthenticated: false }
  }
  const roles = (payload.roles ?? ['CUSTOMER']) as RoleCode[]
  return {
    email: payload.sub,
    userId: payload.uid ?? null,
    roles,
    isAuthenticated: true,
  }
}

/** Lưu token và cập nhật context sau login/refresh */
function applyTokens(
  tokens: {
    accessToken: string
    refreshToken: string
    userId?: number
    email?: string
    roles?: string[]
  },
  setState: (s: AuthState) => void,
): void {
  setTokens(tokens.accessToken, tokens.refreshToken)
  const payload = decodeJwt(tokens.accessToken)
  const roles = (tokens.roles ?? payload?.roles ?? ['CUSTOMER']) as RoleCode[]
  setState({
    email: tokens.email ?? payload?.sub ?? null,
    userId: tokens.userId ?? payload?.uid ?? null,
    roles,
    isAuthenticated: true,
  })
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<AuthState>(stateFromStorage)

  const login = useCallback(async (email: string, password: string) => {
    const tokens = await authApi.login(email, password)
    applyTokens(tokens, setState)
  }, [])

  const register = useCallback(
    async (email: string, phone: string, password: string) => {
      await authApi.register(email, phone, password)
    },
    [],
  )

  const logout = useCallback(() => {
    clearTokens()
    setState({ email: null, userId: null, roles: [], isAuthenticated: false })
  }, [])

  const hasRole = useCallback(
    (...check: RoleCode[]) => check.some((r) => state.roles.includes(r)),
    [state.roles],
  )

  const value = useMemo<AuthContextValue>(
    () => ({
      ...state,
      login,
      register,
      logout,
      hasRole,
    }),
    [state, login, register, logout, hasRole],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

/** Hook lấy auth context — bắt buộc bọc trong AuthProvider */
export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
