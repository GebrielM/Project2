-- Help desk table for the combined Project 2 app.
-- Run this once in MySQL. It lives in the SAME database as the users table,
-- so the whole app (login + help desk) uses one connection (see DbConfig.java).

USE project2;

CREATE TABLE IF NOT EXISTS service_requests (

    id INT AUTO_INCREMENT PRIMARY KEY,

    student_name VARCHAR(100) NOT NULL,

    category VARCHAR(100) NOT NULL,

    description TEXT NOT NULL,

    priority VARCHAR(20) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP

);

-- Only needed if the Dev account does not already have rights on the whole
-- project2 database. Run as root:
-- GRANT SELECT, INSERT, UPDATE ON project2.service_requests TO 'Dev'@'localhost';

DESCRIBE service_requests;
