-- Tầng 2 demo để sơ đồ hiện danh sách nhiều tầng
INSERT INTO cafe_floor(branch_id, name, sort_order) VALUES (1, 'Tầng 2', 2);

INSERT INTO area(branch_id, floor_id, name, description, pricing_mode, hourly_rate, combo_price, combo_duration_minutes, combo_includes_drink, combo_drink_note)
VALUES
  (1, 2, 'Silent Desk', 'Bàn đơn yên tĩnh', 'HOURLY', 28000.00, NULL, NULL, FALSE, NULL),
  (1, 2, 'Duo Booth', 'Bàn đôi học nhóm nhỏ', 'COMBO', 35000.00, 129000.00, 240, TRUE, '2 nước bất kỳ');

INSERT INTO cafe_table(branch_id, area_id, code, capacity, status) VALUES
  (1, 3, 'S01', 1, 'EMPTY'),
  (1, 3, 'S02', 1, 'EMPTY'),
  (1, 3, 'S03', 1, 'EMPTY'),
  (1, 3, 'S04', 1, 'EMPTY'),
  (1, 4, 'D01', 2, 'EMPTY'),
  (1, 4, 'D02', 2, 'EMPTY');

INSERT INTO table_accessory(table_id, name, kind) VALUES
  (4, 'Đèn học', 'LAMP'), (4, 'Ổ điện', 'OUTLET'),
  (5, 'Đèn học', 'LAMP'), (5, 'Ổ điện', 'OUTLET'),
  (6, 'Đèn học', 'LAMP'), (6, 'Ổ điện', 'OUTLET'),
  (7, 'Đèn học', 'LAMP'), (7, 'Ổ điện', 'OUTLET'),
  (8, 'Đèn học', 'LAMP'), (8, 'Ổ điện', 'OUTLET'), (8, 'Ổ sạc USB', 'CHARGER'),
  (9, 'Đèn học', 'LAMP'), (9, 'Ổ điện', 'OUTLET'), (9, 'Ổ sạc USB', 'CHARGER');
