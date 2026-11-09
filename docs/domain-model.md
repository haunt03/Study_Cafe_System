# Domain Model — Study Cafe Management System

Nguồn: `Business_Specification.md` v1.0. Không thay đổi Business Rule.

## Bounded Contexts

| Context | Aggregates chính | Phase |
|---------|------------------|-------|
| Identity & Access | User, Role | 1 |
| Facility | Branch, Area, Table | 1 |
| Booking | Booking | 1 |
| Visit | Visit, SeatTimePackage, SeatTimeExtension | 1 |
| Catalog | MenuCategory, MenuItem | 2 |
| Ordering / POS | Order, OrderItem, Payment, Invoice | 2 |
| Inventory | Ingredient, Recipe, InventoryTransaction | 2 |
| HR | Employee, Shift, Attendance | 2–3 |
| Loyalty | Member, Voucher, Promotion | 3 |
| Notification | Notification | 3 |
| Analytics | Dashboard projections (read model) | 3 |
| Audit | AuditLog | Cross-cutting |

## Aggregate Roots & Entities

### Identity

```
User (AR)
  id, email*, phone*, passwordHash, status{ACTIVE,LOCKED}, roles[]
  CustomerProfile?
  EmployeeProfile?
```

**Rules:** Email/SĐT duy nhất. User LOCKED không đăng nhập / đặt bàn / check-in.

### Facility

```
Branch (AR)
  Floor
    Area (pricingMode HOURLY|COMBO, hourlyRate, combo…)
      Table
        Accessory (LAMP, OUTLET, CHARGER, OTHER)
```

**Rules:** Một khu thuộc một tầng; một bàn thuộc một khu. Walk-in check-in chỉ khi EMPTY; đặt trước BOOKED → CHECKIN.

### Visit

Check-in bắt đầu tính giờ. Trước checkout phải kiểm tra đủ phụ kiện bàn. OK → EMPTY; DAMAGED → MAINTENANCE. Phí ngồi theo giá khu.

### Booking

```
Booking (AR)
  id, branchId, tableId, customerId
  startAt, endAt, status{PENDING, CONFIRMED, CHECKED_IN, CANCELLED, EXPIRED}
  confirmedAt?, cancelledAt?, expiredAt?
```

**Rules:** Không overbook. Booking quá 15 phút chưa check-in ⇒ EXPIRED.

### Visit

```
Visit (AR)
  id, branchId, tableId, customerId, bookingId?
  checkedInAt, checkedOutAt?
  status{ACTIVE, COMPLETED, CANCELLED}
  seatTimeStartedAt, seatTimeEndedAt?
  extensions[]
```

**Rules:** Một bàn chỉ một Visit ACTIVE. Check-in tự bắt đầu tính giờ. Thanh toán kết thúc Visit và giải phóng bàn.

### Seat Time

```
SeatTimePackage (AR)
  id, branchId, name, durationMinutes, price, active

SeatTimeExtension (Entity)
  visitId, packageId, minutes, amount, createdAt
```

### Catalog

```
MenuCategory (AR)
  id, branchId, name, sortOrder

MenuItem (AR)
  id, categoryId, branchId, name, price, soldOut, active
```

### Ordering / POS

```
Order (AR)
  id, visitId, branchId, status{DRAFT, CONFIRMED, PAID, CANCELLED}
  items[] → OrderItem(menuItemId, qty, unitPrice, lineTotal)
  createdByStaffId

Payment (AR)
  id, visitId, orderIds[], amount, method, status{PENDING, SUCCESS, FAILED}
  paidAt?

Invoice
  id, paymentId, code, issuedAt, total
```

**Rules:** Một Visit có nhiều Order. Không thanh toán Draft. Điểm thành viên chỉ cộng sau thanh toán thành công.

### Inventory

```
Ingredient (AR)
  id, branchId, name, unit, stockQty, reorderLevel

Recipe (BOM)
  menuItemId → lines[{ingredientId, qty}]

InventoryTransaction
  id, ingredientId, type{IN, OUT, ADJUST}, qty, refType, refId, createdAt
```

**Rules:** Bán hàng tự trừ kho. Không đủ nguyên liệu thì không bán.

### HR / Loyalty / Notification

```
Employee: profile, shifts, attendance
Member: tier{SILVER,GOLD,DIAMOND}, points, vouchers
Notification: type, recipientId, payload, sentAt
Promotion: rules, validity
AuditLog: actorId, action, entityType, entityId, at, detail
```

## Domain Events (gợi ý)

- `UserLocked` / `UserUnlocked`
- `BookingConfirmed` / `BookingCancelled` / `BookingExpired`
- `VisitCheckedIn` / `VisitCheckedOut`
- `OrderConfirmed` / `PaymentSucceeded`
- `InventoryInsufficient` / `StockDeducted`
- `MemberPointsEarned`

## Core Invariants (BR §5)

1. Một bàn chỉ có một Visit đang hoạt động.
2. Một Booking chỉ gắn với một bàn tại cùng thời điểm (no overbook).
3. Check-in tự động bắt đầu tính giờ.
4. Thanh toán kết thúc Visit; bàn EMPTY nếu kiểm tra đồ OK, MAINTENANCE nếu hỏng.
5. Điểm thành viên chỉ cộng sau thanh toán thành công.
6. Mọi thao tác quan trọng phải ghi Audit Log.
7. Không checkout khi chưa kiểm tra đủ phụ kiện của bàn.
