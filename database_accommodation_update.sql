-- ============================================================
-- ALANG MANJA RESORT - accommodation update for an EXISTING database
--
-- Run ONCE, after backing up: NetBeans > Services > Databases >
-- alangmanja > Execute Command (with the whole file open, Run SQL).
--
-- New database? Run database.sql instead and skip this file.
-- Customers, staff, bookings and payments are not changed.
-- ============================================================

-- Only if your accommodations table has NO "available" column yet
-- (the old app adds it itself the first time it runs), remove the dashes:
-- ALTER TABLE accommodations ADD COLUMN available BOOLEAN NOT NULL DEFAULT TRUE;


-- 1. New columns. Existing rows get min_capacity 1 and pricing NIGHTLY.
ALTER TABLE accommodations ADD COLUMN min_capacity INT NOT NULL DEFAULT 1;
ALTER TABLE accommodations ADD COLUMN facilities VARCHAR(255);
ALTER TABLE accommodations ADD COLUMN pricing_type VARCHAR(10) NOT NULL DEFAULT 'NIGHTLY';
ALTER TABLE accommodations ADD COLUMN image VARCHAR(255);
ALTER TABLE accommodations ADD CONSTRAINT acc_pricing_type_ck CHECK (pricing_type IN ('NIGHTLY','DAILY'));


-- 2. The nine real accommodations (each is skipped if the name already exists).
INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Chalet', 'Master Bedroom (Room 1-4)',
 'Master bedroom chalet for overnight stays.',
 200.00, 2, 4, CAST(NULL AS VARCHAR(255)), 'NIGHTLY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'Master Bedroom (Room 1-4)');

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Chalet', 'Room 7',
 'Chalet room for medium-sized families and groups.',
 350.00, 6, 8, CAST(NULL AS VARCHAR(255)), 'NIGHTLY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'Room 7');

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Chalet', 'Room 8',
 'Large chalet room for groups.',
 400.00, 8, 10, CAST(NULL AS VARCHAR(255)), 'NIGHTLY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'Room 8');

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Chalet', 'Room 9',
 'Large chalet room for groups.',
 400.00, 8, 10, CAST(NULL AS VARCHAR(255)), 'NIGHTLY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'Room 9');

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Chalet', 'VIP Room',
 'Our VIP chalet room for groups.',
 550.00, 8, 10, CAST(NULL AS VARCHAR(255)), 'NIGHTLY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'VIP Room');

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Campsite', 'Nature Campsite',
 'Overnight camping close to nature.',
 50.00, 1, 4, 'Swimming pool, River access, Toilets, Bathroom, Surau', 'NIGHTLY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'Nature Campsite');

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Gazebo', 'Regular Gazebo',
 'Day-use gazebo. Not allowed: rice cooker, electric kettle, air fryer and pressure cooker.',
 120.00, 1, 10, 'Fan, Lamp, Plug point', 'DAILY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'Regular Gazebo');

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Gazebo', 'VIP Gazebo',
 'Day-use gazebo. Not allowed: rice cooker, electric kettle, air fryer and pressure cooker.',
 240.00, 1, 20, 'Fan, Lamp, Plug point', 'DAILY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'VIP Gazebo');

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
SELECT 'Picnic Area', 'Umbrella Table',
 'Suitable for picnic and day-use activities.',
 40.00, 1, 5, CAST(NULL AS VARCHAR(255)), 'DAILY'
FROM SYSIBM.SYSDUMMY1
WHERE NOT EXISTS (SELECT 1 FROM accommodations WHERE name = 'Umbrella Table');


-- 3. The three old sample listings from the first database.sql.
--    3a. Remove them only if NO booking uses them (they are wrong sample data).
DELETE FROM accommodations
WHERE name IN ('Riverside Chalet', 'Family Villa', 'Camping Site')
  AND id NOT IN (SELECT acc_id FROM bookings);

--    3b. Any that remain have bookings, so keep the row (history needs it)
--        and switch it off. Customers can no longer see or book it.
UPDATE accommodations SET available = FALSE
WHERE name IN ('Riverside Chalet', 'Family Villa', 'Camping Site');


-- 4. Check: the rows with AVAILABLE = true should be exactly the nine above.
--    Switch off any other listing on the staff Accommodations page.
SELECT id, type, name, price, pricing_type, min_capacity, capacity, available
FROM accommodations ORDER BY id;
