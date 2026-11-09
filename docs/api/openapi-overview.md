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
- `GET /visits/{id}/detail`, `GET /bookings/{id}/detail` — chi tiết đơn (STAFF+)
- `GET /tables/{id}/quote?start=&end=` — báo giá phí ngồi
- `POST /bookings/{id}/prepay` — trả trước và xác nhận giữ chỗ
- `GET /visits/{id}/bill` — phí ngồi, món, tiền trả trước, số còn thu
- `GET /dashboard/profit?from=&to=&day=` — doanh thu, giá vốn, lợi nhuận theo ngày và theo giờ (MANAGER, ADMIN)
- `GET /operations/board` — upcoming / inProgress / completed (STAFF+)
- `GET /bookings` (optional `?customerId=`), `GET /bookings/{id}`
- `POST /bookings`, `POST /bookings/{id}/confirm`, `/cancel`, `/expire`
- `POST /visits/check-in`, `GET /visits/active/{tableId}`
- `GET|POST /menu/categories`, `PUT /menu/categories/{id}`; equivalent `/menu/items`
  - GET menu: STAFF, MANAGER, ADMIN; write: MANAGER, ADMIN
- `POST /orders`, `POST /orders/{id}/items`, `/confirm`; `GET /visits/{visitId}/orders`
- `POST /payments/visits/{visitId}`
- `GET /members/me?userId=`, `GET /members/{userId}`, `POST /members`
- `GET /dashboard/summary` (MANAGER, ADMIN)
- `GET /inventory/**` (MANAGER, ADMIN)
- `GET /audit`, `GET /notifications`

Swagger UI is exposed at `/swagger-ui/index.html`; the OpenAPI document is at `/api-docs`.
