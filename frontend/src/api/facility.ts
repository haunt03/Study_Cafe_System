import { apiFetch } from './client'
import type { CafeTable } from '../types'

/** Lấy danh sách bàn toàn chi nhánh */
export function fetchTables(): Promise<CafeTable[]> {
  return apiFetch<CafeTable[]>('/api/v1/tables')
}
