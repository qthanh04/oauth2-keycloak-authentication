package com.tool.oauth2keycloakauthentication.controller;

import com.tool.oauth2keycloakauthentication.dto.request.BulkEnrollRequest;
import com.tool.oauth2keycloakauthentication.dto.request.CreateClassRequest;
import com.tool.oauth2keycloakauthentication.dto.response.BulkOperationResponse;
import com.tool.oauth2keycloakauthentication.dto.response.ClassResponse;
import com.tool.oauth2keycloakauthentication.dto.response.StudentResponse;
import com.tool.oauth2keycloakauthentication.service.IClassService;
import com.tool.oauth2keycloakauthentication.service.IStudentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Class management controller
 */
@RestController
@RequestMapping("/api/v1/classes")
@RequiredArgsConstructor

public class ClassController {

    private final IClassService classService;
    private final IStudentService studentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<Page<ClassResponse>> getAllClasses(
            @RequestParam(required = false) UUID academicYearId,
            @RequestParam(required = false) UUID semesterId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<ClassResponse> classes = classService.findAll(academicYearId, semesterId, pageable);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")

    public ResponseEntity<ClassResponse> getClassById(@PathVariable UUID id) {
        ClassResponse classResponse = classService.findById(id);
        return ResponseEntity.ok(classResponse);
    }

    @GetMapping("/{id}/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<List<StudentResponse>> getStudentsInClass(@PathVariable UUID id) {
        List<StudentResponse> students = classService.getStudentsInClass(id);
        return ResponseEntity.ok(students);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ClassResponse> createClass(@Valid @RequestBody CreateClassRequest request) {
        ClassResponse classResponse = classService.create(request);
        return ResponseEntity.ok(classResponse);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<ClassResponse> updateClass(
            @PathVariable UUID id,
            @Valid @RequestBody CreateClassRequest request) {
        ClassResponse classResponse = classService.update(id, request);
        return ResponseEntity.ok(classResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")

    public void deleteClass(@PathVariable UUID id) {
        classService.delete(id);
    }

    @PostMapping("/{id}/enroll")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<BulkOperationResponse> bulkEnroll(
            @PathVariable UUID id,
            @Valid @RequestBody BulkEnrollRequest request) {
        BulkOperationResponse result = classService.bulkEnroll(id, request);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{classId}/students/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public void removeStudent(
            @PathVariable UUID classId,
            @PathVariable UUID studentId) {
        classService.removeStudent(classId, studentId);
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<List<ClassResponse>> getClassesByStudent(@PathVariable UUID studentId) {
        List<ClassResponse> classes = classService.findByStudentId(studentId);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/my-schedule")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ClassResponse>> getMySchedule(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) UUID semesterId) {
        // Get Keycloak User ID from JWT token
        String keycloakUserId = jwt.getSubject();
        
        // Find student by Keycloak User ID
        StudentResponse student = studentService.findByKeycloakUserId(keycloakUserId);
        
        // Get all classes for this student
        List<ClassResponse> classes = classService.findByStudentId(student.getId());
        
        // Filter by semester if provided
        if (semesterId != null) {
            classes = classes.stream()
                    .filter(c -> c.getSemester().getId().equals(semesterId))
                    .collect(Collectors.toList());
        }
        
        return ResponseEntity.ok(classes);
    }
}
