package com.tool.oauth2keycloakauthentication.service.impl;

import com.tool.oauth2keycloakauthentication.dto.request.BulkGradeCreateRequest;
import com.tool.oauth2keycloakauthentication.dto.request.BulkGradeUpdateRequest;
import com.tool.oauth2keycloakauthentication.dto.request.GradeRequest;
import com.tool.oauth2keycloakauthentication.dto.response.BulkOperationResponse;
import com.tool.oauth2keycloakauthentication.dto.response.GradeResponse;
import com.tool.oauth2keycloakauthentication.entity.AssessmentEntity;
import com.tool.oauth2keycloakauthentication.entity.GradeEntity;
import com.tool.oauth2keycloakauthentication.entity.StudentEntity;
import com.tool.oauth2keycloakauthentication.exception.DuplicateResourceException;
import com.tool.oauth2keycloakauthentication.exception.ResourceNotFoundException;
import com.tool.oauth2keycloakauthentication.exception.ValidationException;
import com.tool.oauth2keycloakauthentication.repository.AssessmentRepository;
import com.tool.oauth2keycloakauthentication.repository.GradeRepository;
import com.tool.oauth2keycloakauthentication.repository.StudentRepository;
import com.tool.oauth2keycloakauthentication.service.IGradeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Grade service implementation with bulk operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GradeServiceImpl implements IGradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final AssessmentRepository assessmentRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public GradeResponse create(GradeRequest request) {
        log.info("[GradeServiceImpl.create] Creating grade for student: {} and assessment: {}",
                request.getStudentId(), request.getAssessmentId());

        // Validate student exists
        StudentEntity student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> {
                    log.error("[GradeServiceImpl.create] Student not found: {}", request.getStudentId());
                    return new ResourceNotFoundException("Student", "id", request.getStudentId());
                });

        // Validate assessment exists
        AssessmentEntity assessment = assessmentRepository.findById(request.getAssessmentId())
                .orElseThrow(() -> {
                    log.error("[GradeServiceImpl.create] Assessment not found: {}", request.getAssessmentId());
                    return new ResourceNotFoundException("Assessment", "id", request.getAssessmentId());
                });

        // Check for duplicate grade
        if (gradeRepository.existsByStudent_IdAndAssessment_IdAndDeletedAtIsNull(
                request.getStudentId(), request.getAssessmentId())) {
            log.error("[GradeServiceImpl.create] Grade already exists for student: {} and assessment: {}",
                    request.getStudentId(), request.getAssessmentId());
            throw new DuplicateResourceException("Grade already exists for this student and assessment");
        }

        // Validate score doesn't exceed max score
        if (request.getScore().compareTo(assessment.getMaxScore()) > 0) {
            throw new ValidationException(
                    String.format("Score %.2f exceeds maximum score %.2f",
                            request.getScore(), assessment.getMaxScore()));
        }

        GradeEntity entity = new GradeEntity();
        entity.setStudent(student);
        entity.setAssessment(assessment);
        entity.setScore(request.getScore());
        entity.setNotes(request.getNotes());
        entity.setGradedAt(
                request.getGradedDate() != null ? request.getGradedDate().atStartOfDay() : LocalDateTime.now());

        GradeEntity saved = gradeRepository.save(entity);
        log.info("[GradeServiceImpl.create] Grade created successfully with ID: {}", saved.getId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public GradeResponse update(UUID id, GradeRequest request) {
        log.info("[GradeServiceImpl.update] Updating grade ID: {}", id);

        GradeEntity existing = gradeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[GradeServiceImpl.update] Grade not found: {}", id);
                    return new ResourceNotFoundException("Grade", "id", id);
                });

        // Validate new score doesn't exceed max score
        if (request.getScore() != null &&
                request.getScore().compareTo(existing.getAssessment().getMaxScore()) > 0) {
            throw new ValidationException(
                    String.format("Score %.2f exceeds maximum score %.2f",
                            request.getScore(), existing.getAssessment().getMaxScore()));
        }

        if (request.getScore() != null)
            existing.setScore(request.getScore());
        if (request.getNotes() != null)
            existing.setNotes(request.getNotes());
        if (request.getGradedDate() != null) {
            existing.setGradedAt(request.getGradedDate().atStartOfDay());
        }

        GradeEntity updated = gradeRepository.save(existing);
        log.info("[GradeServiceImpl.update] Grade updated successfully: {}", id);

        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("[GradeServiceImpl.delete] Deleting grade ID: {}", id);

        GradeEntity grade = gradeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[GradeServiceImpl.delete] Grade not found: {}", id);
                    return new ResourceNotFoundException("Grade", "id", id);
                });

        grade.softDelete();
        gradeRepository.save(grade);

        log.info("[GradeServiceImpl.delete] Grade deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeResponse> findByStudentId(UUID studentId) {
        log.info("[GradeServiceImpl.findByStudentId] Finding grades for student: {}", studentId);

        // Using JOIN FETCH query to prevent N+1
        List<GradeEntity> grades = gradeRepository.findByStudentIdWithDetails(studentId);

        log.info("[GradeServiceImpl.findByStudentId] Found {} grades", grades.size());

        return grades.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeResponse> findByClassId(UUID classId) {
        log.info("[GradeServiceImpl.findByClassId] Finding grades for class: {}", classId);

        // Using JOIN FETCH query to prevent N+1
        List<GradeEntity> grades = gradeRepository.findByClassIdWithDetails(classId);

        log.info("[GradeServiceImpl.findByClassId] Found {} grades", grades.size());

        return grades.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeResponse> findByAssessmentId(UUID assessmentId) {
        log.info("[GradeServiceImpl.findByAssessmentId] Finding grades for assessment: {}", assessmentId);

        List<GradeEntity> grades = gradeRepository.findByAssessmentIdWithDetails(assessmentId);

        log.info("[GradeServiceImpl.findByAssessmentId] Found {} grades", grades.size());

        return grades.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public BulkOperationResponse bulkCreate(BulkGradeCreateRequest request) {
        log.info("[GradeServiceImpl.bulkCreate] Creating {} grades for assessment: {}",
                request.getGrades().size(), request.getAssessmentId());

        // Validate assessment exists
        AssessmentEntity assessment = assessmentRepository.findById(request.getAssessmentId())
                .orElseThrow(() -> {
                    log.error("[GradeServiceImpl.bulkCreate] Assessment not found: {}", request.getAssessmentId());
                    return new ResourceNotFoundException("Assessment", "id", request.getAssessmentId());
                });

        List<BulkOperationResponse.BulkError> errors = new ArrayList<>();
        List<GradeEntity> gradesToSave = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        for (BulkGradeCreateRequest.GradeItem item : request.getGrades()) {
            try {
                // Validate student exists
                StudentEntity student = studentRepository.findById(item.getStudentId())
                        .orElseThrow(() -> new ResourceNotFoundException("Student", "id", item.getStudentId()));

                // Check duplicate
                if (gradeRepository.existsByStudent_IdAndAssessment_IdAndDeletedAtIsNull(
                        item.getStudentId(), request.getAssessmentId())) {
                    errors.add(BulkOperationResponse.BulkError.builder()
                            .identifier(student.getStudentCode())
                            .reason("Grade already exists")
                            .build());
                    failureCount++;
                    continue;
                }

                // Validate score
                if (item.getScore().compareTo(assessment.getMaxScore()) > 0) {
                    errors.add(BulkOperationResponse.BulkError.builder()
                            .identifier(student.getStudentCode())
                            .reason(String.format("Score %.2f exceeds max %.2f", item.getScore(),
                                    assessment.getMaxScore()))
                            .build());
                    failureCount++;
                    continue;
                }

                GradeEntity grade = new GradeEntity();
                grade.setStudent(student);
                grade.setAssessment(assessment);
                grade.setScore(item.getScore());
                grade.setNotes(item.getNotes());
                grade.setGradedAt(
                        request.getGradedDate() != null ? request.getGradedDate().atStartOfDay() : LocalDateTime.now());

                gradesToSave.add(grade);
                successCount++;

            } catch (Exception e) {
                log.error("[GradeServiceImpl.bulkCreate] Error processing grade for student: {}",
                        item.getStudentId(), e);
                errors.add(BulkOperationResponse.BulkError.builder()
                        .identifier(item.getStudentId().toString())
                        .reason(e.getMessage())
                        .build());
                failureCount++;
            }
        }

        // Save all valid grades in one batch
        if (!gradesToSave.isEmpty()) {
            gradeRepository.saveAll(gradesToSave);
        }

        log.info("[GradeServiceImpl.bulkCreate] Bulk create completed - success: {}, failed: {}",
                successCount, failureCount);

        return BulkOperationResponse.builder()
                .totalRows(request.getGrades().size())
                .successCount(successCount)
                .failureCount(failureCount)
                .errors(errors)
                .build();
    }

    @Override
    @Transactional
    public BulkOperationResponse bulkUpdate(BulkGradeUpdateRequest request) {
        log.info("[GradeServiceImpl.bulkUpdate] Updating {} grades", request.getUpdates().size());

        List<BulkOperationResponse.BulkError> errors = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        for (BulkGradeUpdateRequest.GradeUpdateItem item : request.getUpdates()) {
            try {
                GradeEntity grade = gradeRepository.findById(item.getGradeId())
                        .orElseThrow(() -> new ResourceNotFoundException("Grade", "id", item.getGradeId()));

                // Validate score if provided
                if (item.getScore() != null &&
                        item.getScore().compareTo(grade.getAssessment().getMaxScore()) > 0) {
                    errors.add(BulkOperationResponse.BulkError.builder()
                            .identifier(item.getGradeId().toString())
                            .reason(String.format("Score %.2f exceeds max %.2f", item.getScore(),
                                    grade.getAssessment().getMaxScore()))
                            .build());
                    failureCount++;
                    continue;
                }

                if (item.getScore() != null)
                    grade.setScore(item.getScore());
                if (item.getNotes() != null)
                    grade.setNotes(item.getNotes());

                gradeRepository.save(grade);
                successCount++;

            } catch (Exception e) {
                log.error("[GradeServiceImpl.bulkUpdate] Error updating grade: {}", item.getGradeId(), e);
                errors.add(BulkOperationResponse.BulkError.builder()
                        .identifier(item.getGradeId().toString())
                        .reason(e.getMessage())
                        .build());
                failureCount++;
            }
        }

        log.info("[GradeServiceImpl.bulkUpdate] Bulk update completed - success: {}, failed: {}",
                successCount, failureCount);

        return BulkOperationResponse.builder()
                .totalRows(request.getUpdates().size())
                .successCount(successCount)
                .failureCount(failureCount)
                .errors(errors)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateGPA(UUID studentId) {
        log.info("[GradeServiceImpl.calculateGPA] Calculating GPA for student: {}", studentId);

        List<GradeEntity> grades = gradeRepository.findByStudentIdWithDetails(studentId);

        if (grades.isEmpty()) {
            log.info("[GradeServiceImpl.calculateGPA] No grades found for student: {}", studentId);
            return BigDecimal.ZERO;
        }

        BigDecimal totalWeightedScore = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;

        for (GradeEntity grade : grades) {
            AssessmentEntity assessment = grade.getAssessment();

            // Calculate normalized score (0-10 scale)
            BigDecimal normalizedScore = grade.getScore()
                    .divide(assessment.getMaxScore(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.TEN);

            // Apply weight
            BigDecimal weightedScore = normalizedScore.multiply(assessment.getWeight());

            totalWeightedScore = totalWeightedScore.add(weightedScore);
            totalWeight = totalWeight.add(assessment.getWeight());
        }

        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal gpa = totalWeightedScore.divide(totalWeight, 2, RoundingMode.HALF_UP);

        log.info("[GradeServiceImpl.calculateGPA] GPA calculated: {} for student: {}", gpa, studentId);

        return gpa;
    }

    /**
     * Map GradeEntity to GradeResponse - use existing fromEntity method
     */
    private GradeResponse mapToResponse(GradeEntity entity) {
        return GradeResponse.fromEntity(entity);
    }
}
