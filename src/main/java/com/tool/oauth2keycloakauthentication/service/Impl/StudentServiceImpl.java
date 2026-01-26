package com.tool.oauth2keycloakauthentication.service.impl;

import com.tool.oauth2keycloakauthentication.dto.request.StudentRequest;
import com.tool.oauth2keycloakauthentication.dto.response.StudentResponse;
import com.tool.oauth2keycloakauthentication.entity.StudentEntity;
import com.tool.oauth2keycloakauthentication.entity.enums.StudentStatus;
import com.tool.oauth2keycloakauthentication.exception.DuplicateResourceException;
import com.tool.oauth2keycloakauthentication.exception.ResourceNotFoundException;
import com.tool.oauth2keycloakauthentication.repository.StudentRepository;
import com.tool.oauth2keycloakauthentication.service.IStudentService;
import com.tool.oauth2keycloakauthentication.service.KeycloakService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Student service implementation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentServiceImpl implements IStudentService {

    private final StudentRepository studentRepository;
    private final ModelMapper modelMapper;
    private final KeycloakService keycloakService;

    @Override
    @Transactional
    public StudentResponse create(StudentRequest request) {
        log.info("[StudentServiceImpl.create] Creating student with code: {}", request.getStudentCode());

        // Check duplicate student code
        if (studentRepository.existsByStudentCodeAndDeletedAtIsNull(request.getStudentCode())) {
            log.error("[StudentServiceImpl.create] Duplicate student code: {}", request.getStudentCode());
            throw new DuplicateResourceException("Student", "studentCode", request.getStudentCode());
        }

        // Check duplicate email
        if (studentRepository.existsByEmailAndDeletedAtIsNull(request.getEmail())) {
            log.error("[StudentServiceImpl.create] Duplicate email: {}", request.getEmail());
            throw new DuplicateResourceException("Student", "email", request.getEmail());
        }

        StudentEntity entity = modelMapper.map(request, StudentEntity.class);
        entity.setStatus(StudentStatus.ACTIVE);

        // Create Keycloak user if requested (default is true)
        Boolean createLoginAccount = request.getCreateLoginAccount();
        if (createLoginAccount != null && createLoginAccount) {
            log.info("[StudentServiceImpl.create] Creating Keycloak login account for student: {}",
                    request.getStudentCode());

            KeycloakService.KeycloakUserCreationResult keycloakResult = keycloakService.createStudentUser(
                    request.getStudentCode(),
                    request.getEmail(),
                    request.getFirstName(),
                    request.getLastName(),
                    null // Auto-generate password
            );

            if (keycloakResult.isSuccess()) {
                entity.setKeycloakUserId(keycloakResult.getKeycloakUserId());
                entity.setKeycloakUsername(keycloakResult.getUsername());
                entity.setHasLoginAccount(true);
                log.info("[StudentServiceImpl.create] Keycloak user created successfully. Username: {}, Password: {}",
                        keycloakResult.getUsername(), keycloakResult.getGeneratedPassword());
            } else {
                log.warn("[StudentServiceImpl.create] Failed to create Keycloak user: {}",
                        keycloakResult.getErrorMessage());
                // Continue creating student even if Keycloak fails
                entity.setHasLoginAccount(false);
            }
        } else {
            entity.setHasLoginAccount(false);
        }

        StudentEntity saved = studentRepository.save(entity);
        log.info("[StudentServiceImpl.create] Student created successfully with ID: {}", saved.getId());

        StudentResponse response = modelMapper.map(saved, StudentResponse.class);
        response.setFullName(saved.getFullName());
        return response;
    }

    @Override
    @Transactional
    public StudentResponse update(UUID id, StudentRequest request) {
        log.info("[StudentServiceImpl.update] Updating student ID: {}", id);

        StudentEntity existing = studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[StudentServiceImpl.update] Student not found: {}", id);
                    return new ResourceNotFoundException("Student", "id", id);
                });

        // PATCH support - only update non-null fields
        if (request.getStudentCode() != null && !request.getStudentCode().equals(existing.getStudentCode())) {
            if (studentRepository.existsByStudentCodeAndDeletedAtIsNull(request.getStudentCode())) {
                throw new DuplicateResourceException("Student", "studentCode", request.getStudentCode());
            }
            existing.setStudentCode(request.getStudentCode());
        }

        if (request.getEmail() != null && !request.getEmail().equals(existing.getEmail())) {
            if (studentRepository.existsByEmailAndDeletedAtIsNull(request.getEmail())) {
                throw new DuplicateResourceException("Student", "email", request.getEmail());
            }
            existing.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null)
            existing.setFirstName(request.getFirstName());
        if (request.getLastName() != null)
            existing.setLastName(request.getLastName());
        if (request.getPhone() != null)
            existing.setPhone(request.getPhone());
        if (request.getDateOfBirth() != null)
            existing.setDateOfBirth(request.getDateOfBirth());
        if (request.getGender() != null)
            existing.setGender(request.getGender());
        if (request.getAddress() != null)
            existing.setAddress(request.getAddress());
        if (request.getPhotoUrl() != null)
            existing.setPhotoUrl(request.getPhotoUrl());
        if (request.getEnrollmentDate() != null)
            existing.setEnrollmentDate(request.getEnrollmentDate());

        StudentEntity updated = studentRepository.save(existing);
        log.info("[StudentServiceImpl.update] Student updated successfully: {}", id);

        StudentResponse response = modelMapper.map(updated, StudentResponse.class);
        response.setFullName(updated.getFullName());
        return response;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("[StudentServiceImpl.delete] Soft deleting student ID: {}", id);

        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[StudentServiceImpl.delete] Student not found: {}", id);
                    return new ResourceNotFoundException("Student", "id", id);
                });

        student.softDelete();
        studentRepository.save(student);

        log.info("[StudentServiceImpl.delete] Student soft deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse findById(UUID id) {
        log.info("[StudentServiceImpl.findById] Finding student: {}", id);

        StudentEntity student = studentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[StudentServiceImpl.findById] Student not found: {}", id);
                    return new ResourceNotFoundException("Student", "id", id);
                });

        if (student.isDeleted()) {
            log.error("[StudentServiceImpl.findById] Student is deleted: {}", id);
            throw new ResourceNotFoundException("Student", "id", id);
        }

        StudentResponse response = modelMapper.map(student, StudentResponse.class);
        response.setFullName(student.getFullName());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> findAll(String search, StudentStatus status, Pageable pageable) {
        log.info("[StudentServiceImpl.findAll] Searching students - search: {}, status: {}, page: {}",
                search, status, pageable.getPageNumber());

        Specification<StudentEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Filter out deleted
            predicates.add(cb.isNull(root.get("deletedAt")));

            // Search by name or email
            if (search != null && !search.isBlank()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate firstNameMatch = cb.like(cb.lower(root.get("firstName")), searchPattern);
                Predicate lastNameMatch = cb.like(cb.lower(root.get("lastName")), searchPattern);
                Predicate emailMatch = cb.like(cb.lower(root.get("email")), searchPattern);
                Predicate codeMatch = cb.like(cb.lower(root.get("studentCode")), searchPattern);

                predicates.add(cb.or(firstNameMatch, lastNameMatch, emailMatch, codeMatch));
            }

            // Filter by status
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<StudentEntity> page = studentRepository.findAll(spec, pageable);
        log.info("[StudentServiceImpl.findAll] Found {} students", page.getTotalElements());

        return page.map(entity -> {
            StudentResponse response = modelMapper.map(entity, StudentResponse.class);
            response.setFullName(entity.getFullName());
            return response;
        });
    }

    @Override
    @Transactional
    public List<StudentResponse> bulkImport(MultipartFile file) {
        log.info("[StudentServiceImpl.bulkImport] Importing students from file: {}", file.getOriginalFilename());

        // TODO: Implement CSV/Excel parsing logic
        throw new UnsupportedOperationException("Bulk import not yet implemented");
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] export(String search, StudentStatus status, String format) {
        log.info("[StudentServiceImpl.export] Exporting students - format: {}", format);

        // TODO: Implement CSV/Excel export logic
        throw new UnsupportedOperationException("Export not yet implemented");
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse findByKeycloakUserId(String keycloakUserId) {
        log.info("[StudentServiceImpl.findByKeycloakUserId] Finding student by Keycloak user ID: {}", keycloakUserId);

        StudentEntity student = studentRepository.findByKeycloakUserIdAndDeletedAtIsNull(keycloakUserId)
                .orElseThrow(() -> {
                    log.error("[StudentServiceImpl.findByKeycloakUserId] Student not found with Keycloak ID: {}",
                            keycloakUserId);
                    return new ResourceNotFoundException("Student", "keycloakUserId", keycloakUserId);
                });

        StudentResponse response = modelMapper.map(student, StudentResponse.class);
        response.setFullName(student.getFullName());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.tool.oauth2keycloakauthentication.dto.response.ClassResponse> getEnrolledClasses(UUID studentId) {
        log.info("[StudentServiceImpl.getEnrolledClasses] Getting classes for student: {}", studentId);

        StudentEntity student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", studentId));

        return student.getStudentClasses().stream()
                .filter(sc -> sc.getDeletedAt() == null && sc.getClassEntity().getDeletedAt() == null)
                .map(sc -> modelMapper.map(sc.getClassEntity(),
                        com.tool.oauth2keycloakauthentication.dto.response.ClassResponse.class))
                .toList();
    }
}
