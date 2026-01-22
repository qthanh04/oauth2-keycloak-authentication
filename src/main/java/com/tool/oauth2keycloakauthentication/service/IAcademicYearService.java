package com.tool.oauth2keycloakauthentication.service;

import com.tool.oauth2keycloakauthentication.dto.request.AcademicYearRequest;
import com.tool.oauth2keycloakauthentication.dto.response.AcademicYearResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for AcademicYear operations
 */
public interface IAcademicYearService {

    /**
     * Create a new academic year
     */
    AcademicYearResponse create(AcademicYearRequest request);

    /**
     * Update existing academic year
     */
    AcademicYearResponse update(UUID id, AcademicYearRequest request);

    /**
     * Delete academic year
     */
    void delete(UUID id);

    /**
     * Find academic year by ID
     */
    AcademicYearResponse findById(UUID id);

    /**
     * Find all academic years with pagination
     */
    Page<AcademicYearResponse> findAll(Pageable pageable);

    /**
     * Find all academic years (without pagination)
     */
    List<AcademicYearResponse> findAll();

    /**
     * Find current academic year
     */
    AcademicYearResponse findCurrent();

    /**
     * Find academic year by year
     */
    AcademicYearResponse findByYear(Integer year);
}
