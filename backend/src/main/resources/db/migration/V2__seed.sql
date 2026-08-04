INSERT INTO role(code) VALUES ('ADMIN'), ('MANAGER'), ('STAFF'), ('CUSTOMER');
INSERT INTO branch(code, name, address, status) VALUES ('DEMO', 'Demo Study Cafe', 'Demo address', 'ACTIVE');
INSERT INTO area(branch_id, name, description) VALUES (1, 'Quiet Zone', 'Silent study area'), (1, 'Collaboration Zone', 'Group study area');
INSERT INTO cafe_table(branch_id, area_id, code, capacity, status) VALUES
  (1, 1, 'Q01', 1, 'EMPTY'), (1, 1, 'Q02', 1, 'EMPTY'), (1, 2, 'C01', 4, 'EMPTY');
INSERT INTO seat_time_package(branch_id, name, duration_minutes, price, active) VALUES
  (1, 'Two hours', 120, 30000.00, TRUE), (1, 'Four hours', 240, 50000.00, TRUE);
