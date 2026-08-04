import { apiFetch } from './client'
import type { Booking } from '../types'

export interface CreateBookingPayload {
  branchId: number
  tableId: number
  customerId: number
  startAt: string
  endAt: string
}

/** Tạo booking mới cho khách */
export function createBooking(payload: CreateBookingPayload): Promise<Booking> {
  return apiFetch<Booking>('/api/v1/bookings', {
    method: 'POST',
    body: payload,
  })
}

/** Xác nhận booking theo id */
export function confirmBooking(id: number): Promise<Booking> {
  return apiFetch<Booking>(`/api/v1/bookings/${id}/confirm`, {
    method: 'POST',
  })
}

/** Hủy booking theo id */
export function cancelBooking(id: number): Promise<Booking> {
  return apiFetch<Booking>(`/api/v1/bookings/${id}/cancel`, {
    method: 'POST',
  })
}
