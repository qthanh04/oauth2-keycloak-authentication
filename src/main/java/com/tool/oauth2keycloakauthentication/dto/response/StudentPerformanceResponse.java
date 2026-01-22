package com.tool.oauth2keycloakauthentication.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for student performance analytics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentPerformanceResponse {

    private UUID studentId;
    private String studentCode;
    private String studentName;
    private BigDecimal gpa;

    private List<SubjectPerformance> gradesBySubject;
    private List<TrendPoint> performanceTrend;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubjectPerformance {
        private String subject;
        private BigDecimal averageScore;
        private String trend; // UP, DOWN, STABLE
        private Integer totalAssessments;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TrendPoint {
        private String month; // YYYY-MM format
        private BigDecimal gpa;
    }
}
