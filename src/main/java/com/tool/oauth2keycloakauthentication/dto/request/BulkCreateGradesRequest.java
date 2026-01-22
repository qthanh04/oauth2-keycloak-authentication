package com.tool.oauth2keycloakauthentication.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * CRITICAL DTO - Request for bulk creating grades for a class
 * This is the most important endpoint for teachers to enter grades for all
 * students at once
 * 
 * Example Usage:
 * Teacher wants to enter midterm scores for all 35 students in class "MATH 101"
 * They create 1 request with assessmentId and list of 35 grade entries
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkCreateGradesRequest {

    @NotNull(message = "Assessment ID is required")
    private UUID assessmentId;

    @NotEmpty(message = "Grades list cannot be empty")
    @Valid
    private List<GradeEntry> grades;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GradeEntry {

        @NotNull(message = "Student ID is required")
        private UUID studentId;

        @NotNull(message = "Score is required")
        @DecimalMin(value = "0.0", message = "Score must be non-negative")
        private BigDecimal score;

        private String notes;
    }
}
