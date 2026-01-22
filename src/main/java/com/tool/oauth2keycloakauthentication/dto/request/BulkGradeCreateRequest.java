package com.tool.oauth2keycloakauthentication.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for bulk grade creation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkGradeCreateRequest {

    @NotNull(message = "Assessment ID is required")
    private UUID assessmentId;

    private LocalDate gradedDate;

    @NotNull(message = "Grades list is required")
    @Size(min = 1, message = "At least one grade is required")
    @Valid
    private List<GradeItem> grades;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradeItem {

        @NotNull(message = "Student ID is required")
        private UUID studentId;

        @NotNull(message = "Score is required")
        @DecimalMin(value = "0.0", message = "Score must be at least 0")
        @DecimalMax(value = "100.0", message = "Score must not exceed 100")
        private BigDecimal score;

        @Size(max = 500, message = "Notes must not exceed 500 characters")
        private String notes;
    }
}
