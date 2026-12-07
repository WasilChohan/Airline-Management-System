CREATE DATABASE IF NOT EXISTS airline_db;
USE airline_db;

CREATE TABLE IF NOT EXISTS customers (
    id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_customers_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS flights (
    id INT NOT NULL AUTO_INCREMENT,
    flight_number VARCHAR(20) NOT NULL,
    origin_city VARCHAR(100) NOT NULL,
    origin_country VARCHAR(100) NOT NULL,
    destination_city VARCHAR(100) NOT NULL,
    destination_country VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    seats INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    schedule_type VARCHAR(10) NOT NULL,
    schedule_detail VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_flights_number (flight_number),
    CONSTRAINT chk_flights_price CHECK (price > 0),
    CONSTRAINT chk_flights_seats CHECK (seats >= 0),
    CONSTRAINT chk_flights_status CHECK (status IN ('AVAILABLE', 'CANCELLED')),
    CONSTRAINT chk_flights_schedule_type CHECK (schedule_type IN ('WEEKLY', 'MONTHLY')),
    CONSTRAINT chk_flights_route CHECK (
        LOWER(origin_city) <> LOWER(destination_city)
        OR LOWER(origin_country) <> LOWER(destination_country)
    )
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bookings (
    id INT NOT NULL AUTO_INCREMENT,
    pnr CHAR(8) NOT NULL,
    passenger_name VARCHAR(150) NOT NULL,
    surname VARCHAR(100) NOT NULL,
    flight_id INT NOT NULL,
    checked_in BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    UNIQUE KEY uq_bookings_pnr (pnr),
    KEY idx_bookings_flight_id (flight_id),
    CONSTRAINT fk_bookings_flight
        FOREIGN KEY (flight_id) REFERENCES flights (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;
