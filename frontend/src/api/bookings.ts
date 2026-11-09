import { apiFetch } from './client'
import type { Booking, Payment } from '../types'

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

export function listBookings(customerId?: number): Promise<Booking[]> {
  const query = customerId ? `?customerId=${customerId}` : ''
  return apiFetch<Booking[]>(`/api/v1/bookings${query}`)
}

/** Trả trước phí ngồi và xác nhận giữ bàn */
export function prepayBooking(id: number, method: string): Promise<Payment> {
  return apiFetch<Payment>(`/api/v1/bookings/${id}/prepay`, {
    method: 'POST',
    body: { method },
  })
}

/** Check-in khách từ booking */
export function checkInBooking(id: number): Promise<unknown> {
  return apiFetch(`/api/v1/bookings/${id}/check-in`, {
    method: 'POST',
  })
}
