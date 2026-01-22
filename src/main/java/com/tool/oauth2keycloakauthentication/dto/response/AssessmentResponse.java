package com.tool.oauth2keycloakauthentication.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tool.oauth2keycloakauthentication.entity.AssessmentEntity;
import com.tool.oauth2keycloakauthentication.entity.enums.AssessmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for Assessment entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssessmentResponse {

    private UUID id;
    private UUID classId;
    private String className;
    private String name;
    private AssessmentType type;
    private BigDecimal weight;
    private BigDecimal maxScore;
    private Boolean isPublished;
    private LocalDate dueDate;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convert entity to response DTO
     */
    // public static AssessmentResponse fromEntity(AssessmentEntity assessment) {
    // return AssessmentResponse.builder()
    // .id(assessment.getId())
    // .classId(assessment.getClassEntity().getId())
    // .className(assessment.getClassEntity().getClassName())
    // .name(assessment.getName())
    // .type(assessment.getType())
    // .weight(assessment.getWeight())
    // .maxScore(assessment.getMaxScore())
    // .isPublished(assessment.getIsPublished())
    // .dueDate(assessment.getDueDate())
    // .description(assessment.getDescription())
    // .createdAt(assessment.getCreatedAt())
    // .updatedAt(assessment.getUpdatedAt())
    // .build();
    // }
}
