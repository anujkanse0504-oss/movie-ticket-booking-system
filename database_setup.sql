-- Run this before starting the application
CREATE DATABASE IF NOT EXISTS movie_booking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE movie_booking_db;

-- Optional: create dedicated app user
CREATE USER IF NOT EXISTS 'movieapp'@'localhost' IDENTIFIED BY 'movieapp_password';
GRANT ALL PRIVILEGES ON movie_booking_db.* TO 'movieapp'@'localhost';
FLUSH PRIVILEGES;

-- The tables are auto-created by Hibernate (ddl-auto=update)
-- These are sample inserts for testing after app starts:

-- INSERT INTO users (name, email, password, phone, role, created_at, updated_at)
-- VALUES ('Admin User', 'admin@moviebooking.com',
--   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',  -- password: password123
--   '9999999999', 'ADMIN', NOW(), NOW());
