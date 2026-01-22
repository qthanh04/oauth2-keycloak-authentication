package com.tool.oauth2keycloakauthentication.controller;

import com.tool.oauth2keycloakauthentication.dto.request.AcademicYearRequest;
import com.tool.oauth2keycloakauthentication.dto.response.AcademicYearResponse;
import com.tool.oauth2keycloakauthentication.service.IAcademicYearService;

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
 * AcademicYear management controller
 */
@RestController
@RequestMapping("/api/v1/academic-years")
@RequiredArgsConstructor
public class AcademicYearController {

    private final IAcademicYearService academicYearService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Page<AcademicYearResponse>> getAllAcademicYears(
            @PageableDefault(size = 20, sort = "year", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<AcademicYearResponse> academicYears = academicYearService.findAll(pageable);
        return ResponseEntity.ok(academicYears);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<List<AcademicYearResponse>> getAllAcademicYearsNoPagination() {
        List<AcademicYearResponse> academicYears = academicYearService.findAll();
        return ResponseEntity.ok(academicYears);
    }

    @GetMapping("/current")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT')")
    public ResponseEntity<AcademicYearResponse> getCurrentAcademicYear() {
        AcademicYearResponse academicYear = academicYearService.findCurrent();
        return ResponseEntity.ok(academicYear);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<AcademicYearResponse> getAcademicYearById(@PathVariable UUID id) {
        AcademicYearResponse academicYear = academicYearService.findById(id);
        return ResponseEntity.ok(academicYear);
    }

    @GetMapping("/year/{year}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<AcademicYearResponse> getAcademicYearByYear(@PathVariable Integer year) {
        AcademicYearResponse academicYear = academicYearService.findByYear(year);
        return ResponseEntity.ok(academicYear);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AcademicYearResponse> createAcademicYear(@Valid @RequestBody AcademicYearRequest request) {
        AcademicYearResponse academicYear = academicYearService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(academicYear);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AcademicYearResponse> updateAcademicYear(
            @PathVariable UUID id,
            @Valid @RequestBody AcademicYearRequest request) {
        AcademicYearResponse academicYear = academicYearService.update(id, request);
        return ResponseEntity.ok(academicYear);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAcademicYear(@PathVariable UUID id) {
        academicYearService.delete(id);
    }
}
