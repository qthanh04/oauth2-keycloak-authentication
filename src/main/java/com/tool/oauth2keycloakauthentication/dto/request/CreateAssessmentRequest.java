package com.tool.oauth2keycloakauthentication.dto.request;

import com.tool.oauth2keycloakauthentication.entity.enums.AssessmentType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for creating a new assessment
 * This defines the grading structure for a class
 * Example: "Midterm Exam" with weight 0.3 and max score 10.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAssessmentRequest {

    @NotNull(message = "Class ID is required")
    private UUID classId;

    @NotBlank(message = "Assessment name is required")
    @Size(max = 200, message = "Assessment name must not exceed 200 characters")
    private String name;

    @NotNull(message = "Assessment type is required")
    private AssessmentType type;

    @NotNull(message = "Weight is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Weight must be between 0.0 and 1.0")
    @DecimalMax(value = "1.0", inclusive = true, message = "Weight must be between 0.0 and 1.0")
    private BigDecimal weight;

    @NotNull(message = "Max score is required")
    @DecimalMin(value = "0.01", message = "Max score must be greater than 0")
    private BigDecimal maxScore;

    private Boolean isPublished = false;

    private LocalDate dueDate;

    private String description;
}
