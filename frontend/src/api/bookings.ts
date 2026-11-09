import { apiFetch } from './client'
import type { Booking } from '../types'

export interface CreateBookingPayload {
  branchId: number
  tableId: number
  customerId: number
  startAt: string
  endAt: string
}

/** Lấy danh sách bookings */
export function fetchBookings(): Promise<Booking[]> {
  return apiFetch<Booking[]>('/api/v1/bookings')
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

/** Check-in khách từ booking */
export function checkInBooking(id: number): Promise<any> {
  return apiFetch(`/api/v1/bookings/${id}/check-in`, {
    method: 'POST',
  })
}
