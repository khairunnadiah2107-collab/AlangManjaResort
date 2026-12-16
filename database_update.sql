-- ============================================================
-- Alang Manja Resort - UPDATE script for an EXISTING database
-- that has NO staff table yet (it came from the very first database.sql).
-- Keeps all your current data (customers, bookings, ...).
-- Run it ONCE: Services > Databases > alangmanja > Execute Command.
--
-- If you already ran the previous version of this script (it created a
-- table called "admins"), run database_rename_admins_to_staff.sql instead.
-- ============================================================

-- Staff accounts have their own table.
CREATE TABLE staff (
    id        INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    username  VARCHAR(30)  NOT NULL UNIQUE,
    email     VARCHAR(100) NOT NULL UNIQUE,
    password  VARCHAR(64)  NOT NULL           -- SHA-256 hash
);

-- ------------------------------------------------------------
-- OPTIONAL: remove the old demo row (username admin / password admin123)
-- that the first database.sql put in the "users" table. The new login
-- ignores it, but you may delete it.
-- Remove the two dashes at the start of the next line to run it.
-- ------------------------------------------------------------
-- DELETE FROM users WHERE role='admin' AND email='admin@alangmanja.com';
