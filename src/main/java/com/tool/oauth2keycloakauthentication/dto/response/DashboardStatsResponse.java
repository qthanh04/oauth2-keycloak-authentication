package com.tool.oauth2keycloakauthentication.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for dashboard statistics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {

    private Integer totalStudents;
    private Integer totalTeachers;
    private Integer totalClasses;
    private Integer activeStudents;
    private Integer inactiveStudents;
    private Integer graduatedStudents;
    private Integer openClasses;
    private Integer closedClasses;
    private BigDecimal averageGpa;

    // Academic year context
    private Integer academicYear;
    private String academicYearName;
}
