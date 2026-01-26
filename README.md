x# 🎓 Student Management System

> A comprehensive web-based student management system with OAuth 2.0 authentication using Keycloak, Spring Boot backend, and PostgreSQL database.

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![Keycloak](https://img.shields.io/badge/Keycloak-26.2-red.svg)](https://www.keycloak.org/)

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Architecture](#-architecture)
- [Technology Stack](#-technology-stack)
- [Features](#-features)
- [Quick Start](#-quick-start)
- [API Documentation](#-api-documentation)
- [Database Schema](#-database-schema)
- [Authentication](#-authentication)
- [Development](#-development)
- [Testing](#-testing)
- [Deployment](#-deployment)

---

## 🎯 Overview

This system provides a comprehensive solution for managing students, teachers, classes, grades, and academic performance in an educational institution. Built with modern technologies and security best practices.

### Key Highlights

✅ **Secure Authentication** - OAuth 2.0 / OpenID Connect with Keycloak  
✅ **Role-Based Access Control** - ADMIN, TEACHER, STUDENT roles  
✅ **Complete CRUD Operations** - Students, Teachers, Classes, Grades  
✅ **Grade Management** - Multiple assessment types with automatic GPA calculation  
✅ **Bulk Operations** - Import/export students, bulk grade entry  
✅ **Analytics** - Student performance tracking and reports  
✅ **RESTful API** - Well-documented API endpoints  

---

## 🏗️ Architecture

```
┌─────────────────┐      ┌──────────────┐      ┌─────────────────┐
│   Next.js       │─────▶│  Keycloak    │◀────▶│  Spring Boot    │
│   Frontend      │      │ Auth Server  │      │   Backend API   │
│   (Port 3000)   │      │  (Port 8080) │      │   (Port 8081)   │
└─────────────────┘      └──────────────┘      └─────────────────┘
                                │                       │
                                └───────────────────────┘
                                          │
                                   ┌──────▼──────┐
                                   │ PostgreSQL  │
                                   │ (Port 5432) │
                                   └─────────────┘
```

### System Components

- **Backend API**: Spring Boot REST API with OAuth2 resource server
- **Authentication**: Keycloak as OpenID Connect provider
- **Database**: PostgreSQL for data persistence
- **Frontend**: Next.js with NextAuth.js (optional)

---

## 🛠️ Technology Stack

### Backend

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17+ | Programming language |
| Spring Boot | 3.2 | Application framework |
| Spring Security | 6.x | Security & OAuth2 |
| Spring Data JPA | 3.2 | Data access layer |
| PostgreSQL | 16 | Database |
| Keycloak | 26.2 | Authentication server |
| Maven | 3.9+ | Dependency management |
| ModelMapper | 3.2 | DTO mapping |
| Lombok | 1.18+ | Boilerplate reduction |

### Frontend (Optional)

| Technology | Version | Purpose |
|------------|---------|---------|
| Next.js | 14 | React framework |
| TypeScript | 5.x | Type safety |
| NextAuth.js | 5.x | Authentication |
| TanStack Query | 5.x | Data fetching |
| Tailwind CSS | 3.x | Styling |
| shadcn/ui | Latest | UI components |

### Infrastructure

- **Docker & Docker Compose** - Containerization
- **PostgreSQL 16** - Database
- **Keycloak 26.2** - Identity & Access Management

---

## ✨ Features

### 1. Authentication & Authorization 🔐

- OAuth 2.0 / OpenID Connect integration with Keycloak
- JWT token-based authentication
- Role-based access control (RBAC)
- Three user roles: ADMIN, TEACHER, STUDENT
- Automatic token refresh
- Secure endpoints with method-level security

**Default Users:**

| Username | Password | Role | Permissions |
|----------|----------|------|-------------|
| `admin` | `admin123` | ADMIN | Full system access |
| `teacher.nguyen` | `teacher123` | TEACHER | Manage students, classes, grades |
| `student.pham` | `student123` | STUDENT | View own data |

### 2. Student Management 👨‍🎓

- **CRUD Operations**: Create, read, update, delete students
- **Advanced Search**: Filter by name, email, student code, status
- **Status Tracking**: ACTIVE, INACTIVE, GRADUATED, SUSPENDED, WITHDRAWN
- **Bulk Import**: Import students from CSV/Excel
- **Pagination**: Efficient data loading with sorting
- **Profile Management**: Complete student information tracking

### 3. Teacher Management 👨‍🏫

- Teacher profile management (CRUD)
- Department and specialization tracking
- Class assignments
- Search and filter by department
- Phone and email contact information

### 4. Class Management 📚

- Create and manage classes with unique class codes
- Academic year and semester association
- Teacher assignment
- Room and schedule management
- Capacity tracking
- Bulk student enrollment
- Student removal from classes
- Status: OPEN, CLOSED, ARCHIVED

### 5. Academic Year & Semester Management 📅

**Academic Years:**
- Create academic years (e.g., 2024-2025)
- Set start/end dates
- Mark current academic year
- Year validation (1900-2100)

**Semesters:**
- Create semesters within academic years
- Semester numbering (1-3)
- Set as current semester
- Date range validation

### 6. Assessment Management 📝

- Multiple assessment types:
  - **EXAM**: Midterm, Final exams
  - **QUIZ**: Short assessments
  - **ASSIGNMENT**: Homework, projects
  - **PROJECT**: Major assignments
  - **PRESENTATION**: Oral presentations
  - **LAB**: Laboratory work
  
- Features:
  - Flexible weight distribution (0-100%)
  - Maximum score configuration
  - Publish/unpublish assessments
  - Due date tracking
  - Descriptions and notes

### 7. Grade Management 📊

- Individual grade entry
- Bulk grade import for entire classes
- Automatic GPA calculation
- Grade validation against max scores
- Teacher comments and notes
- Grade publication control
- Student performance tracking
- Transcript generation

### 8. Dashboard & Analytics 📈

- Real-time statistics
- Student performance analytics
- Class performance reports
- Grade distribution charts
- Export to PDF/Excel

--xx

## 🚀 Quick Start

### Prerequisites

- **Docker & Docker Compose** installed
- **Java 17+** (for local development)
- **Maven 3.9+** (for local development)
- **PostgreSQL 16** (if running locally)

### Option 1: Docker Compose (Recommended)

**Note:** Current docker-compose.yml only includes Keycloak. You need to run PostgreSQL separately.

```bash
# Clone repository
git clone https://github.com/qthanh04/oauth2-keycloak-authentication.git
cd oauth2-keycloak-authentication

# Start PostgreSQL
docker run -d \
  --name postgres \
  -e POSTGRES_DB=student_mgmt \
  -e POSTGRES_USER=admin \
  -e POSTGRES_PASSWORD=admin123 \
  -p 5432:5432 \
  postgres:16

# Initialize database (run SQL scripts)
docker exec -i postgres psql -U admin -d student_mgmt < infra/postgres-init/02-create-schema.sql
docker exec -i postgres psql -U admin -d student_mgmt < infra/postgres-init/03-sample-data.sql

# Start Keycloak
docker-compose up -d

# Check logs
docker-compose logs -f
```

This starts:
- PostgreSQL (port 5432) - manual setup
- Keycloak (port 8080) - via docker-compose

### Option 2: Local Development

#### 1. Start PostgreSQL

```bash
docker run -d \
  --name postgres \
  -e POSTGRES_DB=student_mgmt \
  -e POSTGRES_USER=admin \
  -e POSTGRES_PASSWORD=admin123 \
  -p 5432:5432 \
  postgres:16

# Initialize database
docker exec -i postgres psql -U admin -d student_mgmt < infra/postgres-init/02-create-schema.sql
docker exec -i postgres psql -U admin -d student_mgmt < infra/postgres-init/03-sample-data.sql
```

#### 2. Start Keycloak

```bash
cd keycloak
docker-compose up -d
```

#### 3. Run Backend

```bash
./mvnw spring-boot:run
```

### Access Applications

| Application | URL | Credentials |
|-------------|-----|-------------|
| **Backend API** | http://localhost:8081 | JWT Token required |
| **Keycloak Admin** | http://localhost:8080/admin | admin / admin |
| **API Documentation** | http://localhost:8081/swagger-ui.html | - |

---

## 📚 API Documentation

### Base URL

```
http://localhost:8081/api/v1
```

All endpoints require Bearer token authentication (except `/api/auth/*`)

### Important Notes

1. **Authentication Required**: All API endpoints (except `/api/auth/*`) require a valid JWT Bearer token
2. **UUID Format**: All IDs must be valid UUID format (e.g., `123e4567-e89b-12d3-a456-426614174000`)
3. **Date Format**: All dates use ISO 8601 format (YYYY-MM-DD)
4. **Soft Delete**: Records are not physically deleted, only marked with `deletedAt` timestamp
5. **Pagination**: Default page size is 20, maximum is 100
6. **Role-Based Access**: Different roles have different permissions (see Authentication section)

### Core Resources

#### 1. Authentication (`/api/auth`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/auth/login` | Login with username/password | Public |
| POST | `/auth/refresh` | Refresh access token | Public |
| POST | `/auth/logout` | Logout user | Authenticated |

**Login Example:**
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Response:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI...",
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI...",
  "expires_in": 300,
  "token_type": "Bearer"
}
```

#### 2. Academic Years (`/api/v1/academic-years`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/academic-years` | List all academic years (paginated) | ADMIN, TEACHER |
| GET | `/academic-years/all` | List all academic years | ADMIN, TEACHER |
| GET | `/academic-years/current` | Get current academic year | ADMIN, TEACHER, STUDENT |
| GET | `/academic-years/{id}` | Get by ID | ADMIN, TEACHER |
| GET | `/academic-years/year/{year}` | Get by year | ADMIN, TEACHER |
| POST | `/academic-years` | Create new academic year | ADMIN |
| PATCH | `/academic-years/{id}` | Update academic year | ADMIN |
| DELETE | `/academic-years/{id}` | Delete academic year | ADMIN |

**Example Request:**
```json
POST /api/v1/academic-years
{
  "year": 2025,
  "name": "Academic Year 2025-2026",
  "startDate": "2025-09-01",
  "endDate": "2026-06-30",
  "isCurrent": true
}
```

#### 3. Semesters (`/api/v1/semesters`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/semesters` | List all semesters (paginated) | ADMIN, TEACHER |
| GET | `/semesters/all` | List all semesters | ADMIN, TEACHER |
| GET | `/semesters/current` | Get current semester | ADMIN, TEACHER, STUDENT |
| GET | `/semesters/{id}` | Get by ID | ADMIN, TEACHER |
| GET | `/semesters/academic-year/{id}` | Get by academic year | ADMIN, TEACHER |
| POST | `/semesters` | Create new semester | ADMIN |
| PATCH | `/semesters/{id}` | Update semester | ADMIN |
| DELETE | `/semesters/{id}` | Delete semester | ADMIN |

**Example Request:**
```json
POST /api/v1/semesters
{
  "academicYearId": "uuid-here",
  "semesterNumber": 1,
  "name": "Fall 2025",
  "startDate": "2025-09-01",
  "endDate": "2025-12-31",
  "isCurrent": true
}
```

#### 4. Students (`/api/v1/students`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/students` | List all students (paginated) | ADMIN, TEACHER |
| GET | `/students/{id}` | Get student by ID | ADMIN, TEACHER |
| POST | `/students` | Create new student | ADMIN |
| PATCH | `/students/{id}` | Update student | ADMIN |
| DELETE | `/students/{id}` | Delete student | ADMIN |

**Query Parameters:**
- `search`: Search by name, email, code
- `status`: Filter by status (ACTIVE, INACTIVE, etc.)
- `page`, `size`, `sort`: Pagination

#### 5. Teachers (`/api/v1/teachers`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/teachers` | List all teachers | ADMIN |
| GET | `/teachers/{id}` | Get teacher by ID | ADMIN, TEACHER |
| GET | `/teachers/department/{dept}` | Get by department | ADMIN |
| POST | `/teachers` | Create new teacher | ADMIN |
| PATCH | `/teachers/{id}` | Update teacher | ADMIN |
| DELETE | `/teachers/{id}` | Delete teacher | ADMIN |

#### 6. Classes (`/api/v1/classes`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/classes` | List all classes | ADMIN, TEACHER |
| GET | `/classes/{id}` | Get class by ID | ADMIN, TEACHER, STUDENT |
| GET | `/classes/{id}/students` | Get students in class | ADMIN, TEACHER |
| POST | `/classes` | Create new class | ADMIN |
| POST | `/classes/{id}/enroll` | Bulk enroll students | ADMIN, TEACHER |
| PATCH | `/classes/{id}` | Update class | ADMIN |
| DELETE | `/classes/{id}` | Delete class | ADMIN |
| DELETE | `/classes/{classId}/students/{studentId}` | Remove student | ADMIN, TEACHER |

**Example: Create Class**
```json
POST /api/v1/classes
{
  "classCode": "CS101",
  "className": "Introduction to Computer Science",
  "teacherId": "teacher-uuid",
  "academicYearId": "academic-year-uuid",
  "semesterId": "semester-uuid",
  "capacity": 50,
  "roomNumber": "A101",
  "status": "OPEN"
}
```

#### 7. Assessments (`/api/v1/assessments`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/assessments/class/{classId}` | Get assessments by class | ADMIN, TEACHER, STUDENT |
| POST | `/assessments` | Create new assessment | ADMIN, TEACHER |
| PATCH | `/assessments/{id}` | Update assessment | ADMIN, TEACHER |
| DELETE | `/assessments/{id}` | Delete assessment | ADMIN, TEACHER |

#### 8. Grades (`/api/v1/grades`)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/grades/student/{studentId}` | Get student grades | ADMIN, TEACHER, STUDENT |
| GET | `/grades/class/{classId}` | Get class grades | ADMIN, TEACHER |
| POST | `/grades` | Create grade | ADMIN, TEACHER |
| POST | `/grades/bulk` | Bulk grade entry | ADMIN, TEACHER |
| PATCH | `/grades/{id}` | Update grade | ADMIN, TEACHER |
| DELETE | `/grades/{id}` | Delete grade | ADMIN, TEACHER |

### Authentication

#### 1. Login

```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI...",
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI...",
  "expires_in": 300,
  "token_type": "Bearer"
}
```

#### 2. Use Token

```bash
GET /api/v1/students
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI...
```

#### 3. Refresh Token

```bash
POST /api/auth/refresh
Content-Type: application/json

{
  "refresh_token": "eyJhbGciOiJIUzI1NiIsInR5cCI..."
}
```

---

## 🗄️ Database Schema

### Core Tables

#### 1. academic_years
```sql
CREATE TABLE academic_years (
    id UUID PRIMARY KEY,
    year INTEGER NOT NULL,
    name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);
```

#### 2. semesters
```sql
CREATE TABLE semesters (
    id UUID PRIMARY KEY,
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    semester_number INTEGER NOT NULL,
    name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_current BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);
```

#### 3. students
```sql
CREATE TABLE students (
    id UUID PRIMARY KEY,
    user_id VARCHAR(255) UNIQUE,
    student_code VARCHAR(20) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);
```

#### 4. teachers
```sql
CREATE TABLE teachers (
    id UUID PRIMARY KEY,
    user_id VARCHAR(255) UNIQUE NOT NULL,
    teacher_code VARCHAR(20) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    department VARCHAR(100),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);
```

#### 5. classes
```sql
CREATE TABLE classes (
    id UUID PRIMARY KEY,
    class_code VARCHAR(20) UNIQUE NOT NULL,
    class_name VARCHAR(200) NOT NULL,
    teacher_id UUID NOT NULL REFERENCES teachers(id),
    academic_year_id UUID NOT NULL REFERENCES academic_years(id),
    semester_id UUID NOT NULL REFERENCES semesters(id),
    capacity INTEGER DEFAULT 50,
    room_number VARCHAR(50),
    status VARCHAR(20) DEFAULT 'OPEN',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);
```

### Entity Relationships

```
academic_years (1) ──< (N) semesters
academic_years (1) ──< (N) classes
semesters (1) ──< (N) classes
teachers (1) ──< (N) classes
students (N) ><──── (N) classes (via student_classes)
classes (1) ──< (N) assessments
students (1) ──< (N) grades
assessments (1) ──< (N) grades
```

---

## 🔐 Authentication

### Keycloak Configuration

#### 1. Realm Setup

- **Realm Name**: `student-management`
- **Client ID**: `student-management-client`
- **Client Protocol**: `openid-connect`
- **Access Type**: `confidential`

#### 2. Roles Configuration

Create the following realm roles:
- `ADMIN`
- `TEACHER`
- `STUDENT`

#### 3. Users Setup

Default users are pre-configured in Keycloak:

| Username | Email | Roles | Status |
|----------|-------|-------|--------|
| admin | admin@school.edu | ADMIN | Active |
| teacher.nguyen | nguyen@school.edu | TEACHER | Active |
| student.pham | pham@school.edu | STUDENT | Active |

#### 4. Spring Security Configuration

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8080/realms/student-management
          jwk-set-uri: http://localhost:8080/realms/student-management/protocol/openid-connect/certs
```

---

## 💻 Development

### Backend Development

#### Prerequisites
- Java 17+
- Maven 3.9+
- PostgreSQL 16
- Docker (for Keycloak)

#### Setup

1. **Clone repository**
```bash
git clone https://github.com/qthanh04/oauth2-keycloak-authentication.git
cd oauth2-keycloak-authentication
```

2. **Configure application.yml**
```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/student_mgmt
    username: admin
    password: admin123
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

3. **Run application**
```bash
./mvnw spring-boot:run
```

#### Project Structure

```
src/main/java/com/tool/oauth2keycloakauthentication/
├── config/              # Configuration classes
│   ├── security/        # Security configuration
│   └── ModelMapperConfig.java
├── controller/          # REST controllers
│   ├── AcademicYearController.java
│   ├── SemesterController.java
│   ├── StudentController.java
│   ├── TeacherController.java
│   ├── ClassController.java
│   ├── AssessmentController.java
│   └── GradeController.java
├── dto/                 # Data Transfer Objects
│   ├── request/         # Request DTOs
│   └── response/        # Response DTOs
├── entity/              # JPA entities
│   ├── AcademicYearEntity.java
│   ├── SemesterEntity.java
│   ├── StudentEntity.java
│   ├── TeacherEntity.java
│   ├── ClassEntity.java
│   └── ...
├── repository/          # Spring Data repositories
├── service/             # Business logic
│   ├── impl/            # Service implementations
│   └── interfaces
├── exception/           # Custom exceptions
└── util/                # Utility classes
```

---

## 🧪 Testing

### Run Tests

```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report

# Run specific test class
./mvnw test -Dtest=StudentServiceTest
```

### API Testing with Postman

Import the Postman collection from:
```
postman/Academic-Year-Semester-API.postman_collection.json
```

**Collection includes:**
- Academic Years (8 endpoints)
- Semesters (8 endpoints)
- Complete flow examples (Create Academic Year → Create Semester → Create Class)

**Environment Variables:**
- `base_url`: `http://localhost:8081`
- `access_token`: JWT token from login endpoint
- `academic_year_id`: UUID from created academic year
- `semester_id`: UUID from created semester
- `teacher_id`: UUID from created teacher

**Note:** Currently only Academic Year and Semester APIs are in Postman collection. You can add other endpoints (Students, Teachers, Classes, Grades) as needed.

### Example API Tests

```bash
# 1. Login
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2. Get Academic Years
curl -X GET http://localhost:8081/api/v1/academic-years/all \
  -H "Authorization: Bearer YOUR_TOKEN"

# 3. Get Semesters
curl -X GET http://localhost:8081/api/v1/semesters/all \
  -H "Authorization: Bearer YOUR_TOKEN"

# 4. Create Class
curl -X POST http://localhost:8081/api/v1/classes \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "classCode": "CS101",
    "className": "Intro to CS",
    "teacherId": "teacher-uuid",
    "academicYearId": "year-uuid",
    "semesterId": "semester-uuid",
    "capacity": 50
  }'
```

---

## 📦 Deployment

### Production Build

```bash
# Build JAR
./mvnw clean package -DskipTests

# Run JAR
java -jar target/oauth2-keycloak-authentication-0.0.1-SNAPSHOT.jar
```

### Docker Build

```bash
# Build image
docker build -t student-management-api .

# Run container
docker run -d \
  -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/student_mgmt \
  -e SPRING_DATASOURCE_USERNAME=admin \
  -e SPRING_DATASOURCE_PASSWORD=admin123 \
  --name api \
  student-management-api
```

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | API server port | `8081` |
| `SPRING_DATASOURCE_URL` | Database URL | `jdbc:postgresql://localhost:5432/student_mgmt` |
| `SPRING_DATASOURCE_USERNAME` | Database user | `admin` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `admin123` |
| `KEYCLOAK_ISSUER_URI` | Keycloak issuer URI | `http://localhost:8080/realms/student-management` |

---

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👥 Contributors

- **Vu Quang Thanh** - Initial work - [qthanh04](https://github.com/qthanh04)

---

## 📧 Contact

For any questions or issues, please open an issue on [GitHub](https://github.com/qthanh04/oauth2-keycloak-authentication/issues).

---

**Last Updated:** January 22, 2026
