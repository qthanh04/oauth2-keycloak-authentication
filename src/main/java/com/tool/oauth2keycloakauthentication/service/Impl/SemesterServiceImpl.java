package com.tool.oauth2keycloakauthentication.service.impl;

import com.tool.oauth2keycloakauthentication.dto.request.SemesterRequest;
import com.tool.oauth2keycloakauthentication.dto.response.SemesterResponse;
import com.tool.oauth2keycloakauthentication.entity.AcademicYearEntity;
import com.tool.oauth2keycloakauthentication.entity.SemesterEntity;
import com.tool.oauth2keycloakauthentication.exception.ResourceNotFoundException;
import com.tool.oauth2keycloakauthentication.exception.ValidationException;
import com.tool.oauth2keycloakauthentication.repository.AcademicYearRepository;
import com.tool.oauth2keycloakauthentication.repository.SemesterRepository;
import com.tool.oauth2keycloakauthentication.service.ISemesterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Semester service implementation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SemesterServiceImpl implements ISemesterService {

    private final SemesterRepository semesterRepository;
    private final AcademicYearRepository academicYearRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public SemesterResponse create(SemesterRequest request) {
        log.info("[SemesterServiceImpl.create] Creating semester: {}", request.getName());

        // Validate date range
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ValidationException("End date must be after start date");
        }

        // Verify academic year exists
        AcademicYearEntity academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> {
                    log.error("[SemesterServiceImpl.create] Academic year not found: {}", request.getAcademicYearId());
                    return new ResourceNotFoundException("AcademicYear", "id", request.getAcademicYearId());
                });

        if (academicYear.isDeleted()) {
            throw new ResourceNotFoundException("AcademicYear", "id", request.getAcademicYearId());
        }

        // Manual mapping to avoid ModelMapper conflicts
        SemesterEntity entity = new SemesterEntity();
        entity.setAcademicYear(academicYear);
        entity.setSemesterNumber(request.getSemesterNumber());
        entity.setName(request.getName());
        entity.setStartDate(request.getStartDate());
        entity.setEndDate(request.getEndDate());

        // If setting as current, unset other current semesters
        if (Boolean.TRUE.equals(request.getIsCurrent())) {
            unsetCurrentSemester();
            entity.setIsCurrent(true);
        } else {
            entity.setIsCurrent(false);
        }

        SemesterEntity saved = semesterRepository.save(entity);

        log.info("[SemesterServiceImpl.create] Semester created successfully with ID: {}", saved.getId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public SemesterResponse update(UUID id, SemesterRequest request) {
        log.info("[SemesterServiceImpl.update] Updating semester ID: {}", id);

        SemesterEntity existing = semesterRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[SemesterServiceImpl.update] Semester not found: {}", id);
                    return new ResourceNotFoundException("Semester", "id", id);
                });

        if (existing.isDeleted()) {
            throw new ResourceNotFoundException("Semester", "id", id);
        }

        // Validate date range if both dates provided
        if (request.getStartDate() != null && request.getEndDate() != null) {
            if (request.getEndDate().isBefore(request.getStartDate())) {
                throw new ValidationException("End date must be after start date");
            }
        }

        // PATCH support - only update non-null fields
        if (request.getAcademicYearId() != null) {
            AcademicYearEntity academicYear = academicYearRepository.findById(request.getAcademicYearId())
                    .orElseThrow(() -> new ResourceNotFoundException("AcademicYear", "id", request.getAcademicYearId()));
            if (academicYear.isDeleted()) {
                throw new ResourceNotFoundException("AcademicYear", "id", request.getAcademicYearId());
            }
            existing.setAcademicYear(academicYear);
        }
        if (request.getSemesterNumber() != null)
            existing.setSemesterNumber(request.getSemesterNumber());
        if (request.getName() != null)
            existing.setName(request.getName());
        if (request.getStartDate() != null)
            existing.setStartDate(request.getStartDate());
        if (request.getEndDate() != null)
            existing.setEndDate(request.getEndDate());
        if (request.getIsCurrent() != null) {
            if (Boolean.TRUE.equals(request.getIsCurrent())) {
                unsetCurrentSemester();
                existing.setIsCurrent(true);
            } else {
                existing.setIsCurrent(false);
            }
        }

        SemesterEntity updated = semesterRepository.save(existing);
        log.info("[SemesterServiceImpl.update] Semester updated successfully: {}", id);

        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("[SemesterServiceImpl.delete] Deleting semester ID: {}", id);

        SemesterEntity semester = semesterRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[SemesterServiceImpl.delete] Semester not found: {}", id);
                    return new ResourceNotFoundException("Semester", "id", id);
                });

        semester.softDelete();
        semesterRepository.save(semester);

        log.info("[SemesterServiceImpl.delete] Semester deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public SemesterResponse findById(UUID id) {
        log.info("[SemesterServiceImpl.findById] Finding semester: {}", id);

        SemesterEntity semester = semesterRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[SemesterServiceImpl.findById] Semester not found: {}", id);
                    return new ResourceNotFoundException("Semester", "id", id);
                });

        if (semester.isDeleted()) {
            throw new ResourceNotFoundException("Semester", "id", id);
        }

        return mapToResponse(semester);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SemesterResponse> findAll(UUID academicYearId, Pageable pageable) {
        log.info("[SemesterServiceImpl.findAll] Finding semesters with pagination - academicYearId: {}", academicYearId);

        // Build specification dynamically
        Specification<SemesterEntity> spec = (root, query, cb) -> cb.isNull(root.get("deletedAt"));

        // Add academic year filter
        if (academicYearId != null) {
            Specification<SemesterEntity> academicYearSpec = (root, query, cb) -> 
                cb.equal(root.get("academicYear").get("id"), academicYearId);
            spec = spec.and(academicYearSpec);
        }

        Page<SemesterEntity> page = semesterRepository.findAll(spec, pageable);

        log.info("[SemesterServiceImpl.findAll] Found {} semesters", page.getTotalElements());

        return page.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SemesterResponse> findAll() {
        log.info("[SemesterServiceImpl.findAll] Finding all semesters");

        List<SemesterEntity> semesters = semesterRepository.findByDeletedAtIsNullOrderByCreatedAtDesc();

        log.info("[SemesterServiceImpl.findAll] Found {} semesters", semesters.size());

        return semesters.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SemesterResponse findCurrent() {
        log.info("[SemesterServiceImpl.findCurrent] Finding current semester");

        SemesterEntity semester = semesterRepository.findCurrent()
                .orElseThrow(() -> {
                    log.error("[SemesterServiceImpl.findCurrent] No current semester found");
                    return new ResourceNotFoundException("No current semester is set");
                });

        return mapToResponse(semester);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SemesterResponse> findByAcademicYearId(UUID academicYearId) {
        log.info("[SemesterServiceImpl.findByAcademicYearId] Finding semesters for academic year: {}", academicYearId);

        List<SemesterEntity> semesters = semesterRepository.findByAcademicYearId(academicYearId);

        log.info("[SemesterServiceImpl.findByAcademicYearId] Found {} semesters", semesters.size());

        return semesters.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Unset current semester (set all isCurrent to false)
     */
    private void unsetCurrentSemester() {
        semesterRepository.findCurrent().ifPresent(current -> {
            current.setIsCurrent(false);
            semesterRepository.save(current);
        });
    }

    /**
     * Map SemesterEntity to SemesterResponse
     */
    private SemesterResponse mapToResponse(SemesterEntity entity) {
        SemesterResponse response = modelMapper.map(entity, SemesterResponse.class);
        response.setAcademicYearId(entity.getAcademicYear().getId());
        response.setAcademicYearName(entity.getAcademicYear().getName());
        response.setCurrent(entity.getIsCurrent());
        return response;
    }
}
