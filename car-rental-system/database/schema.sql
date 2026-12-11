CREATE DATABASE IF NOT EXISTS car_rental;
USE car_rental;

CREATE TABLE IF NOT EXISTS vehicles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    type ENUM('HATCHBACK', 'SEDAN', 'SUV', 'LUXURY') NOT NULL,
    fuel_type VARCHAR(20) NOT NULL,
    seats INT NOT NULL,
    base_rate DOUBLE NOT NULL,
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(25) NOT NULL,
    days INT NOT NULL,
    total_cost DOUBLE NOT NULL,
    status ENUM('ACTIVE', 'RETURNED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE
);

INSERT INTO vehicles (brand, model, type, fuel_type, seats, base_rate, available) VALUES
('Maruti', 'Swift ZXi', 'HATCHBACK', 'Petrol', 5, 35.0, TRUE),
('Hyundai', 'i20 N-Line', 'HATCHBACK', 'Petrol', 5, 42.0, TRUE),
('Honda', 'City ZX', 'SEDAN', 'Hybrid', 5, 58.0, TRUE),
('Toyota', 'Camry', 'SEDAN', 'Hybrid', 5, 75.0, TRUE),
('Toyota', 'Fortuner 4x4', 'SUV', 'Diesel', 7, 95.0, TRUE),
('Mahindra', 'XUV700 AX7', 'SUV', 'Diesel', 7, 82.0, TRUE),
('BMW', '5 Series 530i', 'LUXURY', 'Petrol', 5, 165.0, TRUE),
('Mercedes-Benz', 'E-Class E350', 'LUXURY', 'Petrol', 5, 180.0, TRUE);
