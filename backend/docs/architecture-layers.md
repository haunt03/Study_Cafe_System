# Backend Layered Architecture

The Study Cafe backend follows a strict layered architecture. Each layer has a single responsibility and may only depend on the layer directly below it.

## Layer Overview

```
HTTP Request
     │
     ▼
Controller  ──►  DTO (request) in, DTO (response) out
     │
     ▼
Service     ──►  business rules, orchestration, transactions
     │
     ▼
Repository  ──►  persistence (Spring Data JPA)
     │
     ▼
Domain      ──►  entities, value objects, domain rules
```

## Package Structure

| Package | Role |
|---------|------|
| `controller/{module}/` | REST endpoints; accepts request DTOs, delegates to services, maps domain results to response DTOs |
| `dto/{module}/request/` | Incoming API payloads (Java records with validation annotations) |
| `dto/{module}/response/` | Outgoing API payloads (Java records) |
| `mapper/{module}/` | Spring `@Component` classes with `toResponse` methods converting domain entities to response DTOs |
| `service/{module}/` | Application/business logic; the only layer that calls repositories |
| `repository/{module}/` | Spring Data JPA interfaces |
| `domain/{module}/` | JPA entities and pure domain logic (e.g. `OverbookChecker`) |
| `exception/` | Shared exception types |
| `config/` | Spring configuration, security, JWT, data initialization |

## Request Flow Example

**POST `/api/v1/bookings`**

1. `BookingController` receives `CreateBookingRequest` (request DTO).
2. Controller calls `BookingService.create(...)`.
3. Service validates the customer, checks availability via domain rules, saves via `BookingRepository`.
4. Service returns a `Booking` domain entity.
5. Controller passes the entity to `BookingMapper.toResponse(...)`.
6. Controller returns `BookingResponse` (response DTO).

## Rules

- **Controllers never call repositories.** They inject services and mappers only.
- **Services return domain entities** (or simple internal records for aggregate read queries like dashboard summaries).
- **Mappers are stateless** `@Component` classes; one per module.
- **Request/response records live in `dto/`**, not nested inside controllers.
- **Business rules stay in domain entities and services** — the refactor changed structure, not behavior.
- **REST paths are unchanged** from the original API.

## Modules

| Module | Controller | Service | Mapper |
|--------|-----------|---------|--------|
| identity | `AuthController`, `UserController` | `AuthService`, `UserAdminService` | `AuthMapper`, `UserMapper` |
| facility | `FacilityController` | `FacilityService` | `FacilityMapper` |
| booking | `BookingController` | `BookingService` | `BookingMapper` |
| visit | `VisitController` | `VisitService` | `VisitMapper` |
| catalog | `CatalogController` | `CatalogService` | `CatalogMapper` |
| ordering | `OrderController` | `OrderService`, `PaymentService` | `OrderMapper` |
| inventory | `InventoryController` | `InventoryService` | `InventoryMapper` |
| dashboard | `DashboardController` | `DashboardService` | `DashboardMapper` |
| notification | `NotificationController` | `NotificationService` | `NotificationMapper` |
| audit | `AuditController` | `AuditService` | `AuditMapper` |
| loyalty | — | `MemberService` | — (internal, used by `PaymentService`) |

## Adding a New Endpoint

1. Add request/response records under `dto/{module}/`.
2. Add or extend a service method that returns a domain entity.
3. Add a `toResponse` method on the module mapper.
4. Add a controller method that wires request → service → mapper → response.

Do not skip layers or return JPA entities directly from controllers.
