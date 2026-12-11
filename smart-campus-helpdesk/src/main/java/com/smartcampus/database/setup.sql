
-- Create the Smart Campus database.
CREATE DATABASE IF NOT EXISTS smart_campus;

-- Select the database.
USE smart_campus;

-- Create the service requests table.
CREATE TABLE IF NOT EXISTS service_requests (

    id INT AUTO_INCREMENT PRIMARY KEY,

    student_name VARCHAR(100) NOT NULL,

    category VARCHAR(100) NOT NULL,

    description TEXT NOT NULL,

    priority VARCHAR(20) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP

);

-- Display the table structure.
DESCRIBE service_requests;

-- Display all submitted requests.
SELECT * FROM service_requests;
