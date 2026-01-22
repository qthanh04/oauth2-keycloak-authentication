package com.tool.oauth2keycloakauthentication.service;

import com.tool.oauth2keycloakauthentication.dto.request.BulkGradeCreateRequest;
import com.tool.oauth2keycloakauthentication.dto.request.BulkGradeUpdateRequest;
import com.tool.oauth2keycloakauthentication.dto.request.GradeRequest;
import com.tool.oauth2keycloakauthentication.dto.response.BulkOperationResponse;
import com.tool.oauth2keycloakauthentication.dto.response.GradeResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Service interface for Grade operations
 */
public interface IGradeService {

    /**
     * Create a single grade
     */
    GradeResponse create(GradeRequest request);

    /**
     * Update existing grade
     */
    GradeResponse update(UUID id, GradeRequest request);

    /**
     * Delete grade
     */
    void delete(UUID id);

    /**
     * Find grades by student ID
     */
    List<GradeResponse> findByStudentId(UUID studentId);

    /**
     * Find grades by class ID
     */
    List<GradeResponse> findByClassId(UUID classId);

    /**
     * Find grades by assessment ID
     */
    List<GradeResponse> findByAssessmentId(UUID assessmentId);

    /**
     * Bulk create grades for a class
     */
    BulkOperationResponse bulkCreate(BulkGradeCreateRequest request);

    /**
     * Bulk update grades
     */
    BulkOperationResponse bulkUpdate(BulkGradeUpdateRequest request);

    /**
     * Calculate GPA for a student
     */
    BigDecimal calculateGPA(UUID studentId);
}
