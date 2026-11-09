-- Tầng → khu → bàn; giá theo khu; phụ kiện bàn; kiểm tra trước checkout
CREATE TABLE cafe_floor (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  branch_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  sort_order INT NOT NULL,
  FOREIGN KEY (branch_id) REFERENCES branch(id)
);

INSERT INTO cafe_floor(branch_id, name, sort_order) VALUES (1, 'Tầng 1', 1);

ALTER TABLE area ADD COLUMN floor_id BIGINT NOT NULL DEFAULT 1;
ALTER TABLE area ADD CONSTRAINT fk_area_floor FOREIGN KEY (floor_id) REFERENCES cafe_floor(id);
ALTER TABLE area ADD COLUMN pricing_mode VARCHAR(20) NOT NULL DEFAULT 'HOURLY';
ALTER TABLE area ADD COLUMN hourly_rate DECIMAL(19,2) NOT NULL DEFAULT 25000.00;
ALTER TABLE area ADD COLUMN combo_price DECIMAL(19,2);
ALTER TABLE area ADD COLUMN combo_duration_minutes INT;
ALTER TABLE area ADD COLUMN combo_includes_drink BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE area ADD COLUMN combo_drink_note VARCHAR(255);

UPDATE area SET pricing_mode = 'HOURLY', hourly_rate = 25000.00 WHERE id = 1;
UPDATE area SET pricing_mode = 'COMBO', hourly_rate = 30000.00, combo_price = 89000.00,
  combo_duration_minutes = 180, combo_includes_drink = TRUE, combo_drink_note = '1 nước bất kỳ' WHERE id = 2;

CREATE TABLE table_accessory (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  table_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  kind VARCHAR(50) NOT NULL,
  FOREIGN KEY (table_id) REFERENCES cafe_table(id)
);

INSERT INTO table_accessory(table_id, name, kind) VALUES
  (1, 'Đèn học', 'LAMP'), (1, 'Ổ điện', 'OUTLET'),
  (2, 'Đèn học', 'LAMP'), (2, 'Ổ điện', 'OUTLET'),
  (3, 'Đèn học', 'LAMP'), (3, 'Ổ điện', 'OUTLET'), (3, 'Ổ sạc USB', 'CHARGER');

CREATE TABLE visit_inspection (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  visit_id BIGINT NOT NULL UNIQUE,
  inspected_at DATETIME NOT NULL,
  inspector_id BIGINT,
  all_ok BOOLEAN NOT NULL,
  FOREIGN KEY (visit_id) REFERENCES visit(id),
  FOREIGN KEY (inspector_id) REFERENCES app_user(id)
);

CREATE TABLE visit_inspection_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  inspection_id BIGINT NOT NULL,
  accessory_id BIGINT NOT NULL,
  result VARCHAR(20) NOT NULL,
  note VARCHAR(500),
  FOREIGN KEY (inspection_id) REFERENCES visit_inspection(id),
  FOREIGN KEY (accessory_id) REFERENCES table_accessory(id)
);
