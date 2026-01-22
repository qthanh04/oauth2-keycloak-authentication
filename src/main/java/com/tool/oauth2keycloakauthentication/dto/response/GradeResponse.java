package com.tool.oauth2keycloakauthentication.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tool.oauth2keycloakauthentication.entity.GradeEntity;
import com.tool.oauth2keycloakauthentication.entity.enums.AssessmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for Grade entity
 * Contains full context: student info, class info, assessment info
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GradeResponse {

    private UUID id;

    // Student information
    private StudentInfo student;

    // Class information
    private ClassInfo classInfo;

    // Assessment information
    private AssessmentInfo assessment;

    // Grade details
    private BigDecimal score;
    private BigDecimal normalizedScore; // 0-10 scale
    private BigDecimal weightedScore; // for GPA calculation
    private String notes;
    private LocalDateTime gradedAt;

    // Grader information
    private GraderInfo gradedBy;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentInfo {
        private UUID id;
        private String studentCode;
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ClassInfo {
        private UUID id;
        private String classCode;
        private String className;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AssessmentInfo {
        private UUID id;
        private String name;
        private AssessmentType type;
        private BigDecimal weight;
        private BigDecimal maxScore;
        private Boolean isPublished;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GraderInfo {
        private UUID id;
        private String name;
    }

    /**
     * Convert entity to response DTO
     */
    public static GradeResponse fromEntity(GradeEntity grade) {
        return GradeResponse.builder()
                .id(grade.getId())
                .student(StudentInfo.builder()
                        .id(grade.getStudent().getId())
                        .studentCode(grade.getStudent().getStudentCode())
                        .name(grade.getStudent().getFullName())
                        .build())
                .classInfo(ClassInfo.builder()
                        .id(grade.getAssessment().getClassEntity().getId())
                        .classCode(grade.getAssessment().getClassEntity().getClassCode())
                        .className(grade.getAssessment().getClassEntity().getClassName())
                        .build())
                .assessment(AssessmentInfo.builder()
                        .id(grade.getAssessment().getId())
                        .name(grade.getAssessment().getName())
                        .type(grade.getAssessment().getType())
                        .weight(grade.getAssessment().getWeight())
                        .maxScore(grade.getAssessment().getMaxScore())
                        .isPublished(grade.getAssessment().getIsPublished())
                        .build())
                .score(grade.getScore())
                .normalizedScore(grade.getNormalizedScore())
                .weightedScore(grade.getWeightedScore())
                .notes(grade.getNotes())
                .gradedAt(grade.getGradedAt())
                .createdAt(grade.getCreatedAt())
                .updatedAt(grade.getUpdatedAt())
                .build();
    }
}
