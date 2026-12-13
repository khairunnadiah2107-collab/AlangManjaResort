-- ============================================================
-- Alang Manja Resort - database script (Java DB / Apache Derby)
-- Database: alangmanja   User: app   Password: app
-- Run this once on an empty database to create the tables and
-- some sample data.
-- ============================================================

CREATE TABLE users (
    id        INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    ic        VARCHAR(20),
    phone     VARCHAR(20),
    email     VARCHAR(100) NOT NULL UNIQUE,
    password  VARCHAR(64)  NOT NULL,          -- SHA-256 hash
    role      VARCHAR(10)  NOT NULL DEFAULT 'customer'   -- customer / admin
);

CREATE TABLE accommodations (
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type        VARCHAR(50)  NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    price       DOUBLE       NOT NULL,        -- RM per night
    capacity    INT          NOT NULL,
    available   BOOLEAN      NOT NULL DEFAULT TRUE   -- staff can switch an accommodation off
);

CREATE TABLE bookings (
    id             INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code           VARCHAR(20)  NOT NULL,     -- e.g. BK-2026-007
    user_id        INT          NOT NULL REFERENCES users(id),
    acc_id         INT          NOT NULL REFERENCES accommodations(id),
    check_in       DATE         NOT NULL,
    check_out      DATE         NOT NULL,
    guests         INT          NOT NULL,
    total          DOUBLE       NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'pending',   -- pending / under_review / confirmed / rejected / cancelled
    payment_status VARCHAR(25)  NOT NULL DEFAULT 'unpaid',    -- unpaid / pending_verification / paid
    receipt        VARCHAR(255)
);

CREATE TABLE bbq_bookings (
    id           INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    booking_id   INT         NOT NULL REFERENCES bookings(id),
    package_type VARCHAR(20) NOT NULL,        -- Standard / Premium / Deluxe
    bbq_date     DATE        NOT NULL,
    bbq_time     TIME        NOT NULL,
    pax          INT         NOT NULL,
    price        DOUBLE      NOT NULL
);

CREATE TABLE lost_found (
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     INT          NOT NULL REFERENCES users(id),
    item_name   VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    date_lost   DATE         NOT NULL,
    location    VARCHAR(100),
    status      VARCHAR(20)  NOT NULL DEFAULT 'pending'
);

CREATE TABLE reviews (
    id         INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    INT NOT NULL REFERENCES users(id),
    booking_id INT NOT NULL REFERENCES bookings(id),
    rating     INT NOT NULL,                  -- 1 to 5
    comment    VARCHAR(500)
);

CREATE TABLE promotions (
    id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title       VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    discount    INT          NOT NULL,        -- percent
    valid_until DATE,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ------------------------------------------------------------
-- Sample data (change or delete as you like)
-- Admin login:    username admin            password admin123
-- Customer login: customer@example.com      password customer123
-- ------------------------------------------------------------
INSERT INTO users(name, ic, phone, email, password, role) VALUES
 ('Staff', '000000-00-0000', '0100000000', 'admin@alangmanja.com',
  '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin');

INSERT INTO users(name, ic, phone, email, password, role) VALUES
 ('Sample Customer', '900101-10-1234', '0123456789', 'customer@example.com',
  'b041c0aeb35bb0fa4aa668ca5a920b590196fdaf9a00eb852c9b7f4d123cc6d6', 'customer');

INSERT INTO accommodations(type, name, description, price, capacity) VALUES
 ('Chalet', 'Riverside Chalet', 'Cosy chalet beside the river.', 250.00, 4);
INSERT INTO accommodations(type, name, description, price, capacity) VALUES
 ('Villa', 'Family Villa', 'Spacious villa for big families.', 450.00, 8);
INSERT INTO accommodations(type, name, description, price, capacity) VALUES
 ('Camping', 'Camping Site', 'Tent pitch with shared facilities.', 80.00, 4);

INSERT INTO promotions(title, description, discount, valid_until, active) VALUES
 ('Year-End Special', '10% off all stays.', 10, '2027-12-31', TRUE);
