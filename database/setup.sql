-- MySQL 8.0 Setup Script for Women's Scholarship Management System
CREATE DATABASE IF NOT EXISTS womens_scholarship_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE womens_scholarship_db;

CREATE TABLE students (
    student_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15),
    date_of_birth DATE,
    course VARCHAR(100),
    college_name VARCHAR(150),
    annual_family_income DECIMAL(12,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE scholarships (
    scholarship_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    scholarship_name VARCHAR(150) NOT NULL,
    description TEXT,
    eligibility_income DECIMAL(12,2),
    amount DECIMAL(12,2),
    deadline DATE,
    status VARCHAR(30) DEFAULT 'ACTIVE'
);

CREATE TABLE applications (
    application_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    scholarship_id BIGINT NOT NULL,
    application_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) DEFAULT 'PENDING',
    remarks VARCHAR(500),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (scholarship_id) REFERENCES scholarships(scholarship_id),
    UNIQUE (student_id, scholarship_id)
);

CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

INSERT INTO scholarships
(scholarship_name, description, eligibility_income, amount, deadline)
VALUES
('Women Education Scholarship',
 'Financial support for women students.',
 300000, 20000, '2027-06-30'),

('Merit Based Scholarship',
 'Scholarship for academically meritorious students.',
 500000, 15000, '2027-07-31');

SHOW TABLES;

SELECT * FROM scholarships;

-- Optional: Create a dedicated local application user instead of root
-- CREATE USER IF NOT EXISTS 'wscholars_user'@'localhost' IDENTIFIED BY 'Wscholars@2026';
-- GRANT ALL PRIVILEGES ON womens_scholarship_db.* TO 'wscholars_user'@'localhost';
-- FLUSH PRIVILEGES;

-- Note: Hibernate (spring.jpa.hibernate.ddl-auto=update) and DataSeeder
-- automatically create the tables (users, students, scholarships, applications)
-- and seed the default admin, 5 scholarships, 2 sample students, and 2 sample applications.
