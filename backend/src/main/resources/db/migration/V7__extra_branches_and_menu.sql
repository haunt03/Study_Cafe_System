-- Dữ liệu chi nhánh 2–3, menu và kho. Chạy sau schema tầng/giá (V3–V6)
-- để không trùng version Flyway với V3__floor_accessories_inspection.

-- =====================================================
-- TÀI KHOẢN TEST
-- Password cho tất cả: "password123" (BCrypt hash)
-- =====================================================

-- Admin user
INSERT INTO app_user (email, phone, password_hash, status, created_at)
VALUES ('admin@studycafe.com', '0900000001', '$2a$10$z9Ia42USHGr7rszPhb8vjOULOw5ZfjoD62T8KYozfxkGQfrkwpr8a', 'ACTIVE', NOW());

-- Manager user
INSERT INTO app_user (email, phone, password_hash, status, created_at)
VALUES ('manager@studycafe.com', '0900000002', '$2a$10$z9Ia42USHGr7rszPhb8vjOULOw5ZfjoD62T8KYozfxkGQfrkwpr8a', 'ACTIVE', NOW());

-- Staff user
INSERT INTO app_user (email, phone, password_hash, status, created_at)
VALUES ('staff@studycafe.com', '0900000003', '$2a$10$z9Ia42USHGr7rszPhb8vjOULOw5ZfjoD62T8KYozfxkGQfrkwpr8a', 'ACTIVE', NOW());

-- Customer user
INSERT INTO app_user (email, phone, password_hash, status, created_at)
VALUES ('customer@studycafe.com', '0900000004', '$2a$10$z9Ia42USHGr7rszPhb8vjOULOw5ZfjoD62T8KYozfxkGQfrkwpr8a', 'ACTIVE', NOW());

-- Gán roles theo email, không phụ thuộc id tăng tự động
INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id FROM app_user u JOIN role r ON r.code = 'ADMIN' WHERE u.email = 'admin@studycafe.com';
INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id FROM app_user u JOIN role r ON r.code = 'MANAGER' WHERE u.email = 'manager@studycafe.com';
INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id FROM app_user u JOIN role r ON r.code = 'STAFF' WHERE u.email = 'staff@studycafe.com';
INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id FROM app_user u JOIN role r ON r.code = 'CUSTOMER' WHERE u.email = 'customer@studycafe.com';

-- =====================================================
-- CHI NHÁNH TEST
-- =====================================================

-- Chi nhánh 2
INSERT INTO branch (code, name, address, status)
VALUES ('HCM02', 'Study Cafe HCM - Quận 1', '123 Nguyễn Huệ, Quận 1, TP.HCM', 'ACTIVE');

-- Chi nhánh 3
INSERT INTO branch (code, name, address, status)
VALUES ('HCM03', 'Study Cafe HCM - Quận 3', '456 Điện Biên Phủ, Quận 3, TP.HCM', 'ACTIVE');

-- =====================================================
-- KHU VỰC TEST (chi nhánh 2 và 3)
-- =====================================================

-- Chi nhánh 2: tầng riêng, không gắn vào floor id của chi nhánh demo
INSERT INTO cafe_floor (branch_id, name, sort_order) VALUES (2, 'Tầng 1', 1);
SET @floor_b2 = LAST_INSERT_ID();
INSERT INTO area (branch_id, floor_id, name, description) VALUES (2, @floor_b2, 'Tầng 1 - Yên tĩnh', 'Khu vực yên tĩnh tầng 1');
SET @area_b2_quiet = LAST_INSERT_ID();
INSERT INTO area (branch_id, floor_id, name, description) VALUES (2, @floor_b2, 'Tầng 1 - Cộng tác', 'Khu vực cộng tác tầng 2');
SET @area_b2_collab = LAST_INSERT_ID();

INSERT INTO cafe_floor (branch_id, name, sort_order) VALUES (3, 'Tầng 1', 1);
SET @floor_b3 = LAST_INSERT_ID();
INSERT INTO area (branch_id, floor_id, name, description) VALUES (3, @floor_b3, 'Tầng 1 - Yên tĩnh', 'Khu vực yên tĩnh');
SET @area_b3_quiet = LAST_INSERT_ID();
INSERT INTO area (branch_id, floor_id, name, description) VALUES (3, @floor_b3, 'Tầng 1 - Cộng tác', 'Khu vực cộng tác');
SET @area_b3_collab = LAST_INSERT_ID();

INSERT INTO cafe_table (branch_id, area_id, code, capacity, status) VALUES
  (2, @area_b2_quiet, 'Q11', 1, 'EMPTY'),
  (2, @area_b2_quiet, 'Q12', 1, 'EMPTY'),
  (2, @area_b2_quiet, 'Q13', 2, 'EMPTY'),
  (2, @area_b2_collab, 'C11', 4, 'EMPTY'),
  (2, @area_b2_collab, 'C12', 6, 'EMPTY'),
  (3, @area_b3_quiet, 'Q21', 1, 'EMPTY'),
  (3, @area_b3_quiet, 'Q22', 2, 'EMPTY'),
  (3, @area_b3_collab, 'C21', 4, 'EMPTY'),
  (3, @area_b3_collab, 'C22', 6, 'EMPTY'),
  (3, @area_b3_collab, 'C23', 8, 'EMPTY');

-- =====================================================
-- DANH MỤC MENU TEST (chi nhánh 1)
-- =====================================================

INSERT INTO menu_category (branch_id, name, sort_order) VALUES (1, 'Cà phê', 1);
INSERT INTO menu_category (branch_id, name, sort_order) VALUES (1, 'Trà & Trà sữa', 2);
INSERT INTO menu_category (branch_id, name, sort_order) VALUES (1, 'Nước ép & Sinh tố', 3);
INSERT INTO menu_category (branch_id, name, sort_order) VALUES (1, 'Bánh & Snack', 4);

