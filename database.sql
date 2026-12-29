
-- ============================================================
-- ALANG MANJA RESORT
-- Database: alangmanja
-- User: app
-- Password: app
-- Database: Java DB / Apache Derby
--
-- IMPORTANT:
-- Run this script ONLY on a new, empty database.
-- For an existing database, use database_update.sql.
-- ============================================================


-- ============================================================
-- CUSTOMER TABLE
-- ============================================================

CREATE TABLE users (
    id        INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    ic        VARCHAR(20),
    phone     VARCHAR(20),
    email     VARCHAR(100) NOT NULL UNIQUE,
    password  VARCHAR(64) NOT NULL,
    role      VARCHAR(10) NOT NULL DEFAULT 'customer'
);


-- ============================================================
-- STAFF TABLE
-- ============================================================

CREATE TABLE staff (
    id        INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    username  VARCHAR(30) NOT NULL UNIQUE,
    email     VARCHAR(100) NOT NULL UNIQUE,
    password  VARCHAR(64) NOT NULL
);


-- ============================================================
-- ACCOMMODATION TABLE
-- ============================================================

CREATE TABLE accommodations (
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type        VARCHAR(50) NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    price       DOUBLE NOT NULL,
    capacity     INT NOT NULL,                              -- maximum guests
    available    BOOLEAN NOT NULL DEFAULT TRUE,
    min_capacity INT NOT NULL DEFAULT 1,                    -- shown as "2-4 persons"
    facilities   VARCHAR(255),                              -- comma separated
    pricing_type VARCHAR(10) NOT NULL DEFAULT 'NIGHTLY',    -- NIGHTLY or DAILY
    image        VARCHAR(255),                              -- file name in web/images
    CONSTRAINT acc_pricing_type_ck CHECK (pricing_type IN ('NIGHTLY','DAILY'))
);


-- ============================================================
-- BOOKINGS TABLE
-- ============================================================

CREATE TABLE bookings (
    id             INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code           VARCHAR(20) NOT NULL,
    user_id        INT NOT NULL REFERENCES users(id),
    acc_id         INT NOT NULL REFERENCES accommodations(id),
    check_in       DATE NOT NULL,
    check_out      DATE NOT NULL,
    guests         INT NOT NULL,
    total          DOUBLE NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'pending',
    payment_status VARCHAR(25) NOT NULL DEFAULT 'unpaid',
    receipt        VARCHAR(255)
);


-- ============================================================
-- BBQ BOOKINGS TABLE
-- ============================================================

CREATE TABLE bbq_bookings (
    id           INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    booking_id   INT NOT NULL REFERENCES bookings(id),
    package_type VARCHAR(20) NOT NULL,
    bbq_date     DATE NOT NULL,
    bbq_time     TIME NOT NULL,
    pax          INT NOT NULL,
    price        DOUBLE NOT NULL
);


-- ============================================================
-- LOST AND FOUND TABLE
-- ============================================================

CREATE TABLE lost_found (
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     INT NOT NULL REFERENCES users(id),
    item_name   VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    date_lost   DATE NOT NULL,
    location    VARCHAR(100),
    status      VARCHAR(20) NOT NULL DEFAULT 'pending'
);


-- ============================================================
-- REVIEWS TABLE
-- ============================================================

CREATE TABLE reviews (
    id         INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    INT NOT NULL REFERENCES users(id),
    booking_id INT NOT NULL REFERENCES bookings(id),
    rating     INT NOT NULL,
    comment    VARCHAR(500)
);


-- ============================================================
-- PROMOTIONS TABLE
-- ============================================================

CREATE TABLE promotions (
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title       VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    discount    INT NOT NULL,
    valid_until DATE,
    active      BOOLEAN NOT NULL DEFAULT TRUE
);


-- ============================================================
-- INITIAL ACCOMMODATION DATA
-- No sample customer or staff accounts are created.
-- Register accounts through the website.
-- ============================================================

INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Chalet', 'Master Bedroom (Room 1-4)',
 'Master bedroom chalet for overnight stays.',
 200.00, 2, 4, NULL, 'NIGHTLY');


INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Chalet', 'Room 7',
 'Chalet room for medium-sized families and groups.',
 350.00, 6, 8, NULL, 'NIGHTLY');


INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Chalet', 'Room 8',
 'Large chalet room for groups.',
 400.00, 8, 10, NULL, 'NIGHTLY');


INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Chalet', 'Room 9',
 'Large chalet room for groups.',
 400.00, 8, 10, NULL, 'NIGHTLY');


INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Chalet', 'VIP Room',
 'Our VIP chalet room for groups.',
 550.00, 8, 10, NULL, 'NIGHTLY');


INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Campsite', 'Nature Campsite',
 'Overnight camping close to nature.',
 50.00, 1, 4, 'Swimming pool, River access, Toilets, Bathroom, Surau', 'NIGHTLY');


INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Gazebo', 'Regular Gazebo',
 'Day-use gazebo. Not allowed: rice cooker, electric kettle, air fryer and pressure cooker.',
 120.00, 1, 10, 'Fan, Lamp, Plug point', 'DAILY');


INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Gazebo', 'VIP Gazebo',
 'Day-use gazebo. Not allowed: rice cooker, electric kettle, air fryer and pressure cooker.',
 240.00, 1, 20, 'Fan, Lamp, Plug point', 'DAILY');


INSERT INTO accommodations
(type, name, description, price, min_capacity, capacity, facilities, pricing_type)
VALUES
('Picnic Area', 'Umbrella Table',
 'Suitable for picnic and day-use activities.',
 40.00, 1, 5, NULL, 'DAILY');


-- ============================================================
-- INITIAL PROMOTION DATA
-- ============================================================

INSERT INTO promotions
(title, description, discount, valid_until, active)
VALUES
('Year-End Special', '10% off all stays.',
 10, '2027-12-31', TRUE);

-- ============================================================
-- END OF DATABASE SCRIPT
-- ============================================================
