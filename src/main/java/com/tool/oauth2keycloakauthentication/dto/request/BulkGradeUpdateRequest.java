package com.tool.oauth2keycloakauthentication.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Request DTO for bulk grade update
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkGradeUpdateRequest {

    @NotNull(message = "Updates list is required")
    @Size(min = 1, message = "At least one update is required")
    @Valid
    private List<GradeUpdateItem> updates;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GradeUpdateItem {

        @NotNull(message = "Grade ID is required")
        private UUID gradeId;

        @DecimalMin(value = "0.0", message = "Score must be at least 0")
        @DecimalMax(value = "100.0", message = "Score must not exceed 100")
        private BigDecimal score;

        @Size(max = 500, message = "Notes must not exceed 500 characters")
        private String notes;
    }
}
