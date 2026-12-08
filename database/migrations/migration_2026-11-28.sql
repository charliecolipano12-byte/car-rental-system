-- migration_2026-11-28.sql
-- Run once, in phpMyAdmin (SQL tab) or the mysql client, with database `carrental_user` selected.
-- Safe for MariaDB 10.4 (XAMPP) and MySQL 8.0.16+.
-- Run it AFTER migration_2026-11-03.sql. Both apps (customer and staff) use the same database,
-- so this runs once for the whole system.

USE carrental_user;

-- 1. ONE place for the rules both apps must agree on.
--    Both apps now read the VIP threshold from here (cached for 30 seconds).
--    To change it, edit the row; no code change and no rebuild of either app.
CREATE TABLE IF NOT EXISTS app_settings (
  setting_key   VARCHAR(50)  NOT NULL PRIMARY KEY,
  setting_value VARCHAR(100) NOT NULL
);
INSERT INTO app_settings (setting_key, setting_value) VALUES ('vip_threshold', '3')
  ON DUPLICATE KEY UPDATE setting_value = setting_value;   -- keeps your value if the row already exists

-- 2. The status words both apps write must be the same words. The database now refuses anything else,
--    so a typo in either app fails loudly instead of creating a booking that never shows up.
--    If you see "Duplicate constraint name", that line was already applied: skip it.
ALTER TABLE bookings
  ADD CONSTRAINT chk_booking_status
  CHECK (status IN ('Pending','Confirmed','Rejected','On Rent','Completed','Cancelled'));
ALTER TABLE cars
  ADD CONSTRAINT chk_car_status
  CHECK (status IN ('Available','Reserved','Rented','Maintenance'));

-- 3. Staff passwords are now hashed with PBKDF2, same as the customer app.
--    Nothing to convert by hand: a staff row that still has a plain password in staff.password
--    is hashed automatically the first time that person logs in.
--    The old SHA-256 columns are no longer used; clear them (the seed row kept a copy of the plain password there).
UPDATE staff SET salt = '', password_hash = '';

-- 4. VERIFY.
SELECT * FROM app_settings;                       -- must show vip_threshold = 3
SHOW CREATE TABLE bookings;                       -- must contain chk_booking_status
-- This must FAIL with "CONSTRAINT chk_booking_status failed" (then nothing is saved):
-- UPDATE bookings SET status = 'Pendng' WHERE id = 1;
