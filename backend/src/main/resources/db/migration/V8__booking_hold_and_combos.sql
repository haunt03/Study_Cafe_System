ALTER TABLE booking ADD COLUMN placed_at DATETIME NULL;
ALTER TABLE booking ADD COLUMN prepaid BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE booking ADD COLUMN combo_id BIGINT NULL;
UPDATE booking SET placed_at = start_at WHERE placed_at IS NULL;
ALTER TABLE booking MODIFY placed_at DATETIME NOT NULL;

CREATE TABLE study_combo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  branch_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  price DECIMAL(19,2) NOT NULL,
  duration_minutes INT NOT NULL,
  active BOOLEAN NOT NULL,
  FOREIGN KEY (branch_id) REFERENCES branch(id)
);

CREATE TABLE study_combo_option (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  combo_id BIGINT NOT NULL,
  menu_item_id BIGINT NOT NULL,
  FOREIGN KEY (combo_id) REFERENCES study_combo(id),
  FOREIGN KEY (menu_item_id) REFERENCES menu_item(id)
);

CREATE TABLE booking_menu (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  booking_id BIGINT NOT NULL,
  menu_item_id BIGINT NOT NULL,
  unit_price DECIMAL(19,2) NOT NULL,
  included BOOLEAN NOT NULL,
  FOREIGN KEY (booking_id) REFERENCES booking(id),
  FOREIGN KEY (menu_item_id) REFERENCES menu_item(id)
);

INSERT INTO study_combo (branch_id, name, price, duration_minutes, active) VALUES
  (1, '5 giờ học + 1 món', 50000.00, 300, TRUE),
  (2, '5 giờ học + 1 món', 50000.00, 300, TRUE),
  (3, '5 giờ học + 1 món', 50000.00, 300, TRUE);

INSERT INTO study_combo_option (combo_id, menu_item_id)
SELECT c.id, m.id
FROM study_combo c
JOIN menu_item m ON m.branch_id = c.branch_id
WHERE c.name = '5 giờ học + 1 món'
  AND (
    (c.branch_id = 1 AND m.name IN ('Cà phê đen', 'Bánh mì que'))
    OR (c.branch_id = 2 AND m.name IN ('Cà phê đen', 'Trà sữa trân châu'))
    OR (c.branch_id = 3 AND m.name IN ('Cà phê đen', 'Trà sữa trân châu'))
  );
