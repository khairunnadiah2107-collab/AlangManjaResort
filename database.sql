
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
    capacity    INT NOT NULL,
    available   BOOLEAN NOT NULL DEFAULT TRUE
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
    receipt        VARCHAR(255),
    discount       INT NOT NULL DEFAULT 0,
    paid_amount    DOUBLE NOT NULL DEFAULT 0     -- money staff have verified as paid (the BBQ price is added to total)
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
(type, name, description, price, capacity)
VALUES
('Chalet', 'Riverside Chalet',
 'Cosy chalet beside the river.', 250.00, 4);


INSERT INTO accommodations
(type, name, description, price, capacity)
VALUES
('Villa', 'Family Villa',
 'Spacious villa for big families.', 450.00, 8);


INSERT INTO accommodations
(type, name, description, price, capacity)
VALUES
('Camping', 'Camping Site',
 'Tent pitch with shared facilities.', 80.00, 4);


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
