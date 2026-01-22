package com.tool.oauth2keycloakauthentication.service.impl;

import com.tool.oauth2keycloakauthentication.dto.request.AcademicYearRequest;
import com.tool.oauth2keycloakauthentication.dto.response.AcademicYearResponse;
import com.tool.oauth2keycloakauthentication.entity.AcademicYearEntity;
import com.tool.oauth2keycloakauthentication.exception.DuplicateResourceException;
import com.tool.oauth2keycloakauthentication.exception.ResourceNotFoundException;
import com.tool.oauth2keycloakauthentication.exception.ValidationException;
import com.tool.oauth2keycloakauthentication.repository.AcademicYearRepository;
import com.tool.oauth2keycloakauthentication.service.IAcademicYearService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * AcademicYear service implementation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AcademicYearServiceImpl implements IAcademicYearService {

    private final AcademicYearRepository academicYearRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public AcademicYearResponse create(AcademicYearRequest request) {
        log.info("[AcademicYearServiceImpl.create] Creating academic year: {}", request.getYear());

        // Validate date range
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ValidationException("End date must be after start date");
        }

        // Check duplicate year
        if (academicYearRepository.findByYearAndDeletedAtIsNull(request.getYear()).isPresent()) {
            log.error("[AcademicYearServiceImpl.create] Duplicate academic year: {}", request.getYear());
            throw new DuplicateResourceException("AcademicYear", "year", request.getYear());
        }

        AcademicYearEntity entity = modelMapper.map(request, AcademicYearEntity.class);

        // If setting as current, unset other current academic years
        if (Boolean.TRUE.equals(request.getIsCurrent())) {
            unsetCurrentAcademicYear();
            entity.setIsCurrent(true);
        } else {
            entity.setIsCurrent(false);
        }

        AcademicYearEntity saved = academicYearRepository.save(entity);

        log.info("[AcademicYearServiceImpl.create] Academic year created successfully with ID: {}", saved.getId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public AcademicYearResponse update(UUID id, AcademicYearRequest request) {
        log.info("[AcademicYearServiceImpl.update] Updating academic year ID: {}", id);

        AcademicYearEntity existing = academicYearRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[AcademicYearServiceImpl.update] Academic year not found: {}", id);
                    return new ResourceNotFoundException("AcademicYear", "id", id);
                });

        if (existing.isDeleted()) {
            throw new ResourceNotFoundException("AcademicYear", "id", id);
        }

        // Validate date range if both dates provided
        if (request.getStartDate() != null && request.getEndDate() != null) {
            if (request.getEndDate().isBefore(request.getStartDate())) {
                throw new ValidationException("End date must be after start date");
            }
        }

        // Check duplicate year if changed
        if (request.getYear() != null && !request.getYear().equals(existing.getYear())) {
            if (academicYearRepository.findByYearAndDeletedAtIsNull(request.getYear()).isPresent()) {
                throw new DuplicateResourceException("AcademicYear", "year", request.getYear());
            }
        }

        // PATCH support - only update non-null fields
        if (request.getYear() != null)
            existing.setYear(request.getYear());
        if (request.getName() != null)
            existing.setName(request.getName());
        if (request.getStartDate() != null)
            existing.setStartDate(request.getStartDate());
        if (request.getEndDate() != null)
            existing.setEndDate(request.getEndDate());
        if (request.getIsCurrent() != null) {
            if (Boolean.TRUE.equals(request.getIsCurrent())) {
                unsetCurrentAcademicYear();
                existing.setIsCurrent(true);
            } else {
                existing.setIsCurrent(false);
            }
        }

        AcademicYearEntity updated = academicYearRepository.save(existing);
        log.info("[AcademicYearServiceImpl.update] Academic year updated successfully: {}", id);

        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("[AcademicYearServiceImpl.delete] Deleting academic year ID: {}", id);

        AcademicYearEntity academicYear = academicYearRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[AcademicYearServiceImpl.delete] Academic year not found: {}", id);
                    return new ResourceNotFoundException("AcademicYear", "id", id);
                });

        academicYear.softDelete();
        academicYearRepository.save(academicYear);

        log.info("[AcademicYearServiceImpl.delete] Academic year deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public AcademicYearResponse findById(UUID id) {
        log.info("[AcademicYearServiceImpl.findById] Finding academic year: {}", id);

        AcademicYearEntity academicYear = academicYearRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[AcademicYearServiceImpl.findById] Academic year not found: {}", id);
                    return new ResourceNotFoundException("AcademicYear", "id", id);
                });

        if (academicYear.isDeleted()) {
            throw new ResourceNotFoundException("AcademicYear", "id", id);
        }

        return mapToResponse(academicYear);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcademicYearResponse> findAll(Pageable pageable) {
        log.info("[AcademicYearServiceImpl.findAll] Finding all academic years with pagination");

        Page<AcademicYearEntity> page = academicYearRepository.findAll(pageable);

        log.info("[AcademicYearServiceImpl.findAll] Found {} academic years", page.getTotalElements());

        return page.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AcademicYearResponse> findAll() {
        log.info("[AcademicYearServiceImpl.findAll] Finding all academic years");

        List<AcademicYearEntity> academicYears = academicYearRepository.findByDeletedAtIsNullOrderByYearDesc();

        log.info("[AcademicYearServiceImpl.findAll] Found {} academic years", academicYears.size());

        return academicYears.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AcademicYearResponse findCurrent() {
        log.info("[AcademicYearServiceImpl.findCurrent] Finding current academic year");

        AcademicYearEntity academicYear = academicYearRepository.findCurrent()
                .orElseThrow(() -> {
                    log.error("[AcademicYearServiceImpl.findCurrent] No current academic year found");
                    return new ResourceNotFoundException("No current academic year is set");
                });

        return mapToResponse(academicYear);
    }

    @Override
    @Transactional(readOnly = true)
    public AcademicYearResponse findByYear(Integer year) {
        log.info("[AcademicYearServiceImpl.findByYear] Finding academic year by year: {}", year);

        AcademicYearEntity academicYear = academicYearRepository.findByYearAndDeletedAtIsNull(year)
                .orElseThrow(() -> {
                    log.error("[AcademicYearServiceImpl.findByYear] Academic year not found for year: {}", year);
                    return new ResourceNotFoundException("AcademicYear", "year", year);
                });

        return mapToResponse(academicYear);
    }

    /**
     * Unset current academic year (set all isCurrent to false)
     */
    private void unsetCurrentAcademicYear() {
        academicYearRepository.findCurrent().ifPresent(current -> {
            current.setIsCurrent(false);
            academicYearRepository.save(current);
        });
    }

    /**
     * Map AcademicYearEntity to AcademicYearResponse
     */
    private AcademicYearResponse mapToResponse(AcademicYearEntity entity) {
        AcademicYearResponse response = modelMapper.map(entity, AcademicYearResponse.class);
        response.setCurrent(entity.getIsCurrent());
        return response;
    }
}
