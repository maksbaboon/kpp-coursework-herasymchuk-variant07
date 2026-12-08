DROP DATABASE IF EXISTS waste_management_v07;
CREATE DATABASE waste_management_v07
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE waste_management_v07;

CREATE TABLE container_sites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE,
    address VARCHAR(255) NOT NULL,
    district VARCHAR(100) NOT NULL,
    containers_count INT NOT NULL CHECK (containers_count > 0)
) ENGINE=InnoDB;

CREATE TABLE vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    model VARCHAR(100) NOT NULL,
    capacity_m3 DOUBLE NOT NULL CHECK (capacity_m3 > 0)
) ENGINE=InnoDB;

CREATE TABLE removal_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    site_id BIGINT NOT NULL,
    state VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    fill_level DOUBLE NOT NULL CHECK (fill_level BETWEEN 0 AND 100),
    sanitary_risk DOUBLE NOT NULL CHECK (sanitary_risk BETWEEN 0 AND 100),
    overdue_score DOUBLE NOT NULL CHECK (overdue_score BETWEEN 0 AND 100),
    integral_index DOUBLE NOT NULL,
    created_at VARCHAR(32) NOT NULL,
    CONSTRAINT fk_request_site FOREIGN KEY (site_id)
        REFERENCES container_sites(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE trips (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    scheduled_date VARCHAR(32) NOT NULL,
    driver_name VARCHAR(100) NOT NULL,
    CONSTRAINT fk_trip_request FOREIGN KEY (request_id)
        REFERENCES removal_requests(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_trip_vehicle FOREIGN KEY (vehicle_id)
        REFERENCES vehicles(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

INSERT INTO container_sites (code, address, district, containers_count) VALUES
('CS-001', 'вул. Соборності, 45', 'Шевченківський', 4),
('CS-002', 'вул. Європейська, 112', 'Київський', 6),
('CS-003', 'просп. Миру, 18', 'Подільський', 3);

INSERT INTO vehicles (plate_number, model, capacity_m3) VALUES
('BI1234AA', 'МАЗ-5340 (сміттєвоз)', 18.5),
('BI5678BB', 'Ford Trucks 1833', 20.0);

INSERT INTO removal_requests (site_id, state, fill_level, sanitary_risk, overdue_score, integral_index, created_at) VALUES
(1, 'CREATED', 85.0, 70.0, 40.0, 68.5, '2026-11-20 09:00'),
(2, 'PLANNED', 95.0, 80.0, 60.0, 81.0, '2026-11-21 10:30');

INSERT INTO trips (request_id, vehicle_id, scheduled_date, driver_name) VALUES
(2, 1, '2026-11-23 14:00', 'Коваленко О.І.');