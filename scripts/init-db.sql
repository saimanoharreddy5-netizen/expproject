-- This script runs automatically when MySQL container starts for the first time.
-- Creates three separate schemas - one per microservice (Database per Service pattern).

CREATE DATABASE IF NOT EXISTS edu_users;
CREATE DATABASE IF NOT EXISTS edu_courses;
CREATE DATABASE IF NOT EXISTS edu_enrollments;

-- Grant the app user access to all three schemas
GRANT ALL PRIVILEGES ON edu_users.* TO 'eduportal'@'%';
GRANT ALL PRIVILEGES ON edu_courses.* TO 'eduportal'@'%';
GRANT ALL PRIVILEGES ON edu_enrollments.* TO 'eduportal'@'%';

FLUSH PRIVILEGES;
