# ERD — Study Cafe Management System

Nguồn: `Business_Specification.md` §7. Database: MySQL 8.

## Sơ đồ quan hệ (Mermaid)

```mermaid
erDiagram
  BRANCH ||--o{ AREA : has
  AREA ||--o{ CAFE_TABLE : has
  BRANCH ||--o{ BOOKING : has
  BRANCH ||--o{ VISIT : has
  BRANCH ||--o{ MENU_CATEGORY : has
  BRANCH ||--o{ INGREDIENT : has
  BRANCH ||--o{ EMPLOYEE : has
  BRANCH ||--o{ MEMBER : has

  USER ||--o| CUSTOMER_PROFILE : has
  USER ||--o| EMPLOYEE_PROFILE : has
  USER ||--o{ USER_ROLE : has
  ROLE ||--o{ USER_ROLE : has

  CAFE_TABLE ||--o{ BOOKING : reserved_by
  USER ||--o{ BOOKING : places
  BOOKING ||--o| VISIT : becomes
  CAFE_TABLE ||--o{ VISIT : hosts
  USER ||--o{ VISIT : customer

  VISIT ||--o{ ORDER_TICKET : has
  ORDER_TICKET ||--o{ ORDER_ITEM : contains
  MENU_ITEM ||--o{ ORDER_ITEM : sold_as
  VISIT ||--o{ PAYMENT : settles
  PAYMENT ||--o| INVOICE : issues

  MENU_CATEGORY ||--o{ MENU_ITEM : contains
  MENU_ITEM ||--o{ RECIPE_LINE : bom
  INGREDIENT ||--o{ RECIPE_LINE : used_in
  INGREDIENT ||--o{ INVENTORY_TX : movements

  MEMBER ||--o{ VOUCHER : owns
  USER ||--o{ AUDIT_LOG : acts
  USER ||--o{ NOTIFICATION : receives

  SEAT_TIME_PACKAGE ||--o{ SEAT_TIME_EXTENSION : used_in
  VISIT ||--o{ SEAT_TIME_EXTENSION : extends

  BRANCH {
    bigint id PK
    varchar code UK
    varchar name
    varchar address
    varchar status
  }

  AREA {
    bigint id PK
    bigint branch_id FK
    varchar name
  }

  CAFE_TABLE {
    bigint id PK
    bigint branch_id FK
    bigint area_id FK
    varchar code
    int capacity
    varchar status
  }

  USER {
    bigint id PK
    varchar email UK
    varchar phone UK
    varchar password_hash
    varchar status
  }

  ROLE {
    bigint id PK
    varchar code UK
  }

  BOOKING {
    bigint id PK
    bigint branch_id FK
    bigint table_id FK
    bigint customer_id FK
    datetime start_at
    datetime end_at
    varchar status
  }

  VISIT {
    bigint id PK
    bigint branch_id FK
    bigint table_id FK
    bigint customer_id FK
    bigint booking_id FK
    datetime checked_in_at
    datetime checked_out_at
    varchar status
  }

  ORDER_TICKET {
    bigint id PK
    bigint visit_id FK
    varchar status
  }

  ORDER_ITEM {
    bigint id PK
    bigint order_id FK
    bigint menu_item_id FK
    int quantity
    decimal unit_price
  }

  PAYMENT {
    bigint id PK
    bigint visit_id FK
    decimal amount
    varchar status
  }

  MENU_CATEGORY {
    bigint id PK
    bigint branch_id FK
    varchar name
  }

  MENU_ITEM {
    bigint id PK
    bigint category_id FK
    varchar name
    decimal price
    boolean sold_out
  }

  INGREDIENT {
    bigint id PK
    bigint branch_id FK
    varchar name
    decimal stock_qty
  }

  RECIPE_LINE {
    bigint id PK
    bigint menu_item_id FK
    bigint ingredient_id FK
    decimal qty
  }

  MEMBER {
    bigint id PK
    bigint user_id FK
    varchar tier
    int points
  }

  AUDIT_LOG {
    bigint id PK
    bigint actor_id FK
    varchar action
    varchar entity_type
    bigint entity_id
  }
```

## Ghi chú mapping

| Spec name | Table name | Lý do |
|-----------|------------|-------|
| Table | `cafe_table` | `table` là từ khóa SQL |
| Order | `order_ticket` | `order` là từ khóa SQL |

## Indexes quan trọng

- `user(email)`, `user(phone)` — unique (BR 4.1)
- `booking(table_id, start_at, end_at, status)` — chống overbook
- `visit(table_id, status)` — một Visit ACTIVE / bàn
- `cafe_table(area_id)`, `cafe_table(branch_id, code)` unique
