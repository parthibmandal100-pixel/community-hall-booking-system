CREATE DATABASE IF NOT EXISTS community_hall_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE community_hall_db;

CREATE TABLE IF NOT EXISTS halls (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    location VARCHAR(150) NOT NULL,
    capacity INT NOT NULL,
    price_per_hour DECIMAL(10,2) NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    event_name VARCHAR(120) NOT NULL,
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    hall_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    CONSTRAINT fk_booking_hall FOREIGN KEY (hall_id) REFERENCES halls(id)
);

INSERT INTO halls (name, location, capacity, price_per_hour, description, active)
SELECT 'Main Community Hall', 'Kolkata', 200, 1500.00, 'Large hall for community events', TRUE
WHERE NOT EXISTS (SELECT 1 FROM halls WHERE name = 'Main Community Hall');

INSERT INTO halls (name, location, capacity, price_per_hour, description, active)
SELECT 'Small Meeting Hall', 'Kolkata', 50, 600.00, 'Suitable for meetings and small functions', TRUE
WHERE NOT EXISTS (SELECT 1 FROM halls WHERE name = 'Small Meeting Hall');
