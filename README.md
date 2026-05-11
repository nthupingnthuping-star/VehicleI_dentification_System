# 🚗 Vehicle Identification System

## Project Overview
A JavaFX desktop application for managing vehicles, users, insurance, police reports, workshop services, and customer queries with role-based access control. The system connects to a PostgreSQL database via JDBC and implements all required OOP concepts including inheritance and polymorphism.

## 👥 User Roles & Login Credentials

| Role | Username | Password | Access |
|------|----------|----------|--------|
| **Admin** | admin | admin123 | Full system access |
| **Police** | police1 | police123 | Police reports & violations |
| **Insurance** | insurance1 | ins123 | Insurance policies |
| **Workshop** | workshop1 | shop123 | Service records |
| **Customer** | john.doe | john123 | Own vehicles only |

## ✨ Features

### Core Features
- **Vehicle Management** - Add, delete, search vehicles
- **User Management** - Add, delete users with roles
- **Insurance Module** - Policies and claims
- **Police Module** - Reports and violations
- **Workshop Module** - Service records
- **Customer Queries** - Submit and respond to questions

### UI Components (Grading Requirements)
- **Menu Bar** - File, User, Vehicle, Help menus
- **TableView** - Data displayed in tables
- **Pagination** - 5 records per page on all tables
- **ScrollPane** - 25+ items in Records tab
- **Progress Indicators** - Progress bar and indicator
- **Visual Effects** - FadeTransition and DropShadow
- **PostgreSQL Integration** - JDBC connection
- **Exception Handling** - Try-catch blocks everywhere
- **Inheritance & Polymorphism** - Vehicle extended by InsuranceVehicle

## 🛠 Technologies

| Technology | Version |
|------------|---------|
| Java | 17 |
| JavaFX | 21 |
| PostgreSQL | 17 |
| Maven | - |
| JDBC | - |

## 🗄 Database Schema

### Tables Created

