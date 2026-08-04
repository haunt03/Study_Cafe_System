Study Cafe Management System - Business Rules & Functional Specification
Version: 1.0
Mục tiêu: Tài liệu đặc tả nghiệp vụ để AI có thể sử dụng làm ngữ cảnh xây dựng hệ thống quản lý quán cà phê học tập.

1. Mục tiêu hệ thống
Xây dựng hệ thống quản lý Study Cafe hỗ trợ:
- Quản lý người dùng
- Quản lý bàn & khu vực
- Đặt bàn
- Check-in / Check-out
- Quản lý thời gian ngồi
- POS bán hàng
- Quản lý menu
- Quản lý kho
- Quản lý nhân viên
- Thành viên
- Dashboard & Báo cáo
- Thông báo
Hệ thống cần mở rộng được cho nhiều chi nhánh.
2. Vai trò
Admin: quản trị toàn hệ thống.
Manager: quản lý chi nhánh.
Staff: vận hành, check-in, POS.
Customer: đặt bàn, xem lịch sử, thành viên.
3. Luồng nghiệp vụ
Đăng ký → Đặt bàn → Check-in → Tính thời gian → Gọi món → POS → Trừ kho → Thanh toán → Check-out → Giải phóng bàn → Cập nhật Dashboard.
4. Module chức năng
4.1 User
- CRUD, RBAC, khóa tài khoản, reset mật khẩu.
Business Rule:
- Email/SĐT duy nhất.
- User bị khóa không được đăng nhập, đặt bàn hoặc check-in.

4.2 Area & Table
- Quản lý khu vực.
- Quản lý bàn.
Trạng thái:
EMPTY, BOOKED, CHECKIN, CLEANING, MAINTENANCE.
Rule:
- Một bàn chỉ thuộc một khu vực.
- Không check-in nếu bàn không ở trạng thái EMPTY.

4.3 Booking
- Đặt bàn.
- Xác nhận.
- Hủy.
- Booking hết hạn.
Rule:
- Không overbook.
- Booking quá 15 phút chưa check-in => Expired.

4.4 Visit / Check-in
- Tạo Visit khi check-in.
- Bắt đầu bộ đếm thời gian.
- Kết thúc khi thanh toán.

4.5 Seat Time
- Cấu hình gói thời gian.
- Gia hạn.
- Thu phí quá giờ.

4.6 POS
- Order.
- Order Item.
- Thanh toán.
- Hóa đơn.
Rule:
- Một Visit có nhiều Order.
- Không thanh toán Draft.

4.7 Menu
- Category.
- Menu Item.
- Giá.
- Sold Out.

4.8 Inventory
- Ingredient.
- Recipe (BOM).
- Nhập/Xuất kho.
Rule:
- Bán hàng tự trừ kho.
- Không đủ nguyên liệu thì không bán.

4.9 Employee
- Hồ sơ.
- Ca làm.
- Chấm công.

4.10 Member
- Silver/Gold/Diamond.
- Tích điểm.
- Voucher.

4.11 Dashboard
- Doanh thu.
- Công suất bàn.
- Top món.
- Khách quay lại.
- Tồn kho.

4.12 Notification
- Booking.
- Sắp hết giờ.
- Thanh toán.
- Voucher.
- Sinh nhật.
5. Business Rules cốt lõi
- Một bàn chỉ có một Visit đang hoạt động.
- Một Booking chỉ gắn với một bàn tại cùng thời điểm.
- Check-in tự động bắt đầu tính giờ.
- Thanh toán kết thúc Visit và giải phóng bàn.
- Điểm thành viên chỉ cộng sau khi thanh toán thành công.
- Mọi thao tác quan trọng phải ghi Audit Log.
6. Phân quyền
Customer: đăng ký, đặt bàn.
Staff: check-in, POS.
Manager: menu, kho, nhân viên, báo cáo.
Admin: toàn quyền.
7. Kiến trúc dữ liệu
Branch
 ├─ Area
 │   └─ Table
 ├─ Booking
 ├─ Visit
 │   ├─ Order
 │   │   └─ OrderItem
 │   └─ Payment
 ├─ MenuCategory
 │   └─ MenuItem
 ├─ Ingredient
 ├─ Recipe
 ├─ InventoryTransaction
 ├─ Employee
 ├─ Member
 ├─ Notification
 ├─ Promotion
 └─ AuditLog

User
 ├─ Role
 ├─ CustomerProfile
 └─ EmployeeProfile
8. Khuyến nghị kỹ thuật
Backend: Spring Boot 3 + Java 21
Frontend: React + Vite + TypeScript
Database: SQL Server / MySQL
Cache: Redis
Storage: MinIO/S3
Auth: JWT + Refresh Token
Realtime: WebSocket
Deployment: Docker + Nginx
Architecture: DDD + Clean Architecture
API: REST (có thể mở rộng GraphQL).
9. Roadmap
Phase 1: User, Table, Booking, Check-in.
Phase 2: POS, Menu, Inventory.
Phase 3: Member, Dashboard, Notification.
Phase 4: Multi-branch, Promotion, Payment Gateway, Mobile App.
