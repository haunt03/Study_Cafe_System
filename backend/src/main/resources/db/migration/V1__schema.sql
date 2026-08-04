CREATE TABLE role (id BIGINT AUTO_INCREMENT PRIMARY KEY, code VARCHAR(30) NOT NULL UNIQUE);
CREATE TABLE app_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, email VARCHAR(255) NOT NULL UNIQUE, phone VARCHAR(30) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL, status VARCHAR(20) NOT NULL, created_at DATETIME NOT NULL
);
CREATE TABLE user_role (user_id BIGINT NOT NULL, role_id BIGINT NOT NULL, PRIMARY KEY(user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES app_user(id), FOREIGN KEY (role_id) REFERENCES role(id));
CREATE TABLE branch (id BIGINT AUTO_INCREMENT PRIMARY KEY, code VARCHAR(50) NOT NULL UNIQUE, name VARCHAR(255) NOT NULL,
  address VARCHAR(500), status VARCHAR(30) NOT NULL);
CREATE TABLE area (id BIGINT AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT NOT NULL, name VARCHAR(255) NOT NULL,
  description VARCHAR(500), FOREIGN KEY (branch_id) REFERENCES branch(id));
CREATE TABLE cafe_table (id BIGINT AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT NOT NULL, area_id BIGINT NOT NULL,
  code VARCHAR(50) NOT NULL, capacity INT NOT NULL, status VARCHAR(30) NOT NULL,
  UNIQUE(branch_id, code), FOREIGN KEY (branch_id) REFERENCES branch(id), FOREIGN KEY (area_id) REFERENCES area(id));
CREATE TABLE booking (id BIGINT AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT NOT NULL, table_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL, start_at DATETIME NOT NULL, end_at DATETIME NOT NULL, status VARCHAR(30) NOT NULL,
  confirmed_at DATETIME, cancelled_at DATETIME, expired_at DATETIME,
  FOREIGN KEY (branch_id) REFERENCES branch(id), FOREIGN KEY (table_id) REFERENCES cafe_table(id),
  FOREIGN KEY (customer_id) REFERENCES app_user(id), INDEX idx_booking_overlap(table_id,start_at,end_at,status));
CREATE TABLE visit (id BIGINT AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT NOT NULL, table_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL, booking_id BIGINT, checked_in_at DATETIME NOT NULL, checked_out_at DATETIME,
  seat_time_started_at DATETIME NOT NULL, seat_time_ended_at DATETIME, status VARCHAR(30) NOT NULL,
  FOREIGN KEY (branch_id) REFERENCES branch(id), FOREIGN KEY (table_id) REFERENCES cafe_table(id),
  FOREIGN KEY (customer_id) REFERENCES app_user(id), FOREIGN KEY (booking_id) REFERENCES booking(id),
  INDEX idx_visit_active(table_id,status));
CREATE TABLE seat_time_package (id BIGINT AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT NOT NULL, name VARCHAR(255) NOT NULL,
  duration_minutes INT NOT NULL, price DECIMAL(19,2) NOT NULL, active BOOLEAN NOT NULL, FOREIGN KEY(branch_id) REFERENCES branch(id));
CREATE TABLE menu_category (id BIGINT AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT NOT NULL, name VARCHAR(255) NOT NULL,
  sort_order INT NOT NULL, FOREIGN KEY(branch_id) REFERENCES branch(id));
CREATE TABLE menu_item (id BIGINT AUTO_INCREMENT PRIMARY KEY, category_id BIGINT NOT NULL, branch_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL, price DECIMAL(19,2) NOT NULL, sold_out BOOLEAN NOT NULL, active BOOLEAN NOT NULL,
  FOREIGN KEY(category_id) REFERENCES menu_category(id), FOREIGN KEY(branch_id) REFERENCES branch(id));
CREATE TABLE ingredient (id BIGINT AUTO_INCREMENT PRIMARY KEY, branch_id BIGINT NOT NULL, name VARCHAR(255) NOT NULL,
  unit VARCHAR(30) NOT NULL, stock_qty DECIMAL(19,3) NOT NULL, reorder_level DECIMAL(19,3) NOT NULL,
  FOREIGN KEY(branch_id) REFERENCES branch(id));
CREATE TABLE recipe_line (id BIGINT AUTO_INCREMENT PRIMARY KEY, menu_item_id BIGINT NOT NULL, ingredient_id BIGINT NOT NULL,
  qty DECIMAL(19,3) NOT NULL, FOREIGN KEY(menu_item_id) REFERENCES menu_item(id), FOREIGN KEY(ingredient_id) REFERENCES ingredient(id));
CREATE TABLE order_ticket (id BIGINT AUTO_INCREMENT PRIMARY KEY, visit_id BIGINT NOT NULL, branch_id BIGINT NOT NULL,
  created_by_staff_id BIGINT, status VARCHAR(30) NOT NULL, created_at DATETIME NOT NULL,
  FOREIGN KEY(visit_id) REFERENCES visit(id), FOREIGN KEY(branch_id) REFERENCES branch(id), FOREIGN KEY(created_by_staff_id) REFERENCES app_user(id));
CREATE TABLE order_item (id BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT NOT NULL, menu_item_id BIGINT NOT NULL,
  quantity INT NOT NULL, unit_price DECIMAL(19,2) NOT NULL, FOREIGN KEY(order_id) REFERENCES order_ticket(id), FOREIGN KEY(menu_item_id) REFERENCES menu_item(id));
CREATE TABLE payment (id BIGINT AUTO_INCREMENT PRIMARY KEY, visit_id BIGINT NOT NULL, amount DECIMAL(19,2) NOT NULL,
  method VARCHAR(30) NOT NULL, status VARCHAR(30) NOT NULL, paid_at DATETIME,
  FOREIGN KEY(visit_id) REFERENCES visit(id));
CREATE TABLE invoice (id BIGINT AUTO_INCREMENT PRIMARY KEY, payment_id BIGINT NOT NULL UNIQUE, code VARCHAR(50) NOT NULL UNIQUE,
  issued_at DATETIME NOT NULL, total DECIMAL(19,2) NOT NULL, FOREIGN KEY(payment_id) REFERENCES payment(id));
CREATE TABLE inventory_tx (id BIGINT AUTO_INCREMENT PRIMARY KEY, ingredient_id BIGINT NOT NULL, type VARCHAR(20) NOT NULL,
  qty DECIMAL(19,3) NOT NULL, ref_type VARCHAR(50), ref_id BIGINT, created_at DATETIME NOT NULL, FOREIGN KEY(ingredient_id) REFERENCES ingredient(id));
CREATE TABLE member (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL UNIQUE, tier VARCHAR(30) NOT NULL,
  points INT NOT NULL, FOREIGN KEY(user_id) REFERENCES app_user(id));
CREATE TABLE notification (id BIGINT AUTO_INCREMENT PRIMARY KEY, recipient_id BIGINT NOT NULL, type VARCHAR(50) NOT NULL,
  payload TEXT, sent_at DATETIME, FOREIGN KEY(recipient_id) REFERENCES app_user(id));
CREATE TABLE audit_log (id BIGINT AUTO_INCREMENT PRIMARY KEY, actor_id BIGINT, action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(100) NOT NULL, entity_id BIGINT, detail VARCHAR(1000), at DATETIME NOT NULL,
  FOREIGN KEY(actor_id) REFERENCES app_user(id));
