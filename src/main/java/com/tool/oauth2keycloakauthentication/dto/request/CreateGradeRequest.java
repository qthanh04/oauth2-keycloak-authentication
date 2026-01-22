package com.tool.oauth2keycloakauthentication.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating a single grade
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateGradeRequest {

    @NotNull(message = "Student ID is required")
    private UUID studentId;

    @NotNull(message = "Assessment ID is required")
    private UUID assessmentId;

    @NotNull(message = "Score is required")
    @DecimalMin(value = "0.0", message = "Score must be non-negative")
    private BigDecimal score;

    private String notes;
}
