import { apiFetch } from './client'
import type { CafeTable } from '../types'

export interface Branch {
  id: number
  code: string
  name: string
  address: string | null
  status: string
}

/** Lấy danh sách chi nhánh */
export function fetchBranches(): Promise<Branch[]> {
  return apiFetch<Branch[]>('/api/v1/branches')
}

/** Lấy danh sách bàn toàn chi nhánh */
export function fetchTables(): Promise<CafeTable[]> {
  return apiFetch<CafeTable[]>('/api/v1/tables')
}
