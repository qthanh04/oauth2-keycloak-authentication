package com.tool.oauth2keycloakauthentication.dto.request;

import com.tool.oauth2keycloakauthentication.entity.enums.AssessmentType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for updating an assessment (PATCH)
 * All fields are optional
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateAssessmentRequest {

    @Size(max = 200, message = "Assessment name must not exceed 200 characters")
    private String name;

    private AssessmentType type;

    @DecimalMin(value = "0.0", inclusive = true, message = "Weight must be between 0.0 and 1.0")
    @DecimalMax(value = "1.0", inclusive = true, message = "Weight must be between 0.0 and 1.0")
    private BigDecimal weight;

    @DecimalMin(value = "0.01", message = "Max score must be greater than 0")
    private BigDecimal maxScore;

    private Boolean isPublished;

    private LocalDate dueDate;

    private String description;
}