-- Chi nhánh 2
INSERT INTO menu_category (branch_id, name, sort_order) VALUES (2, 'Cà phê', 1);
INSERT INTO menu_category (branch_id, name, sort_order) VALUES (2, 'Trà & Trà sữa', 2);

-- Chi nhánh 3
INSERT INTO menu_category (branch_id, name, sort_order) VALUES (3, 'Cà phê', 1);
INSERT INTO menu_category (branch_id, name, sort_order) VALUES (3, 'Trà & Trà sữa', 2);

-- =====================================================
-- MÓN ĂN TEST (chi nhánh 1)
-- =====================================================

-- Cà phê
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (1, 1, 'Cà phê đen', 25000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (1, 1, 'Cà phê sữa', 30000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (1, 1, 'Bạc xỉu', 35000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (1, 1, 'Cappuccino', 45000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (1, 1, 'Latte', 45000.00, FALSE, TRUE);

-- Trà & Trà sữa
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (2, 1, 'Trà đá', 15000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (2, 1, 'Trà sữa trân châu', 35000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (2, 1, 'Trà sữa matcha', 40000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (2, 1, 'Trà vải', 35000.00, FALSE, TRUE);

-- Nước ép & Sinh tố
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (3, 1, 'Nước cam', 30000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (3, 1, 'Sinh tố bơ', 40000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (3, 1, 'Nước ép dưa hấu', 25000.00, FALSE, TRUE);

-- Bánh & Snack
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (4, 1, 'Bánh mì que', 15000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (4, 1, 'Khoai tây chiên', 25000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (4, 1, 'Bánh croissant', 30000.00, FALSE, TRUE);

-- Chi nhánh 2 (cà phê và trà sữa)
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (5, 2, 'Cà phê đen', 28000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (5, 2, 'Cà phê sữa', 32000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (6, 2, 'Trà sữa trân châu', 38000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (6, 2, 'Trà sữa matcha', 42000.00, FALSE, TRUE);

-- Chi nhánh 3
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (7, 3, 'Cà phê đen', 26000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (7, 3, 'Cà phê sữa', 31000.00, FALSE, TRUE);
INSERT INTO menu_item (category_id, branch_id, name, price, sold_out, active) VALUES (8, 3, 'Trà sữa trân châu', 36000.00, FALSE, TRUE);

-- =====================================================
-- NGUYÊN LIỆU TEST (chi nhánh 1)
-- =====================================================

INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Cà phê hạt', 'kg', 10.000, 5.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Sữa đặc', 'hộp', 50.000, 20.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Sữa tươi', 'lít', 20.000, 10.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Trà sữa', 'gói', 30.000, 15.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Trân châu', 'kg', 5.000, 2.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Đường', 'kg', 15.000, 5.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Cam', 'kg', 8.000, 3.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Bơ', 'kg', 3.000, 1.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Bánh mì', 'cái', 20.000, 10.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (1, 'Khoai tây', 'kg', 10.000, 5.000);

-- Chi nhánh 2
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (2, 'Cà phê hạt', 'kg', 8.000, 4.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (2, 'Sữa đặc', 'hộp', 40.000, 15.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (2, 'Trà sữa', 'gói', 25.000, 10.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (2, 'Trân châu', 'kg', 4.000, 2.000);

-- Chi nhánh 3
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (3, 'Cà phê hạt', 'kg', 6.000, 3.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (3, 'Sữa đặc', 'hộp', 35.000, 15.000);
INSERT INTO ingredient (branch_id, name, unit, stock_qty, reorder_level) VALUES (3, 'Trà sữa', 'gói', 20.000, 10.000);

-- =====================================================
-- CÔNG THỨC (BOM) - Recipe Lines
-- =====================================================

-- Cà phê đen (menu_item id = 1): cà phê 20g + đường 10g
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (1, 1, 0.020); -- cà phê
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (1, 6, 0.010); -- đường

-- Cà phê sữa (menu_item id = 2): cà phê 20g + sữa đặc 30g + đường 10g
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (2, 1, 0.020);
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (2, 2, 0.030);
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (2, 6, 0.010);

-- Bạc xỉu (menu_item id = 3): cà phê 15g + sữa đặc 40g + sữa tươi 50ml
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (3, 1, 0.015);
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (3, 2, 0.040);
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (3, 3, 0.050);

-- Trà sữa trân châu (menu_item id = 7): trà sữa 30g + trân châu 50g + đường 15g
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (7, 4, 0.030);
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (7, 5, 0.050);
INSERT INTO recipe_line (menu_item_id, ingredient_id, qty) VALUES (7, 6, 0.015);

-- =====================================================
-- GÓI THỜI GIAN (SEAT TIME PACKAGES)
-- =====================================================

-- Chi nhánh 2
INSERT INTO seat_time_package (branch_id, name, duration_minutes, price, active) VALUES (2, '2 giờ', 120, 40000.00, TRUE);
INSERT INTO seat_time_package (branch_id, name, duration_minutes, price, active) VALUES (2, '4 giờ', 240, 70000.00, TRUE);
INSERT INTO seat_time_package (branch_id, name, duration_minutes, price, active) VALUES (2, 'Nguyên ngày', 480, 120000.00, TRUE);

-- Chi nhánh 3
INSERT INTO seat_time_package (branch_id, name, duration_minutes, price, active) VALUES (3, '2 giờ', 120, 45000.00, TRUE);
INSERT INTO seat_time_package (branch_id, name, duration_minutes, price, active) VALUES (3, '4 giờ', 240, 80000.00, TRUE);
