CREATE DATABASE IF NOT EXISTS flight_booking_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE flight_booking_db;

SET NAMES utf8mb4;
SET time_zone = '+07:00';

DROP TABLE IF EXISTS error_logs;
DROP TABLE IF EXISTS tickets;
DROP TABLE IF EXISTS flights;

CREATE TABLE flights (
    id BIGINT NOT NULL AUTO_INCREMENT,
    flight_number VARCHAR(20) NOT NULL,
    departure_time DATETIME(6) NOT NULL,
    available_seats INT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_flights_flight_number (flight_number),
    KEY idx_flights_departure_time (departure_time),
    CONSTRAINT chk_flights_available_seats_non_negative CHECK (available_seats >= 0)
) ENGINE=InnoDB;

CREATE TABLE tickets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    passenger_name VARCHAR(120) NOT NULL,
    flight_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_tickets_flight_id (flight_id),
    KEY idx_tickets_status (status),
    CONSTRAINT fk_tickets_flight
        FOREIGN KEY (flight_id)
        REFERENCES flights (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_tickets_status CHECK (status IN ('BOOKED', 'CANCELED'))
) ENGINE=InnoDB;

CREATE TABLE error_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    `timestamp` DATETIME(6) NOT NULL,
    method_name VARCHAR(255) NOT NULL,
    exception_message VARCHAR(1000) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_error_logs_timestamp (`timestamp`)
) ENGINE=InnoDB;

INSERT INTO flights (flight_number, departure_time, available_seats) VALUES
('VN123', DATE_ADD(NOW(6), INTERVAL 48 HOUR), 5),
('VN999', DATE_ADD(NOW(6), INTERVAL 10 HOUR), 5),
('VN777', DATE_ADD(NOW(6), INTERVAL 72 HOUR), 0);

INSERT INTO tickets (passenger_name, flight_id, status)
SELECT 'TEST USER', f.id, 'BOOKED'
FROM flights f
WHERE f.flight_number = 'VN123';

SELECT
    f.id,
    f.flight_number,
    f.departure_time,
    f.available_seats,
    TIMESTAMPDIFF(HOUR, NOW(), f.departure_time) AS hours_until_departure
FROM flights f
ORDER BY f.departure_time;

SELECT
    t.id AS ticket_id,
    t.passenger_name,
    t.status,
    f.flight_number,
    f.departure_time,
    TIMESTAMPDIFF(HOUR, NOW(), f.departure_time) AS hours_until_departure,
    CASE
        WHEN TIMESTAMPDIFF(HOUR, NOW(), f.departure_time) < 24 THEN 'BLOCK'
        ELSE 'ALLOW'
    END AS cancel_rule
FROM tickets t
JOIN flights f ON f.id = t.flight_id
ORDER BY t.id;

SELECT
    e.id,
    e.`timestamp`,
    e.method_name,
    e.exception_message
FROM error_logs e
ORDER BY e.id DESC;
