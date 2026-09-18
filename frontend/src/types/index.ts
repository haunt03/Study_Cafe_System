export type RoleCode = 'ADMIN' | 'MANAGER' | 'STAFF' | 'CUSTOMER'

export type TableStatus =
  | 'EMPTY'
  | 'BOOKED'
  | 'CHECKIN'
  | 'CLEANING'
  | 'MAINTENANCE'

export interface TokenResponse {
  accessToken: string
  refreshToken: string
  userId: number
  email: string
  roles: string[]
}

export interface UserResponse {
  id: number
  email: string
  phone: string
  status: string
}

export interface JwtPayload {
  sub: string
  uid?: number
  roles?: string[]
  exp?: number
  iat?: number
}

export interface Branch {
  id: number
  code: string
  name: string
  address: string | null
  status: string
}

export interface CafeTable {
  id: number
  branchId: number
  areaId: number
  code: string
  capacity: number
  status: TableStatus
}

export interface Booking {
  id: number
  branchId: number
  tableId: number
  customerId: number
  startAt: string
  endAt: string
  status: string
}

export interface Visit {
  id: number
  branchId: number
  tableId: number
  customerId: number
  bookingId: number | null
  checkedInAt: string
  status: string
}

export interface MenuItem {
  id: number
  categoryId: number
  branchId: number
  name: string
  price: number
  soldOut: boolean
  active: boolean
}

export interface OrderTicket {
  id: number
  visitId: number
  branchId: number
  createdByStaffId: number | null
  status: string
  createdAt: string
}

export interface OrderItem {
  id: number
  orderId: number
  menuItemId: number
  quantity: number
  unitPrice: number
}

export interface Payment {
  id: number
  visitId: number
  amount: number
  method: string
  status: string
  paidAt: string
}

export interface TopItem {
  name: string
  quantitySold: number
  revenue: number
}

export interface DashboardSummary {
  revenueToday: number
  tableOccupancy: Record<string, number>
  topItems: TopItem[]
}

export interface ApiError {
  message: string
}
