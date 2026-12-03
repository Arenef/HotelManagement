-- HOTEL MANAGEMENT SYSTEM DATABASE CREATION SCRIPT
-- 1. Create and use Database
CREATE DATABASE IF NOT EXISTS hotel_management_system
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE hotel_management_system;
-- GROUP 1: HUMAN RESOURCES & CUSTOMER MANAGEMENT (Parent tables)

-- Table 1: Roles / Positions (3NF: Separate base salary from employees)
CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_code VARCHAR(20) NOT NULL COMMENT 'Mnemonic code, e.g., RECEPT, MANAGER',
    role_name VARCHAR(100) NOT NULL,
    base_salary DECIMAL(14,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_roles_code UNIQUE (role_code),
    CONSTRAINT ck_roles_salary CHECK (base_salary >= 0)
) ENGINE=InnoDB COMMENT='Stores role information and base salary (3NF)';

-- Table 2: Employees
CREATE TABLE employees (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_code VARCHAR(20) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    date_of_birth DATE NOT NULL,
    phone VARCHAR(20),
    role_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uk_employees_code UNIQUE (employee_code),
    CONSTRAINT fk_employees_role
        FOREIGN KEY (role_id) REFERENCES roles(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB COMMENT='Employee information';

-- Table 3: Customers
CREATE TABLE customers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(150) NOT NULL,
    identity_number VARCHAR(50) NOT NULL COMMENT 'ID Card or Passport Number',
    phone VARCHAR(20),
    email VARCHAR(150),
    PRIMARY KEY (id),
    CONSTRAINT uk_customers_identity UNIQUE (identity_number)
) ENGINE=InnoDB COMMENT='Customer information';

-- GROUP 2: ROOM INFRASTRUCTURE

-- Table 4: Room Types (3NF: Separate daily rate and capacity from specific rooms)
CREATE TABLE room_types (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_type_name VARCHAR(100) NOT NULL COMMENT 'e.g., Standard, Deluxe, Suite',
    daily_rate DECIMAL(12,2) NOT NULL DEFAULT 0,
    max_occupancy INT NOT NULL DEFAULT 2,
    PRIMARY KEY (id),
    CONSTRAINT ck_room_types_rate CHECK (daily_rate >= 0),
    CONSTRAINT ck_room_types_occupancy CHECK (max_occupancy > 0)
) ENGINE=InnoDB COMMENT='Room type and pricing information (3NF)';

-- Table 5: Rooms (Specific rooms)
CREATE TABLE rooms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_number VARCHAR(10) NOT NULL COMMENT 'Room number, e.g., 101, 202A',
    room_type_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE, OCCUPIED, CLEANING, MAINTENANCE',
    PRIMARY KEY (id),
    CONSTRAINT uk_rooms_number UNIQUE (room_number),
    CONSTRAINT fk_rooms_type
        FOREIGN KEY (room_type_id) REFERENCES room_types(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB COMMENT='List of specific rooms';
-- GROUP 3: BOOKINGS & SERVICES (Core operations)

-- Table 6: Bookings (General booking information)
CREATE TABLE bookings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_code VARCHAR(20) NOT NULL,
    customer_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL COMMENT 'Employee who created the booking',
    booking_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deposit_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED' COMMENT 'CONFIRMED, CHECKED_IN, COMPLETED, CANCELLED',
    PRIMARY KEY (id),
    CONSTRAINT uk_bookings_code UNIQUE (booking_code),
    CONSTRAINT ck_bookings_deposit CHECK (deposit_amount >= 0),
    CONSTRAINT fk_bookings_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_bookings_employee
        FOREIGN KEY (employee_id) REFERENCES employees(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB COMMENT='General booking transaction details';

-- Table 7: Booking Details (Resolves M:N relationship between Bookings and Rooms)
-- 3NF: Stores actual check-in/out dates for each specific room.
CREATE TABLE booking_details (
    booking_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    actual_check_in_date DATETIME,
    actual_check_out_date DATETIME,
    PRIMARY KEY (booking_id, room_id), -- Composite PK
    CONSTRAINT fk_bd_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_bd_room
        FOREIGN KEY (room_id) REFERENCES rooms(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    -- Constraint: Check-out date must be after check-in date
    CONSTRAINT ck_bd_dates CHECK (actual_check_out_date IS NULL OR actual_check_in_date IS NULL OR actual_check_out_date > actual_check_in_date)
) ENGINE=InnoDB COMMENT='Specific rooms assigned in a booking (3NF)';

-- Table 8: Services Catalog
CREATE TABLE services (
    id BIGINT NOT NULL AUTO_INCREMENT,
    service_name VARCHAR(150) NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT ck_services_price CHECK (unit_price >= 0)
) ENGINE=InnoDB COMMENT='Hotel services catalog';

-- Table 9: Service Usages (Tracks services ordered by guests during their stay)
CREATE TABLE service_usages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL COMMENT 'Linked to the active booking',
    service_id BIGINT NOT NULL,
    usage_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    quantity INT NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT ck_su_quantity CHECK (quantity > 0),
    CONSTRAINT fk_su_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_su_service
        FOREIGN KEY (service_id) REFERENCES services(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB COMMENT='History of services used by guests';

-- GROUP 4: BILLING / INVOICING

-- Table 10: Invoices (Generated upon checkout)
-- 3NF: 'Total Amount' is NOT stored as it is a derived attribute calculated from rooms and services.
CREATE TABLE invoices (
    id BIGINT NOT NULL AUTO_INCREMENT,
    invoice_no VARCHAR(20) NOT NULL,
    booking_id BIGINT NOT NULL,
    created_by_employee_id BIGINT NOT NULL COMMENT 'Cashier who issued the invoice',
    invoice_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_method VARCHAR(30) COMMENT 'CASH, CREDIT_CARD, TRANSFER',
    notes VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT uk_invoices_no UNIQUE (invoice_no),
    -- A booking generally has only one final consolidated invoice
    CONSTRAINT uk_invoices_booking UNIQUE (booking_id), 
    CONSTRAINT fk_invoices_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_invoices_employee
        FOREIGN KEY (created_by_employee_id) REFERENCES employees(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB COMMENT='Final payment invoice (3NF)';

-- CREATE INDEXES (For query optimization based on reference style)

-- Search by names
CREATE INDEX idx_employees_name ON employees(full_name);
CREATE INDEX idx_customers_name ON customers(full_name);

-- Search room by status (e.g., finding available rooms)
CREATE INDEX idx_rooms_status ON rooms(status);

-- Search bookings by date
CREATE INDEX idx_bookings_date ON bookings(booking_date);

-- Foreign Key Indexes 
CREATE INDEX idx_fk_emp_role ON employees(role_id);
CREATE INDEX idx_fk_rooms_type ON rooms(room_type_id);
CREATE INDEX idx_fk_bk_cust ON bookings(customer_id);
CREATE INDEX idx_fk_bk_emp ON bookings(employee_id);
CREATE INDEX idx_fk_su_bk ON service_usages(booking_id);
CREATE INDEX idx_fk_inv_bk ON invoices(booking_id);