import { apiFetch } from './client'
import type { Visit } from '../types'

export interface CheckInPayload {
  tableId: number
  customerId: number
  bookingId?: number
}

/** Check-in khách vào bàn (có thể kèm bookingId) */
export function checkIn(payload: CheckInPayload): Promise<Visit> {
  return apiFetch<Visit>('/api/v1/visits/check-in', {
    method: 'POST',
    body: payload,
  })
}

/** Lấy visit đang active tại bàn */
export function fetchActiveVisit(tableId: number): Promise<Visit> {
  return apiFetch<Visit>(`/api/v1/visits/active/${tableId}`)
}
