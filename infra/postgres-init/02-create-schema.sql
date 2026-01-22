-- ============================================================================
-- Student Management System - Database Schema
-- ============================================================================
-- IMPORTANT: Make sure you are connected to the 'student_mgmt' database
--            before running this script (select it in your GUI client)

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================================================
-- CORE TABLES
-- ============================================================================

-- Academic Years
CREATE TABLE IF NOT EXISTS academic_years (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    year INTEGER NOT NULL,
    name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN DEFAULT FALSE,
    
    -- Audit columns
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_year_range CHECK (year >= 1900 AND year <= 2100),
    CONSTRAINT chk_date_range CHECK (end_date > start_date)
);

-- Semesters
CREATE TABLE IF NOT EXISTS semesters (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    academic_year_id UUID NOT NULL REFERENCES academic_years(id) ON DELETE CASCADE,
    semester_number INTEGER NOT NULL,
    name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN DEFAULT FALSE,
    
    -- Audit columns
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_semester_number CHECK (semester_number >= 1 AND semester_number <= 3),
    CONSTRAINT chk_semester_dates CHECK (end_date > start_date)
);

-- Students
CREATE TABLE IF NOT EXISTS students (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id VARCHAR(255) NOT NULL UNIQUE, -- Keycloak User ID
    student_code VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    
    -- Audit columns
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_student_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'GRADUATED', 'SUSPENDED')),
    CONSTRAINT chk_email_format CHECK (email ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);

-- Teachers
CREATE TABLE IF NOT EXISTS teachers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id VARCHAR(255) NOT NULL UNIQUE, -- Keycloak User ID
    teacher_code VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    department VARCHAR(100),
    
    -- Audit columns
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_teacher_email_format CHECK (email ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);

-- Classes
CREATE TABLE IF NOT EXISTS classes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    class_code VARCHAR(20) NOT NULL UNIQUE,
    class_name VARCHAR(200) NOT NULL,
    teacher_id UUID NOT NULL REFERENCES teachers(id) ON DELETE RESTRICT,
    academic_year_id UUID NOT NULL REFERENCES academic_years(id) ON DELETE RESTRICT,
    semester_id UUID NOT NULL REFERENCES semesters(id) ON DELETE RESTRICT,
    capacity INTEGER DEFAULT 50,
    room_number VARCHAR(50),
    schedule JSONB, -- Flexible schedule format
    status VARCHAR(20) DEFAULT 'OPEN',
    
    -- Audit columns
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_capacity CHECK (capacity > 0 AND capacity <= 500),
    CONSTRAINT chk_class_status CHECK (status IN ('OPEN', 'CLOSED', 'ARCHIVED'))
);

-- Student-Class Enrollment (Junction table)
CREATE TABLE IF NOT EXISTS student_classes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    class_id UUID NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
    enrollment_date TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(20) DEFAULT 'ENROLLED',
    
    -- Audit columns
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_enrollment_status CHECK (status IN ('ENROLLED', 'DROPPED', 'COMPLETED', 'FAILED')),
    CONSTRAINT uk_student_class UNIQUE (student_id, class_id) -- Prevent duplicate enrollments
);

-- Assessments (Grading structure definition)
CREATE TABLE IF NOT EXISTS assessments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    class_id UUID NOT NULL REFERENCES classes(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL, -- e.g., "Midterm Exam", "Final Project"
    type VARCHAR(20) NOT NULL, -- EXAM, QUIZ, ASSIGNMENT, PROJECT
    weight DECIMAL(5,4) NOT NULL, -- 0.0 to 1.0 (0% to 100%)
    max_score DECIMAL(10,2) NOT NULL, -- e.g., 10.0, 100.0
    is_published BOOLEAN DEFAULT FALSE, -- Allow students to view scores
    due_date DATE,
    description TEXT,
    
    -- Audit columns
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_assessment_type CHECK (type IN ('EXAM', 'QUIZ', 'ASSIGNMENT', 'PROJECT', 'PRESENTATION', 'LAB')),
    CONSTRAINT chk_weight_range CHECK (weight >= 0 AND weight <= 1),
    CONSTRAINT chk_max_score CHECK (max_score > 0)
);

-- Grades (Stores individual scores)
CREATE TABLE IF NOT EXISTS grades (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    assessment_id UUID NOT NULL REFERENCES assessments(id) ON DELETE CASCADE,
    student_id UUID NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    score DECIMAL(10,2) NOT NULL,
    notes TEXT, -- Teacher's comments
    graded_at TIMESTAMP,
    
    -- Audit columns
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by UUID, -- Grading teacher
    updated_by UUID,
    deleted_at TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_score_positive CHECK (score >= 0),
    CONSTRAINT uk_student_assessment UNIQUE (student_id, assessment_id) -- One grade per student per assessment
);

-- ============================================================================
-- INDEXES
-- ============================================================================

