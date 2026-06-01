-- Run this once to seed an admin user (password: admin123)
INSERT INTO users (username, password, full_name, email, phone, role, enabled, locked, failed_attempts)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrator', 'admin@pos.com', '9999999999', 'ADMIN', true, false, 0)
ON DUPLICATE KEY UPDATE username = username;

-- Sample products
INSERT INTO products (item_no, name, batch_no, rate, active) VALUES
('ITM001', 'Product A', 'B001', 50.00, true),
('ITM002', 'Product B', 'B002', 120.00, true),
('ITM003', 'Product C', 'B003', 75.50, true)
ON DUPLICATE KEY UPDATE item_no = item_no;
