package com.tool.oauth2keycloakauthentication.service;

import com.tool.oauth2keycloakauthentication.dto.request.TeacherRequest;
import com.tool.oauth2keycloakauthentication.dto.response.TeacherResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for Teacher operations
 */
public interface ITeacherService {

    /**
     * Create a new teacher
     */
    TeacherResponse create(TeacherRequest request);

    /**
     * Update existing teacher
     */
    TeacherResponse update(UUID id, TeacherRequest request);

    /**
     * Delete teacher
     */
    void delete(UUID id);

    /**
     * Find teacher by ID
     */
    TeacherResponse findById(UUID id);

    /**
     * Find all teachers with pagination and optional department filter
     */
    Page<TeacherResponse> findAll(String department, String search, Pageable pageable);

    /**
     * Find teachers by department
     */
    List<TeacherResponse> findByDepartment(String department);
}
