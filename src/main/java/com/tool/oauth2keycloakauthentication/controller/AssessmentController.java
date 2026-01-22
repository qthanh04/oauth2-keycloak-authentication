package com.tool.oauth2keycloakauthentication.controller;

import com.tool.oauth2keycloakauthentication.dto.request.CreateAssessmentRequest;
import com.tool.oauth2keycloakauthentication.dto.request.UpdateAssessmentRequest;
import com.tool.oauth2keycloakauthentication.dto.response.AssessmentResponse;
import com.tool.oauth2keycloakauthentication.service.IAssessmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Assessment management controller
 */
@RestController
@RequestMapping("/api/v1/assessments")
@RequiredArgsConstructor

public class AssessmentController {

    private final IAssessmentService assessmentService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<AssessmentResponse> getAssessmentById(@PathVariable UUID id) {
        AssessmentResponse assessment = assessmentService.findById(id);
        return ResponseEntity.ok(assessment);
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")

    public ResponseEntity<List<AssessmentResponse>> getAssessmentsByClass(@PathVariable UUID classId) {
        List<AssessmentResponse> assessments = assessmentService.findByClassId(classId);
        return ResponseEntity.ok(assessments);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<AssessmentResponse> createAssessment(@Valid @RequestBody CreateAssessmentRequest request) {
        AssessmentResponse assessment = assessmentService.create(request);
        return ResponseEntity.ok(assessment);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<AssessmentResponse> updateAssessment(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAssessmentRequest request) {
        AssessmentResponse assessment = assessmentService.update(id, request);
        return ResponseEntity.ok(assessment);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public void deleteAssessment(@PathVariable UUID id) {
        assessmentService.delete(id);
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<AssessmentResponse> publishAssessment(@PathVariable UUID id) {
        AssessmentResponse assessment = assessmentService.publish(id);
        return ResponseEntity.ok(assessment);
    }

    @PostMapping("/class/{classId}/validate-weights")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<Void> validateWeights(@PathVariable UUID classId) {
        assessmentService.validateWeights(classId);
        return ResponseEntity.ok().build();
    }
}
