# Study Cafe Management System

Hệ thống quản lý quán cà phê học tập — Backend Spring Boot (layered) + Frontend React/Vite.

Nguồn nghiệp vụ: [`docs/Business_Specification.md`](docs/Business_Specification.md) (không tự ý đổi Business Rule).

## Cấu trúc

| Thư mục | Mô tả |
|---------|--------|
| `backend/` | Spring Boot 3.4 + Java 21, JWT, Flyway, MySQL |
| `frontend/` | React + Vite + TypeScript |
| `docs/` | Domain model, ERD, API overview, kiến trúc layer |

## Backend — luồng layer

```
HTTP → Controller → Service → Repository → DB
                 ↘ Mapper → DTO Response → HTTP
```

## Chạy bằng Docker (khuyến nghị)

MySQL + Backend:

```bat
cd C:\Users\ASUS\Documents\Study_Cafe_System
docker compose up --build -d
```

- API: http://localhost:8080/api/v1
- Swagger: http://localhost:8080/swagger-ui/index.html
- MySQL host: `localhost:3307` (container nội bộ vẫn `mysql:3306`) · DB `study_cafe` · user/pass `root/root`
- Demo admin: `admin@studycafe.local` / `Admin@123`

Xem log / dừng:

```bat
docker compose logs -f backend
docker compose down
```

### Chạy local không Docker

Máy chưa có MySQL → profile `local` (H2):

```bat
cd backend
mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Có MySQL sẵn:

```bat
cd backend
mvnw.cmd spring-boot:run
```

> Windows CMD: dùng `mvnw.cmd`, không dùng `./mvnw`.

## Frontend

```bash
cd frontend
npm install
npm run dev
```

Mở http://localhost:5173 — proxy `/api` → backend `:8080`.

## Luồng nghiệp vụ chính

Đăng ký → Đặt bàn → Check-in → Order (POS) → Confirm (trừ kho) → Thanh toán → Check-out / giải phóng bàn → Dashboard.

## Tài liệu

- [Domain model](docs/domain-model.md)
- [ERD](docs/erd.md)
- [API overview](docs/api/openapi-overview.md)
- [Architecture layers](docs/architecture-layers.md)