-- Entity lookup indexes
CREATE INDEX IF NOT EXISTS idx_students_code ON students(student_code);
CREATE INDEX IF NOT EXISTS idx_students_email ON students(email);
CREATE INDEX IF NOT EXISTS idx_students_user_id ON students(user_id);
CREATE INDEX IF NOT EXISTS idx_teachers_code ON teachers(teacher_code);
CREATE INDEX IF NOT EXISTS idx_teachers_email ON teachers(email);
CREATE INDEX IF NOT EXISTS idx_teachers_user_id ON teachers(user_id);
CREATE INDEX IF NOT EXISTS idx_classes_code ON classes(class_code);

-- Foreign key indexes
CREATE INDEX IF NOT EXISTS idx_semesters_academic_year ON semesters(academic_year_id);
CREATE INDEX IF NOT EXISTS idx_classes_teacher ON classes(teacher_id);
CREATE INDEX IF NOT EXISTS idx_classes_academic_year ON classes(academic_year_id);
CREATE INDEX IF NOT EXISTS idx_classes_semester ON classes(semester_id);
CREATE INDEX IF NOT EXISTS idx_student_classes_student ON student_classes(student_id);
CREATE INDEX IF NOT EXISTS idx_student_classes_class ON student_classes(class_id);
CREATE INDEX IF NOT EXISTS idx_assessments_class ON assessments(class_id);
CREATE INDEX IF NOT EXISTS idx_grades_assessment ON grades(assessment_id);
CREATE INDEX IF NOT EXISTS idx_grades_student ON grades(student_id);

-- Composite indexes for common queries
CREATE INDEX IF NOT EXISTS idx_grades_student_assessment ON grades(student_id, assessment_id);
CREATE INDEX IF NOT EXISTS idx_student_classes_status ON student_classes(status) WHERE deleted_at IS NULL;

-- Soft delete optimization (partial indexes for active records)
CREATE INDEX IF NOT EXISTS idx_students_active ON students(id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_teachers_active ON teachers(id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_classes_active ON classes(id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_assessments_active ON assessments(id) WHERE deleted_at IS NULL;
CREATE INDEX IF NOT EXISTS idx_grades_active ON grades(id) WHERE deleted_at IS NULL;

-- JSONB index for schedule queries
CREATE INDEX IF NOT EXISTS idx_classes_schedule ON classes USING GIN (schedule);

-- Unique constraints for is_current (only one can be true at a time)
CREATE UNIQUE INDEX IF NOT EXISTS idx_only_one_current_year 
ON academic_years (is_current) 
WHERE is_current = true;

CREATE UNIQUE INDEX IF NOT EXISTS idx_only_one_current_semester 
ON semesters (is_current) 
WHERE is_current = true;

-- ============================================================================
-- TRIGGERS FOR AUTOMATIC TIMESTAMP UPDATES
-- ============================================================================

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Apply trigger to all tables
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_academic_years_updated_at') THEN
        CREATE TRIGGER update_academic_years_updated_at BEFORE UPDATE ON academic_years
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_semesters_updated_at') THEN
        CREATE TRIGGER update_semesters_updated_at BEFORE UPDATE ON semesters
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_students_updated_at') THEN
        CREATE TRIGGER update_students_updated_at BEFORE UPDATE ON students
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_teachers_updated_at') THEN
        CREATE TRIGGER update_teachers_updated_at BEFORE UPDATE ON teachers
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_classes_updated_at') THEN
        CREATE TRIGGER update_classes_updated_at BEFORE UPDATE ON classes
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_student_classes_updated_at') THEN
        CREATE TRIGGER update_student_classes_updated_at BEFORE UPDATE ON student_classes
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_assessments_updated_at') THEN
        CREATE TRIGGER update_assessments_updated_at BEFORE UPDATE ON assessments
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'update_grades_updated_at') THEN
        CREATE TRIGGER update_grades_updated_at BEFORE UPDATE ON grades
            FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
    END IF;
END $$;

-- ============================================================================
-- COMMENTS
-- ============================================================================

COMMENT ON TABLE assessments IS 'Defines grading structure for classes (e.g., Midterm 30%, Final 50%)';
COMMENT ON TABLE grades IS 'Stores individual student scores for each assessment';
COMMENT ON COLUMN assessments.weight IS 'Weight in final grade calculation (0.0 to 1.0, sum should be 1.0 per class)';
COMMENT ON COLUMN assessments.is_published IS 'Controls whether students can view their scores';
COMMENT ON INDEX idx_only_one_current_year IS 'Ensures only one academic year can be marked as current';
COMMENT ON INDEX idx_only_one_current_semester IS 'Ensures only one semester can be marked as current';

-- ============================================================================
-- SUCCESS MESSAGE
-- ============================================================================

DO $$
BEGIN
    RAISE NOTICE 'Student Management System schema created successfully!';
END $$;
