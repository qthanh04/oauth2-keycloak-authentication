-- ============================================================================
-- Sample Data for Testing
-- ============================================================================
-- IMPORTANT: Make sure you are connected to the 'student_mgmt' database

-- Insert Academic Year
INSERT INTO academic_years (year, name, start_date, end_date, is_current) VALUES
(2024, 'Academic Year 2024-2025', '2024-09-01', '2025-06-30', true)
ON CONFLICT DO NOTHING;

-- Insert Semesters
INSERT INTO semesters (academic_year_id, semester_number, name, start_date, end_date, is_current)
SELECT 
    id,
    1,
    'Fall 2024',
    '2024-09-01',
    '2024-12-31',
    true
FROM academic_years 
WHERE year = 2024
ON CONFLICT DO NOTHING;

INSERT INTO semesters (academic_year_id, semester_number, name, start_date, end_date, is_current)
SELECT 
    id,
    2,
    'Spring 2025',
    '2025-01-15',
    '2025-06-30',
    false
FROM academic_years 
WHERE year = 2024
ON CONFLICT DO NOTHING;

-- Success message
DO $$
BEGIN
    RAISE NOTICE 'Sample data inserted successfully!';
    RAISE NOTICE 'Academic Year 2024-2025 created';
    RAISE NOTICE 'Fall 2024 and Spring 2025 semesters created';
END $$;
