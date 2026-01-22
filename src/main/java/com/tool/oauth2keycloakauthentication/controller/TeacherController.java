package com.tool.oauth2keycloakauthentication.controller;

import com.tool.oauth2keycloakauthentication.dto.request.TeacherRequest;
import com.tool.oauth2keycloakauthentication.dto.response.TeacherResponse;
import com.tool.oauth2keycloakauthentication.service.ITeacherService;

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
 * Teacher management controller
 */
@RestController
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor

public class TeacherController {

    private final ITeacherService teacherService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<Page<TeacherResponse>> getAllTeachers(
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<TeacherResponse> teachers = teacherService.findAll(department, search, pageable);
        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")

    public ResponseEntity<TeacherResponse> getTeacherById(@PathVariable UUID id) {
        TeacherResponse teacher = teacherService.findById(id);
        return ResponseEntity.ok(teacher);
    }

    @GetMapping("/department/{department}")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<List<TeacherResponse>> getTeachersByDepartment(@PathVariable String department) {
        List<TeacherResponse> teachers = teacherService.findByDepartment(department);
        return ResponseEntity.ok(teachers);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<TeacherResponse> createTeacher(@Valid @RequestBody TeacherRequest request) {
        TeacherResponse teacher = teacherService.create(request);
        return ResponseEntity.ok(teacher);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<TeacherResponse> updateTeacher(
            @PathVariable UUID id,
            @Valid @RequestBody TeacherRequest request) {
        TeacherResponse teacher = teacherService.update(id, request);
        return ResponseEntity.ok(teacher);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")

    public void deleteTeacher(@PathVariable UUID id) {
        teacherService.delete(id);
    }
}
