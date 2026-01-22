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
 * Request DTO for bulk updating grades
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkUpdateGradesRequest {

    @NotEmpty(message = "Updates list cannot be empty")
    @Valid
    private List<GradeUpdate> updates;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GradeUpdate {

        @NotNull(message = "Grade ID is required")
        private UUID gradeId;

        @DecimalMin(value = "0.0", message = "Score must be non-negative")
        private BigDecimal score;

        private String notes;
    }
}
