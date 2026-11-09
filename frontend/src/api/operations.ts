import { apiFetch } from './client'
import type { BookingDetail, OperationsBoard, VisitDetail } from '../types'

/** Bảng đơn: upcoming / in-progress / completed */
export function fetchOperationsBoard(): Promise<OperationsBoard> {
  return apiFetch<OperationsBoard>('/api/v1/operations/board')
}

export function fetchVisitDetail(visitId: number): Promise<VisitDetail> {
  return apiFetch<VisitDetail>(`/api/v1/visits/${visitId}/detail`)
}

export function fetchBookingDetail(bookingId: number): Promise<BookingDetail> {
  return apiFetch<BookingDetail>(`/api/v1/bookings/${bookingId}/detail`)
}
