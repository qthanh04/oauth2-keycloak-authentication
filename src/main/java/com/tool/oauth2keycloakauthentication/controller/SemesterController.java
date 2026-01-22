package com.tool.oauth2keycloakauthentication.controller;

import com.tool.oauth2keycloakauthentication.dto.request.SemesterRequest;
import com.tool.oauth2keycloakauthentication.dto.response.SemesterResponse;
import com.tool.oauth2keycloakauthentication.service.ISemesterService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Semester management controller
 */
@RestController
@RequestMapping("/api/v1/semesters")
@RequiredArgsConstructor
public class SemesterController {

    private final ISemesterService semesterService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Page<SemesterResponse>> getAllSemesters(
            @RequestParam(required = false) UUID academicYearId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<SemesterResponse> semesters = semesterService.findAll(academicYearId, pageable);
        return ResponseEntity.ok(semesters);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<List<SemesterResponse>> getAllSemestersNoPagination() {
        List<SemesterResponse> semesters = semesterService.findAll();
        return ResponseEntity.ok(semesters);
    }

    @GetMapping("/current")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<SemesterResponse> getCurrentSemester() {
        SemesterResponse semester = semesterService.findCurrent();
        return ResponseEntity.ok(semester);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<SemesterResponse> getSemesterById(@PathVariable UUID id) {
        SemesterResponse semester = semesterService.findById(id);
        return ResponseEntity.ok(semester);
    }

    @GetMapping("/academic-year/{academicYearId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<List<SemesterResponse>> getSemestersByAcademicYear(@PathVariable UUID academicYearId) {
        List<SemesterResponse> semesters = semesterService.findByAcademicYearId(academicYearId);
        return ResponseEntity.ok(semesters);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SemesterResponse> createSemester(@Valid @RequestBody SemesterRequest request) {
        SemesterResponse semester = semesterService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(semester);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SemesterResponse> updateSemester(
            @PathVariable UUID id,
            @Valid @RequestBody SemesterRequest request) {
        SemesterResponse semester = semesterService.update(id, request);
        return ResponseEntity.ok(semester);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteSemester(@PathVariable UUID id) {
        semesterService.delete(id);
    }
}
