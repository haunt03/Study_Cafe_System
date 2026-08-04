import { apiFetch } from './client'
import type { OrderItem, OrderTicket, Payment } from '../types'

export interface CreateOrderPayload {
  visitId: number
  branchId: number
  staffId?: number
}

/** Tạo order mới gắn với visit */
export function createOrder(payload: CreateOrderPayload): Promise<OrderTicket> {
  return apiFetch<OrderTicket>('/api/v1/orders', {
    method: 'POST',
    body: payload,
  })
}

/** Thêm món vào order */
export function addOrderItem(
  orderId: number,
  menuItemId: number,
  quantity: number,
): Promise<OrderItem> {
  return apiFetch<OrderItem>(`/api/v1/orders/${orderId}/items`, {
    method: 'POST',
    body: { menuItemId, quantity },
  })
}

/** Xác nhận order trước khi thanh toán */
export function confirmOrder(orderId: number): Promise<OrderTicket> {
  return apiFetch<OrderTicket>(`/api/v1/orders/${orderId}/confirm`, {
    method: 'POST',
  })
}

/** Danh sách order của một visit */
export function listVisitOrders(visitId: number): Promise<OrderTicket[]> {
  return apiFetch<OrderTicket[]>(`/api/v1/visits/${visitId}/orders`)
}

/** Thanh toán visit */
export function payVisit(visitId: number, method: string): Promise<Payment> {
  return apiFetch<Payment>(`/api/v1/payments/visits/${visitId}`, {
    method: 'POST',
    body: { method },
  })
}