#### 1. vehicles
```sql
CREATE TABLE IF NOT EXISTS vehicles (
    id SERIAL PRIMARY KEY,
    registration_number VARCHAR(50) UNIQUE NOT NULL,
    make VARCHAR(50),
    model VARCHAR(50),
    year INTEGER,
    owner_id INTEGER REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS service_records (
    service_id SERIAL PRIMARY KEY,
    vehicle_id INTEGER REFERENCES vehicles(id) ON DELETE CASCADE,
    service_date DATE DEFAULT CURRENT_DATE,
    service_type VARCHAR(50),
    description TEXT,
    cost DECIMAL(10,2) CHECK (cost >= 0),
    mechanic_name VARCHAR(100),
    status VARCHAR(20) DEFAULT 'Completed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS insurance_policies (
    policy_id SERIAL PRIMARY KEY,
    vehicle_id INTEGER REFERENCES vehicles(id) ON DELETE CASCADE,
    insurance_company VARCHAR(100),
    policy_number VARCHAR(50) UNIQUE NOT NULL,
    start_date DATE,
    end_date DATE,
    coverage_details TEXT,
    premium_amount DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS claims (
    claim_id SERIAL PRIMARY KEY,
    policy_id INTEGER REFERENCES insurance_policies(policy_id) ON DELETE CASCADE,
    claim_date DATE DEFAULT CURRENT_DATE,
    claim_amount DECIMAL(10,2),
    status VARCHAR(20) DEFAULT 'Pending',
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS police_reports (
    report_id SERIAL PRIMARY KEY,
    vehicle_id INTEGER REFERENCES vehicles(id) ON DELETE CASCADE,
    report_date DATE DEFAULT CURRENT_DATE,
    report_type VARCHAR(50),
    description TEXT,
    officer_name VARCHAR(100),
    status VARCHAR(20) DEFAULT 'Open',
    resolution TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS violations (
    violation_id SERIAL PRIMARY KEY,
    vehicle_id INTEGER REFERENCES vehicles(id) ON DELETE CASCADE,
    violation_date DATE DEFAULT CURRENT_DATE,
    violation_type VARCHAR(100),
    fine_amount DECIMAL(10,2),
    status VARCHAR(20) DEFAULT 'Unpaid',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS customer_queries (
    query_id SERIAL PRIMARY KEY,
    customer_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    vehicle_id INTEGER REFERENCES vehicles(id) ON DELETE CASCADE,
    query_date DATE DEFAULT CURRENT_DATE,
    query_text TEXT NOT NULL,
    response_text TEXT,
    status VARCHAR(20) DEFAULT 'Pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(20),
    address TEXT,
    role VARCHAR(20)
);

 Stored Procedures

CREATE OR REPLACE PROCEDURE add_police_report_procedure(
    p_vehicle_id INT,
    p_report_type VARCHAR,
    p_description TEXT,
    p_officer_name VARCHAR
)
LANGUAGE plpgsql
AS '
BEGIN
    INSERT INTO PoliceReport (vehicle_id, report_date, report_type, description, officer_name)
    VALUES (p_vehicle_id, CURRENT_DATE, p_report_type, p_description, p_officer_name);
END;
';

CREATE OR REPLACE PROCEDURE add_insurance_policy_procedure(
    p_vehicle_id INT,
    p_insurance_company VARCHAR,
    p_policy_number VARCHAR,
    p_start_date DATE,
    p_end_date DATE,
    p_coverage_details TEXT
)
LANGUAGE plpgsql
AS '
BEGIN
    INSERT INTO InsurancePolicy (vehicle_id, insurance_company, policy_number, start_date, end_date, coverage_details)
    VALUES (p_vehicle_id, p_insurance_company, p_policy_number, p_start_date, p_end_date, p_coverage_details);
END;
';

CREATE OR REPLACE PROCEDURE add_customer_query_procedure(
    p_customer_id INT,
    p_vehicle_id INT,
    p_query_text TEXT
)
LANGUAGE plpgsql
AS '
BEGIN
    INSERT INTO CustomerQuery (customer_id, vehicle_id, query_date, query_text, response_text)
    VALUES (p_customer_id, p_vehicle_id, CURRENT_DATE, p_query_text, NULL);
END;
';

CREATE OR REPLACE PROCEDURE add_service_procedure(
    p_vehicle_id INT,
    p_service_date DATE,
    p_service_type VARCHAR,
    p_description TEXT,
    p_cost DECIMAL
)
LANGUAGE plpgsql
AS '
BEGIN
    INSERT INTO ServiceHistory (vehicle_id, service_date, service_type, description, cost)
    VALUES (p_vehicle_id, p_service_date, p_service_type, p_description, p_cost);
END;
';

Functions

CREATE FUNCTION add_vehicle(
    p_registration_number VARCHAR,
    p_make VARCHAR,
    p_model VARCHAR,
    p_year INTEGER,
    p_owner_id INTEGER
)
RETURNS VOID AS '
    INSERT INTO vehicles (registration_number, make, model, year, owner_id)
    VALUES (p_registration_number, p_make, p_model, p_year, p_owner_id);
' LANGUAGE SQL;

CREATE FUNCTION pay_violation(p_violation_id INTEGER)
RETURNS VOID AS '
    UPDATE violations
    SET status = ''Paid''
    WHERE violation_id = p_violation_id;
' LANGUAGE SQL;

CREATE OR REPLACE FUNCTION register_customer(
    p_username VARCHAR,
    p_password VARCHAR,
    p_full_name VARCHAR,
    p_email VARCHAR,
    p_phone VARCHAR,
    p_address TEXT
)
RETURNS VOID AS '
INSERT INTO users (username, password, full_name, email, phone, address, role)
VALUES (p_username, p_password, p_full_name, p_email, p_phone, p_address, ''CUSTOMER'')
' LANGUAGE SQL;

CREATE OR REPLACE FUNCTION get_vehicle_service_history(p_vehicle_id INTEGER)
RETURNS TABLE(
    service_date DATE,
    service_type VARCHAR,
    description TEXT,
    cost DECIMAL,
    mechanic_name VARCHAR
) AS
'SELECT s.service_date, s.service_type, s.description, s.cost, s.mechanic_name
FROM service_records s
WHERE s.vehicle_id = p_vehicle_id
ORDER BY s.service_date DESC;'
LANGUAGE SQL;

CREATE OR REPLACE FUNCTION update_vehicle_timestamp()
RETURNS TRIGGER
LANGUAGE plpgsql
AS '
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END';

Views Created

CREATE OR REPLACE VIEW active_insurance_view AS
SELECT
    ip.policy_id,
    ip.policy_number,
    ip.insurance_company,
    ip.start_date,
    ip.end_date,
    ip.coverage_details,
    ip.premium_amount,
    v.registration_number,
    v.make,
    v.model,
    u.full_name AS owner_name,
    u.phone AS owner_phone,
    (ip.end_date - CURRENT_DATE) AS days_remaining
FROM insurance_policies ip
JOIN vehicles v ON ip.vehicle_id = v.id
JOIN users u ON v.owner_id = u.id
WHERE ip.end_date >= CURRENT_DATE
ORDER BY ip.end_date ASC;

CREATE OR REPLACE VIEW outstanding_violations_view AS
SELECT
    vio.violation_id,
    vio.violation_type,
    vio.violation_date,
    vio.fine_amount,
    v.registration_number,
    v.make,
    v.model,
    u.full_name AS owner_name,
    u.phone AS owner_phone,
    u.email AS owner_email
FROM violations vio
JOIN vehicles v ON vio.vehicle_id = v.id
JOIN users u ON v.owner_id = u.id
WHERE vio.status = 'Unpaid'
ORDER BY vio.violation_date DESC;

CREATE OR REPLACE VIEW paid_violations_view AS
SELECT
    vio.violation_id,
    vio.violation_type,
    vio.violation_date,
    vio.fine_amount,
    v.registration_number,
    v.make,
    v.model,
    u.full_name AS owner_name
FROM violations vio
JOIN vehicles v ON vio.vehicle_id = v.id
JOIN users u ON v.owner_id = u.id
WHERE vio.status = 'Paid'
ORDER BY vio.violation_date DESC;

CREATE OR REPLACE VIEW closed_police_reports_view AS
SELECT
    pr.report_id,
    pr.report_type,
    pr.report_date,
    pr.description,
    pr.officer_name,
    pr.resolution,
    v.registration_number
FROM police_reports pr
JOIN vehicles v ON pr.vehicle_id = v.id
WHERE pr.status = 'Closed'
ORDER BY pr.report_date DESC;

CREATE OR REPLACE VIEW vehicle_service_history_view AS
SELECT
    s.service_id,
    s.service_date,
    s.service_type,
    s.description,
    s.cost,
    s.mechanic_name,
    s.status AS service_status,
    v.registration_number,
    v.make,
    v.model,
    u.full_name AS owner_name
FROM service_records s
JOIN vehicles v ON s.vehicle_id = v.id
JOIN users u ON v.owner_id = u.id
ORDER BY s.service_date DESC;

CREATE OR REPLACE VIEW customer_queries_view AS
SELECT
    cq.query_id,
    cq.query_date,
    cq.query_text,
    cq.response_text,
    cq.status AS query_status,
    u.full_name AS customer_name,
    u.email AS customer_email,
    u.phone AS customer_phone,
    v.registration_number,
    v.make,
    v.model
FROM customer_queries cq
JOIN users u ON cq.customer_id = u.id
JOIN vehicles v ON cq.vehicle_id = v.id
ORDER BY cq.query_date DESC;

CREATE OR REPLACE VIEW pending_queries_view AS
SELECT
    cq.query_id,
    cq.query_date,
    cq.query_text,
    u.full_name AS customer_name,
    u.email AS customer_email,
    v.registration_number
FROM customer_queries cq
JOIN users u ON cq.customer_id = u.id
JOIN vehicles v ON cq.vehicle_id = v.id
WHERE cq.status = 'Pending'
ORDER BY cq.query_date ASC;

CREATE OR REPLACE VIEW claims_summary_view AS
SELECT
    c.claim_id,
    c.claim_date,
    c.claim_amount,
    c.status AS claim_status,
    c.description,
    ip.policy_number,
    ip.insurance_company,
    v.registration_number,
    v.make,
    v.model,
    u.full_name AS owner_name
FROM claims c
JOIN insurance_policies ip ON c.policy_id = ip.policy_id
JOIN vehicles v ON ip.vehicle_id = v.id
JOIN users u ON v.owner_id = u.id
ORDER BY c.claim_date DESC;

CREATE OR REPLACE VIEW vehicle_ownership_view AS
SELECT
    u.id AS owner_id,
    u.full_name AS owner_name,
    u.email AS owner_email,
    COUNT(v.id) AS total_vehicles,
    STRING_AGG(v.registration_number, ', ') AS vehicle_registrations
FROM users u
LEFT JOIN vehicles v ON u.id = v.owner_id
WHERE u.role = 'CUSTOMER'
GROUP BY u.id, u.full_name, u.email
ORDER BY total_vehicles DESC;

Triggers

CREATE TRIGGER trigger_update_vehicle_timestamp
BEFORE UPDATE ON vehicles
FOR EACH ROW
EXECUTE FUNCTION update_vehicle_timestamp();
