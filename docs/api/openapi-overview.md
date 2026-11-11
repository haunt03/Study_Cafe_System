# Study Cafe API overview

Base path: `/api/v1`. Authentication uses `Authorization: Bearer <access-token>`.

CORS is enabled for `http://localhost:5173` (Vite dev server).

## Endpoints

- `POST /auth/register`, `/auth/login`, `/auth/refresh`
  - Login/refresh trả `{ accessToken, refreshToken, userId, email, roles }`
  - JWT claims: `sub` (email), `uid` (userId), `roles`
- `GET /users`, `GET /users/{id}`, `POST /users/{id}/lock`, `/unlock`
- `GET|POST /floors`, `GET /floors/map`; `GET|POST /areas`, `/tables`; `PATCH /tables/{id}/status`
- `GET|POST /tables/{id}/accessories`
- `POST /visits/{id}/inspection`, `GET /visits/{id}/inspection` — bắt buộc trước thanh toán
- `GET /visits/{id}/detail` (STAFF+), `GET /bookings/{id}/detail` — khách chỉ xem đặt chỗ của mình
- `GET /tables/{id}/quote?start=&end=` — báo giá phí ngồi
- `POST /bookings/{id}/prepay` — trả trước và xác nhận giữ chỗ đến 15 phút sau giờ bắt đầu. Chưa trả trước chỉ giữ chỗ 15 phút kể từ lúc đặt
- `GET /combos?branchId=` — gói giờ học kèm một món. `POST /bookings` nhận `comboId`, `includedMenuItemId` và `menuItemIds` (combo tự ghép từ thực đơn)
- `GET /visits/{id}/bill` — phí ngồi, món, tiền trả trước, số còn thu
- `GET /dashboard/profit?from=&to=&day=` — doanh thu, giá vốn, lợi nhuận theo ngày và theo giờ (MANAGER, ADMIN)
- `GET /operations/board` — upcoming / inProgress / completed (STAFF+)
- `GET /bookings` — khách chỉ thấy lịch của mình; nhân viên có thể lọc `?customerId=` hoặc xem tất cả
- `GET /bookings/{id}` — khách chỉ mở lịch của mình
- `POST /bookings` trả về `id` riêng để check-in và lấy món. `POST /bookings/{id}/confirm`, `/cancel`; `POST /bookings/expire` (STAFF+) chạy thêm mỗi phút
- `GET /members/me` lấy đúng user trong JWT; `GET /members/{userId}` và `POST /members` dành cho quầy
- `POST /visits/check-in`, `GET /visits/active/{tableId}`
- `GET|POST /menu/categories`, `PUT /menu/categories/{id}`; equivalent `/menu/items`
  - GET menu: STAFF, MANAGER, ADMIN; write: MANAGER, ADMIN
- `POST /orders`, `POST /orders/{id}/items`, `/confirm`; `GET /visits/{visitId}/orders`
- `POST /payments/visits/{visitId}`
- `GET /dashboard/summary` (MANAGER, ADMIN)
- `GET /inventory/**` (MANAGER, ADMIN)
- `GET /audit`, `GET /notifications`

Swagger UI is exposed at `/swagger-ui/index.html`; the OpenAPI document is at `/api-docs`.
