import { apiFetch } from './client'
import type { MenuItem } from '../types'

/** Lấy toàn bộ món trong thực đơn */
export function fetchMenuItems(): Promise<MenuItem[]> {
  return apiFetch<MenuItem[]>('/api/v1/menu/items')
}
