package com.tool.oauth2keycloakauthentication.service;

import com.tool.oauth2keycloakauthentication.dto.request.BulkEnrollRequest;
import com.tool.oauth2keycloakauthentication.dto.request.CreateClassRequest;
import com.tool.oauth2keycloakauthentication.dto.response.BulkOperationResponse;
import com.tool.oauth2keycloakauthentication.dto.response.ClassResponse;
import com.tool.oauth2keycloakauthentication.dto.response.StudentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Class operations
 */
public interface IClassService {

    /**
     * Create a new class
     */
    ClassResponse create(CreateClassRequest request);

    /**
     * Update existing class
     */
    ClassResponse update(UUID id, CreateClassRequest request);

    /**
     * Delete class
     */
    void delete(UUID id);

    /**
     * Find class by ID
     */
    ClassResponse findById(UUID id);

    /**
     * Find all classes with pagination
     */
    Page<ClassResponse> findAll(UUID academicYearId, UUID semesterId, Pageable pageable);

    /**
     * Get students in a class
     */
    List<StudentResponse> getStudentsInClass(UUID classId);

    /**
     * Bulk enroll students in a class
     */
    BulkOperationResponse bulkEnroll(UUID classId, BulkEnrollRequest request);

    /**
     * Remove student from class
     */
    void removeStudent(UUID classId, UUID studentId);

    /**
     * Find classes by student ID
     */
    List<ClassResponse> findByStudentId(UUID studentId);
}
