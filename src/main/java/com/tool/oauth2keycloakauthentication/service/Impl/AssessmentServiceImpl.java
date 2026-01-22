package com.tool.oauth2keycloakauthentication.service.impl;

import com.tool.oauth2keycloakauthentication.dto.request.CreateAssessmentRequest;
import com.tool.oauth2keycloakauthentication.dto.request.UpdateAssessmentRequest;
import com.tool.oauth2keycloakauthentication.dto.response.AssessmentResponse;
import com.tool.oauth2keycloakauthentication.entity.AssessmentEntity;
import com.tool.oauth2keycloakauthentication.entity.ClassEntity;
import com.tool.oauth2keycloakauthentication.exception.ResourceNotFoundException;
import com.tool.oauth2keycloakauthentication.exception.ValidationException;
import com.tool.oauth2keycloakauthentication.repository.AssessmentRepository;
import com.tool.oauth2keycloakauthentication.repository.ClassRepository;
import com.tool.oauth2keycloakauthentication.service.IAssessmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Assessment service implementation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AssessmentServiceImpl implements IAssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final ClassRepository classRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public AssessmentResponse create(CreateAssessmentRequest request) {
        log.info("[AssessmentServiceImpl.create] Creating assessment: {} for class: {}",
                request.getName(), request.getClassId());

        // Validate class exists
        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> {
                    log.error("[AssessmentServiceImpl.create] Class not found: {}", request.getClassId());
                    return new ResourceNotFoundException("Class", "id", request.getClassId());
                });

        AssessmentEntity entity = modelMapper.map(request, AssessmentEntity.class);
        entity.setClassEntity(classEntity);
        entity.setIsPublished(false);

        AssessmentEntity saved = assessmentRepository.save(entity);
        log.info("[AssessmentServiceImpl.create] Assessment created successfully with ID: {}", saved.getId());

        return modelMapper.map(saved, AssessmentResponse.class);
    }

    @Override
    @Transactional
    public AssessmentResponse update(UUID id, UpdateAssessmentRequest request) {
        log.info("[AssessmentServiceImpl.update] Updating assessment ID: {}", id);

        AssessmentEntity existing = assessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[AssessmentServiceImpl.update] Assessment not found: {}", id);
                    return new ResourceNotFoundException("Assessment", "id", id);
                });

        if (request.getName() != null)
            existing.setName(request.getName());
        if (request.getDescription() != null)
            existing.setDescription(request.getDescription());
        if (request.getType() != null)
            existing.setType(request.getType());
        if (request.getWeight() != null)
            existing.setWeight(request.getWeight());
        if (request.getMaxScore() != null)
            existing.setMaxScore(request.getMaxScore());
        if (request.getDueDate() != null)
            existing.setDueDate(request.getDueDate());

        AssessmentEntity updated = assessmentRepository.save(existing);
        log.info("[AssessmentServiceImpl.update] Assessment updated successfully: {}", id);

        return modelMapper.map(updated, AssessmentResponse.class);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.info("[AssessmentServiceImpl.delete] Deleting assessment ID: {}", id);

        AssessmentEntity assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[AssessmentServiceImpl.delete] Assessment not found: {}", id);
                    return new ResourceNotFoundException("Assessment", "id", id);
                });

        assessment.softDelete();
        assessmentRepository.save(assessment);

        log.info("[AssessmentServiceImpl.delete] Assessment deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public AssessmentResponse findById(UUID id) {
        log.info("[AssessmentServiceImpl.findById] Finding assessment: {}", id);

        AssessmentEntity assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[AssessmentServiceImpl.findById] Assessment not found: {}", id);
                    return new ResourceNotFoundException("Assessment", "id", id);
                });

        if (assessment.isDeleted()) {
            throw new ResourceNotFoundException("Assessment", "id", id);
        }

        return modelMapper.map(assessment, AssessmentResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponse> findByClassId(UUID classId) {
        log.info("[AssessmentServiceImpl.findByClassId] Finding assessments for class: {}", classId);

        List<AssessmentEntity> assessments = assessmentRepository.findByClassId(classId);

        log.info("[AssessmentServiceImpl.findByClassId] Found {} assessments", assessments.size());

        return assessments.stream()
                .map(entity -> modelMapper.map(entity, AssessmentResponse.class))
                .toList();
    }

    @Override
    @Transactional
    public AssessmentResponse publish(UUID id) {
        log.info("[AssessmentServiceImpl.publish] Publishing assessment: {}", id);

        AssessmentEntity assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[AssessmentServiceImpl.publish] Assessment not found: {}", id);
                    return new ResourceNotFoundException("Assessment", "id", id);
                });

        assessment.setIsPublished(true);
        AssessmentEntity updated = assessmentRepository.save(assessment);

        log.info("[AssessmentServiceImpl.publish] Assessment published: {}", id);

        return modelMapper.map(updated, AssessmentResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public void validateWeights(UUID classId) {
        log.info("[AssessmentServiceImpl.validateWeights] Validating weights for class: {}", classId);

        List<AssessmentEntity> assessments = assessmentRepository.findByClassId(classId);

        BigDecimal totalWeight = assessments.stream()
                .map(AssessmentEntity::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalWeight.compareTo(BigDecimal.ONE) != 0) {
            log.error("[AssessmentServiceImpl.validateWeights] Total weight {} does not equal 1.0 for class: {}",
                    totalWeight, classId);
            throw new ValidationException(
                    String.format("Total assessment weight %.2f must equal 1.0", totalWeight));
        }

        log.info("[AssessmentServiceImpl.validateWeights] Weights validated successfully for class: {}", classId);
    }
}
