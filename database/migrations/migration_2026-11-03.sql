-- migration_2026-11-03.sql  (rebuilt)
-- Run once, in phpMyAdmin (SQL tab) or the mysql client, with database `carrental_user` selected.
-- Safe for MariaDB 10.4 (XAMPP) and MySQL 8.0.16+.
--
-- Already in your current carrental_user.sql dump, so NOT repeated here:
--   uq_bookings_ref                  (unique booking reference)
--   idx_bookings_car_status_dates    (fast overlap checks)

USE carrental_user;

-- 1. A return date can never be before the pickup date (tracker row 9).
--    The current data has no row that breaks this rule, so the ALTER will succeed.
--    If you see "Duplicate constraint name 'chk_dates'", it was already applied: skip it.
ALTER TABLE bookings
  ADD CONSTRAINT chk_dates CHECK (return_date >= pickup_date);

-- 2. OPTIONAL (tracker row 11): a dedicated MySQL user instead of root.
--    If you use it, put the same name/password in BOTH apps' src/main/resources/db.properties
--    (or set the DB_PASSWORD environment variable). Remove the leading "-- " to run.
-- CREATE USER IF NOT EXISTS 'carrental_app'@'localhost' IDENTIFIED BY 'change_me_please';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON carrental_user.* TO 'carrental_app'@'localhost';
-- FLUSH PRIVILEGES;

-- 3. VERIFY. Both of these should be true:
SHOW CREATE TABLE bookings;   -- must contain: CONSTRAINT `chk_dates` CHECK (...)
-- This must FAIL with a "CONSTRAINT chk_dates failed" error (then nothing is saved):
-- INSERT INTO bookings (customer_id, car_id, pickup_date, return_date, status)
--   VALUES (1, 1, '2026-12-10 00:00:00', '2026-12-05 00:00:00', 'Pending');
