import { apiFetch } from './client'
import type { Accessory, Area, Branch, CafeTable, Floor, FloorMap, SeatQuote } from '../types'

/** Lấy danh sách chi nhánh */
export function fetchBranches(): Promise<Branch[]> {
  return apiFetch<Branch[]>('/api/v1/branches')
}

export function fetchTables(): Promise<CafeTable[]> {
  return apiFetch<CafeTable[]>('/api/v1/tables')
}

export function fetchFloorMap(): Promise<FloorMap[]> {
  return apiFetch<FloorMap[]>('/api/v1/floors/map')
}

export function fetchFloors(): Promise<Floor[]> {
  return apiFetch<Floor[]>('/api/v1/floors')
}

export function fetchAreas(): Promise<Area[]> {
  return apiFetch<Area[]>('/api/v1/areas')
}

export interface AreaPayload {
  branchId: number
  floorId: number
  name: string
  description: string
  pricingMode: 'HOURLY' | 'COMBO'
  hourlyRate: number
  comboPrice: number | null
  comboDurationMinutes: number | null
  comboIncludesDrink: boolean
  comboDrinkNote: string | null
}

/** Tạo khu + bảng giá */
export function createArea(payload: AreaPayload): Promise<Area> {
  return apiFetch<Area>('/api/v1/areas', { method: 'POST', body: payload })
}

/** Cập nhật khu + setup giá */
export function updateArea(id: number, payload: AreaPayload): Promise<Area> {
  return apiFetch<Area>(`/api/v1/areas/${id}`, { method: 'PUT', body: payload })
}

export function deleteArea(id: number): Promise<void> {
  return apiFetch<void>(`/api/v1/areas/${id}`, { method: 'DELETE' })
}

export function fetchTableAccessories(tableId: number): Promise<Accessory[]> {
  return apiFetch<Accessory[]>(`/api/v1/tables/${tableId}/accessories`)
}

export function quoteTable(tableId: number, start: string, end: string): Promise<SeatQuote> {
  const query = new URLSearchParams({ start, end })
  return apiFetch<SeatQuote>(`/api/v1/tables/${tableId}/quote?${query}`)
}
