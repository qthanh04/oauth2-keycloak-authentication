package com.tool.oauth2keycloakauthentication.service;

import com.tool.oauth2keycloakauthentication.dto.request.SemesterRequest;
import com.tool.oauth2keycloakauthentication.dto.response.SemesterResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Semester operations
 */
public interface ISemesterService {

    /**
     * Create a new semester
     */
    SemesterResponse create(SemesterRequest request);

    /**
     * Update existing semester
     */
    SemesterResponse update(UUID id, SemesterRequest request);

    /**
     * Delete semester
     */
    void delete(UUID id);

    /**
     * Find semester by ID
     */
    SemesterResponse findById(UUID id);

    /**
     * Find all semesters with pagination
     */
    Page<SemesterResponse> findAll(UUID academicYearId, Pageable pageable);

    /**
     * Find all semesters (without pagination)
     */
    List<SemesterResponse> findAll();

    /**
     * Find current semester
     */
    SemesterResponse findCurrent();

    /**
     * Find semesters by academic year ID
     */
    List<SemesterResponse> findByAcademicYearId(UUID academicYearId);
}
