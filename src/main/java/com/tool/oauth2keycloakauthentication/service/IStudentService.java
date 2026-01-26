package com.tool.oauth2keycloakauthentication.service;

import com.tool.oauth2keycloakauthentication.dto.request.StudentRequest;
import com.tool.oauth2keycloakauthentication.dto.response.StudentResponse;
import com.tool.oauth2keycloakauthentication.entity.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Student operations
 */
public interface IStudentService {

    /**
     * Create a new student
     */
    StudentResponse create(StudentRequest request);

    /**
     * Update existing student (PATCH support - only non-null fields)
     */
    StudentResponse update(UUID id, StudentRequest request);

    /**
     * Soft delete student
     */
    void delete(UUID id);

    /**
     * Find student by ID
     */
    StudentResponse findById(UUID id);

    /**
     * Find student by Keycloak User ID (for current authenticated student)
     */
    StudentResponse findByKeycloakUserId(String keycloakUserId);

    /**
     * Find all students with pagination and filtering
     */
    Page<StudentResponse> findAll(String search, StudentStatus status, Pageable pageable);

    /**
     * Bulk import students from CSV/Excel file
     */
    List<StudentResponse> bulkImport(MultipartFile file);

    /**
     * Export students to CSV/Excel
     */
    /**
     * Export students to CSV/Excel
     */
    byte[] export(String search, StudentStatus status, String format);

    /**
     * Get classes enrolled by student
     */
    List<com.tool.oauth2keycloakauthentication.dto.response.ClassResponse> getEnrolledClasses(UUID studentId);
}
