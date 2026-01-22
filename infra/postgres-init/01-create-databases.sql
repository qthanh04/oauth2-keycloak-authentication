-- ============================================================================
-- Database Initialization Script
-- ============================================================================
-- This script creates the required databases for the Student Management System
-- NOTE: If databases already exist, you'll get an error (which is OK to ignore)
--       OR run these commands manually: DROP DATABASE IF EXISTS <name>; first

-- Create student_mgmt database
CREATE DATABASE student_mgmt
    WITH 
    OWNER = admin
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Create keycloak database
CREATE DATABASE keycloak
    WITH 
    OWNER = admin
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;
