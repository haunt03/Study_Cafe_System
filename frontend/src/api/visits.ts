import { apiFetch } from './client'
import type { Inspection, Visit, VisitBill } from '../types'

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

/** Phí ngồi, món, tiền trả trước và số còn phải thu */
export function fetchVisitBill(visitId: number): Promise<VisitBill> {
  return apiFetch<VisitBill>(`/api/v1/visits/${visitId}/bill`)
}

/** Gửi phiếu kiểm tra phụ kiện trước checkout */
export function submitInspection(
  visitId: number,
  inspectorId: number | null,
  items: { accessoryId: number; result: 'OK' | 'DAMAGED'; note?: string }[],
): Promise<Inspection> {
  return apiFetch<Inspection>(`/api/v1/visits/${visitId}/inspection`, {
    method: 'POST',
    body: { inspectorId, items },
  })
}

