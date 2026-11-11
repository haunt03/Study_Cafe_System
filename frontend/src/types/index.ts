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

export interface Accessory {
  id: number
  tableId: number
  name: string
  kind: string
}

export interface Area {
  id: number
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
  areaName: string | null
  floorId: number | null
  floorName: string | null
  code: string
  capacity: number
  status: TableStatus
  accessories: Accessory[]
}

export interface Floor {
  id: number
  branchId: number
  name: string
  sortOrder: number
}

export interface FloorMap {
  id: number
  branchId: number
  name: string
  sortOrder: number
  areas: { area: Area; tables: CafeTable[] }[]
}

export interface InspectionItem {
  accessoryId: number
  accessoryName: string
  result: string
  note: string | null
}

export interface Inspection {
  id: number
  visitId: number
  inspectedAt: string
  inspectorId: number | null
  allOk: boolean
  items: InspectionItem[]
}

export interface OperationsBoard {
  upcoming: Booking[]
  inProgress: Visit[]
  completed: Visit[]
}

export interface Booking {
  id: number
  branchId: number
  tableId: number
  customerId: number
  startAt: string
  endAt: string
  status: string
  prepaid: boolean
  comboId: number | null
}

export interface ComboOption {
  menuItemId: number
  name: string
  price: number
}

export interface StudyCombo {
  id: number
  branchId: number
  name: string
  price: number
  durationMinutes: number
  options: ComboOption[]
}

export interface BookingItem {
  name: string
  price: number
  included: boolean
}

export interface Visit {
  id: number
  branchId: number
  tableId: number
  customerId: number
  bookingId: number | null
  checkedInAt: string
  checkedOutAt: string | null
  status: string
}

export interface OrderLineDetail {
  id: number
  menuItemId: number
  menuItemName: string
  quantity: number
  unitPrice: number
  lineTotal: number
}

export interface OrderTicketDetail {
  order: OrderTicket
  items: OrderLineDetail[]
}

export interface VisitDetail {
  visit: Visit
  booking: Booking | null
  table: CafeTable | null
  customer: UserResponse
  orders: OrderTicketDetail[]
  payments: Payment[]
  inspection: Inspection | null
}

export interface BookingDetail {
  booking: Booking
  table: CafeTable | null
  customer: UserResponse
  visit: Visit | null
  comboName: string | null
  items: BookingItem[]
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
  visitId: number | null
  bookingId: number | null
  amount: number
  method: string
  status: string
  kind: string
  paidAt: string
}

export interface SeatQuote {
  tableId: number
  tableCode: string
  areaName: string
  pricingMode: string
  hourlyRate: number
  minutes: number
  seatFee: number
}

export interface VisitBill {
  visitId: number
  seatFee: number
  foodAmount: number
  prepaid: number
  due: number
}

export interface ProfitBucket {
  label: string
  revenue: number
  cogs: number
  profit: number
}

export interface ProfitReport {
  from: string
  to: string
  day: string
  byDay: ProfitBucket[]
  byHour: ProfitBucket[]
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
