-- Run this once to seed an admin user (password: admin123)
INSERT INTO users (username, password, full_name, email, phone, role, enabled, locked, failed_attempts)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrator', 'admin@pos.com', '9999999999', 'ADMIN', true, false, 0)
ON DUPLICATE KEY UPDATE username = username;
