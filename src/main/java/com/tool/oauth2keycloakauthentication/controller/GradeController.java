package com.tool.oauth2keycloakauthentication.controller;

import com.tool.oauth2keycloakauthentication.dto.request.BulkGradeCreateRequest;
import com.tool.oauth2keycloakauthentication.dto.request.BulkGradeUpdateRequest;
import com.tool.oauth2keycloakauthentication.dto.request.GradeRequest;
import com.tool.oauth2keycloakauthentication.dto.response.BulkOperationResponse;
import com.tool.oauth2keycloakauthentication.dto.response.GradeResponse;
import com.tool.oauth2keycloakauthentication.service.IGradeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Grade management controller
 */
@RestController
@RequestMapping("/api/v1/grades")
@RequiredArgsConstructor

public class GradeController {

    private final IGradeService gradeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<GradeResponse> createGrade(@Valid @RequestBody GradeRequest request) {
        GradeResponse grade = gradeService.create(request);
        return ResponseEntity.ok(grade);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<GradeResponse> updateGrade(
            @PathVariable UUID id,
            @Valid @RequestBody GradeRequest request) {
        GradeResponse grade = gradeService.update(id, request);
        return ResponseEntity.ok(grade);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public void deleteGrade(@PathVariable UUID id) {
        gradeService.delete(id);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")

    public ResponseEntity<List<GradeResponse>> getGradesByStudent(@PathVariable UUID studentId) {
        List<GradeResponse> grades = gradeService.findByStudentId(studentId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<List<GradeResponse>> getGradesByClass(@PathVariable UUID classId) {
        List<GradeResponse> grades = gradeService.findByClassId(classId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/assessment/{assessmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<List<GradeResponse>> getGradesByAssessment(@PathVariable UUID assessmentId) {
        List<GradeResponse> grades = gradeService.findByAssessmentId(assessmentId);
        return ResponseEntity.ok(grades);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<BulkOperationResponse> bulkCreateGrades(@Valid @RequestBody BulkGradeCreateRequest request) {
        BulkOperationResponse result = gradeService.bulkCreate(request);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<BulkOperationResponse> bulkUpdateGrades(@Valid @RequestBody BulkGradeUpdateRequest request) {
        BulkOperationResponse result = gradeService.bulkUpdate(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/student/{studentId}/gpa")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")

    public ResponseEntity<BigDecimal> calculateGPA(@PathVariable UUID studentId) {
        BigDecimal gpa = gradeService.calculateGPA(studentId);
        return ResponseEntity.ok(gpa);
    }
}
