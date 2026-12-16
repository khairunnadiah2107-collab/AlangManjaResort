-- ============================================================
-- Alang Manja Resort - RENAME script
-- Use this if your database already has the table "admins"
-- (created by the previous database_update.sql).
-- It renames the table to "staff" and keeps every registered account.
-- Run it ONCE: Services > Databases > alangmanja > Execute Command.
-- ============================================================

RENAME TABLE admins TO staff;
