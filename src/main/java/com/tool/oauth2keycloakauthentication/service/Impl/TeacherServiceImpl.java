package com.tool.oauth2keycloakauthentication.service.impl;

import com.tool.oauth2keycloakauthentication.dto.request.TeacherRequest;
import com.tool.oauth2keycloakauthentication.dto.response.TeacherResponse;
import com.tool.oauth2keycloakauthentication.entity.TeacherEntity;
import com.tool.oauth2keycloakauthentication.exception.DuplicateResourceException;
import com.tool.oauth2keycloakauthentication.exception.ResourceNotFoundException;
import com.tool.oauth2keycloakauthentication.repository.TeacherRepository;
import com.tool.oauth2keycloakauthentication.service.ITeacherService;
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

/**
 * Teacher service implementation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TeacherServiceImpl implements ITeacherService {

    private final TeacherRepository teacherRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public TeacherResponse create(TeacherRequest request) {
        log.info("[TeacherServiceImpl.create] Creating teacher: {}", request.getTeacherCode());

        // Check duplicate teacher code
        if (teacherRepository.existsByTeacherCodeAndDeletedAtIsNull(request.getTeacherCode())) {
            log.error("[TeacherServiceImpl.create] Duplicate teacher code: {}", request.getTeacherCode());
            throw new DuplicateResourceException("Teacher", "teacherCode", request.getTeacherCode());
        }

        // Check duplicate email
        if (teacherRepository.existsByEmailAndDeletedAtIsNull(request.getEmail())) {
            log.error("[TeacherServiceImpl.create] Duplicate teacher email: {}", request.getEmail());
            throw new DuplicateResourceException("Teacher", "email", request.getEmail());
        }

        TeacherEntity entity = modelMapper.map(request, TeacherEntity.class);
        // Map phoneNumber to phone
        entity.setPhone(request.getPhoneNumber());

        TeacherEntity saved = teacherRepository.save(entity);

        log.info("[TeacherServiceImpl.create] Teacher created successfully with ID: {}", saved.getId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public TeacherResponse update(UUID id, TeacherRequest request) {
        log.info("[TeacherServiceImpl.update] Updating teacher ID: {}", id);

        TeacherEntity existing = teacherRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[TeacherServiceImpl.update] Teacher not found: {}", id);
                    return new ResourceNotFoundException("Teacher", "id", id);
                });

        // Check duplicate teacher code if changed
        if (request.getTeacherCode() != null && !request.getTeacherCode().equals(existing.getTeacherCode())) {
            if (teacherRepository.existsByTeacherCodeAndDeletedAtIsNull(request.getTeacherCode())) {
                throw new DuplicateResourceException("Teacher", "teacherCode", request.getTeacherCode());
            }
        }

        // Check duplicate email if changed
        if (request.getEmail() != null && !request.getEmail().equals(existing.getEmail())) {
            if (teacherRepository.existsByEmailAndDeletedAtIsNull(request.getEmail())) {
                throw new DuplicateResourceException("Teacher", "email", request.getEmail());
            }
        }

        // PATCH support - only update non-null fields
        if (request.getTeacherCode() != null)
            existing.setTeacherCode(request.getTeacherCode());
        if (request.getFirstName() != null)
            existing.setFirstName(request.getFirstName());
        if (request.getLastName() != null)
            existing.setLastName(request.getLastName());
        if (request.getEmail() != null)
            existing.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null)
            existing.setPhone(request.getPhoneNumber());
        if (request.getDepartment() != null)
            existing.setDepartment(request.getDepartment());

        TeacherEntity updated = teacherRepository.save(existing);
        log.info("[TeacherServiceImpl.update] Teacher updated successfully: {}", id);

        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("[TeacherServiceImpl.delete] Deleting teacher ID: {}", id);

        TeacherEntity teacher = teacherRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[TeacherServiceImpl.delete] Teacher not found: {}", id);
                    return new ResourceNotFoundException("Teacher", "id", id);
                });

        teacher.softDelete();
        teacherRepository.save(teacher);

        log.info("[TeacherServiceImpl.delete] Teacher deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherResponse findById(UUID id) {
        log.info("[TeacherServiceImpl.findById] Finding teacher: {}", id);

        TeacherEntity teacher = teacherRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[TeacherServiceImpl.findById] Teacher not found: {}", id);
                    return new ResourceNotFoundException("Teacher", "id", id);
                });

        if (teacher.isDeleted()) {
            throw new ResourceNotFoundException("Teacher", "id", id);
        }

        return mapToResponse(teacher);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TeacherResponse> findAll(String department, String search, Pageable pageable) {
        log.info("[TeacherServiceImpl.findAll] Finding teachers - department: {}, search: {}",
                department, search);

        // Build specification dynamically
        Specification<TeacherEntity> spec = (root, query, cb) -> cb.isNull(root.get("deletedAt"));

        // Add department filter
        if (department != null && !department.isEmpty()) {
            Specification<TeacherEntity> deptSpec = (root, query, cb) -> cb.equal(root.get("department"), department);
            spec = spec.and(deptSpec);
        }

        // Add search filter (search in firstName, lastName, email, teacherCode)
        if (search != null && !search.isEmpty()) {
            String searchPattern = "%" + search.toLowerCase() + "%";
            Specification<TeacherEntity> searchSpec = (root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("firstName")), searchPattern),
                    cb.like(cb.lower(root.get("lastName")), searchPattern),
                    cb.like(cb.lower(root.get("email")), searchPattern),
                    cb.like(cb.lower(root.get("teacherCode")), searchPattern));
            spec = spec.and(searchSpec);
        }

        Page<TeacherEntity> page = teacherRepository.findAll(spec, pageable);

        log.info("[TeacherServiceImpl.findAll] Found {} teachers", page.getTotalElements());

        return page.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherResponse> findByDepartment(String department) {
        log.info("[TeacherServiceImpl.findByDepartment] Finding teachers for department: {}", department);

        List<TeacherEntity> teachers = teacherRepository.findByDepartmentAndDeletedAtIsNull(department);

        log.info("[TeacherServiceImpl.findByDepartment] Found {} teachers", teachers.size());

        return teachers.stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Map TeacherEntity to TeacherResponse
     */
    private TeacherResponse mapToResponse(TeacherEntity entity) {
        TeacherResponse response = modelMapper.map(entity, TeacherResponse.class);
        response.setFullName(entity.getFullName());
        return response;
    }
}
