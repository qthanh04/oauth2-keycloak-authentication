-- ============================================================================
-- Database Check Script
-- ============================================================================
-- Run this to check if databases already exist

SELECT datname FROM pg_database WHERE datname IN ('student_mgmt', 'keycloak');

-- If both databases exist, you can skip to 02-create-schema.sql
-- If they don't exist, create them manually one at a time in your GUI client:
--
-- 1. Execute this command alone:
--    CREATE DATABASE student_mgmt OWNER admin ENCODING 'UTF8';
--
-- 2. Then execute this command alone:
--    CREATE DATABASE keycloak OWNER admin ENCODING 'UTF8';
--
-- OR use the terminal:
-- docker exec my-postgres psql -U admin -d postgres -c "CREATE DATABASE student_mgmt OWNER admin ENCODING 'UTF8';"
-- docker exec my-postgres psql -U admin -d postgres -c "CREATE DATABASE keycloak OWNER admin ENCODING 'UTF8';"
