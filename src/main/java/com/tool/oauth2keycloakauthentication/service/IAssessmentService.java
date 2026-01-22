package com.tool.oauth2keycloakauthentication.service;

import com.tool.oauth2keycloakauthentication.dto.request.CreateAssessmentRequest;
import com.tool.oauth2keycloakauthentication.dto.request.UpdateAssessmentRequest;
import com.tool.oauth2keycloakauthentication.dto.response.AssessmentResponse;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Assessment operations
 */
public interface IAssessmentService {

    /**
     * Create a new assessment
     */
    AssessmentResponse create(CreateAssessmentRequest request);

    /**
     * Update existing assessment
     */
    AssessmentResponse update(UUID id, UpdateAssessmentRequest request);

    /**
     * Delete assessment
     */
    void delete(UUID id);

    /**
     * Find assessment by ID
     */
    AssessmentResponse findById(UUID id);

    /**
     * Find all assessments for a class
     */
    List<AssessmentResponse> findByClassId(UUID classId);

    /**
     * Publish assessment (make it visible to students)
     */
    AssessmentResponse publish(UUID id);

    /**
     * Validate that total weight for a class equals 1.0
     */
    void validateWeights(UUID classId);
}
