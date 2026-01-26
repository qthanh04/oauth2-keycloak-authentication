package com.tool.oauth2keycloakauthentication.controller;

import com.tool.oauth2keycloakauthentication.dto.request.StudentRequest;
import com.tool.oauth2keycloakauthentication.dto.response.StudentResponse;
import com.tool.oauth2keycloakauthentication.entity.enums.StudentStatus;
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

/**
 * Student management controller
 */
@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor

public class StudentController {

    private final IStudentService studentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<Page<StudentResponse>> getAllStudents(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) StudentStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<StudentResponse> students = studentService.findAll(search, status, pageable);
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<StudentResponse> getStudentById(@PathVariable UUID id) {
        StudentResponse student = studentService.findById(id);
        return ResponseEntity.ok(student);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentRequest request) {
        StudentResponse student = studentService.create(request);
        return ResponseEntity.ok(student);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable UUID id,
            @Valid @RequestBody StudentRequest request) {
        StudentResponse student = studentService.update(id, request);
        return ResponseEntity.ok(student);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteStudent(@PathVariable UUID id) {
        studentService.delete(id);
    }
    /**
     * Get current authenticated student's profile using Keycloak User ID from JWT
     * token.
     * This endpoint allows students to retrieve their own profile information.
     *
     * @param jwt JWT token containing the Keycloak user ID in the 'sub' claim
     * @return Student profile information
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentResponse> getCurrentStudent(@AuthenticationPrincipal Jwt jwt) {
        // Extract Keycloak User ID from JWT token's 'sub' claim
        String keycloakUserId = jwt.getSubject();

        // Find student by Keycloak User ID
        StudentResponse student = studentService.findByKeycloakUserId(keycloakUserId);

        return ResponseEntity.ok(student);
    }

    /**
     * Get classes enrolled by current student
     */
    @GetMapping("/me/classes")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<com.tool.oauth2keycloakauthentication.dto.response.ClassResponse>> getMyClasses(
            @AuthenticationPrincipal Jwt jwt) {
        String keycloakUserId = jwt.getSubject();
        StudentResponse student = studentService.findByKeycloakUserId(keycloakUserId);

        List<com.tool.oauth2keycloakauthentication.dto.response.ClassResponse> classes = studentService
                .getEnrolledClasses(student.getId());
        return ResponseEntity.ok(classes);
    }
}
