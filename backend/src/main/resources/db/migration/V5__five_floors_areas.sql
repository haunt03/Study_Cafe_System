-- 5 tầng, mỗi tầng 2 khu (tầng 1–2 đã có từ V3/V4; thêm tầng 3–5)
INSERT INTO cafe_floor(branch_id, name, sort_order) VALUES
  (1, 'Tầng 3', 3),
  (1, 'Tầng 4', 4),
  (1, 'Tầng 5', 5);

INSERT INTO area(branch_id, floor_id, name, description, pricing_mode, hourly_rate, combo_price, combo_duration_minutes, combo_includes_drink, combo_drink_note)
VALUES
  (1, 3, 'Focus Lane', 'Hàng bàn đơn tập trung', 'HOURLY', 30000.00, NULL, NULL, FALSE, NULL),
  (1, 3, 'Mentor Corner', 'Khu kèm mentor / nhóm nhỏ', 'COMBO', 40000.00, 149000.00, 180, TRUE, '1 nước + bánh'),
  (1, 4, 'Window Desk', 'Bàn cạnh cửa sổ', 'HOURLY', 32000.00, NULL, NULL, FALSE, NULL),
  (1, 4, 'Night Owl', 'Khu học đêm combo', 'COMBO', 28000.00, 99000.00, 240, TRUE, '1 cà phê'),
  (1, 5, 'Thesis Hall', 'Khu luận văn yên tĩnh', 'HOURLY', 35000.00, NULL, NULL, FALSE, NULL),
  (1, 5, 'Team Lab', 'Bàn nhóm 4 người', 'COMBO', 45000.00, 199000.00, 240, TRUE, '4 nước');

-- area id tuần tự sau seed: 5–10
INSERT INTO cafe_table(branch_id, area_id, code, capacity, status) VALUES
  (1, 5, 'F3-01', 1, 'EMPTY'), (1, 5, 'F3-02', 1, 'EMPTY'), (1, 5, 'F3-03', 1, 'EMPTY'), (1, 5, 'F3-04', 1, 'EMPTY'),
  (1, 6, 'F3-11', 2, 'EMPTY'), (1, 6, 'F3-12', 2, 'EMPTY'), (1, 6, 'F3-13', 2, 'EMPTY'),
  (1, 7, 'F4-01', 1, 'EMPTY'), (1, 7, 'F4-02', 1, 'EMPTY'), (1, 7, 'F4-03', 1, 'EMPTY'), (1, 7, 'F4-04', 1, 'EMPTY'),
  (1, 8, 'F4-11', 2, 'EMPTY'), (1, 8, 'F4-12', 2, 'EMPTY'), (1, 8, 'F4-13', 2, 'EMPTY'),
  (1, 9, 'F5-01', 1, 'EMPTY'), (1, 9, 'F5-02', 1, 'EMPTY'), (1, 9, 'F5-03', 1, 'EMPTY'), (1, 9, 'F5-04', 1, 'EMPTY'),
  (1, 10, 'F5-11', 4, 'EMPTY'), (1, 10, 'F5-12', 4, 'EMPTY'), (1, 10, 'F5-13', 4, 'EMPTY');
