package com.tool.oauth2keycloakauthentication.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tool.oauth2keycloakauthentication.entity.SemesterEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for Semester
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SemesterResponse {

    private UUID id;
    private UUID academicYearId;
    private String academicYearName;
    private Integer semesterNumber;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean current;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convert entity to response DTO
     */
    // public static SemesterResponse fromEntity(SemesterEntity semester) {
    // return SemesterResponse.builder()
    // .id(semester.getId())
    // .academicYearId(semester.getAcademicYear().getId())
    // .academicYearName(semester.getAcademicYear().getName())
    // .semesterNumber(semester.getSemesterNumber())
    // .name(semester.getName())
    // .startDate(semester.getStartDate())
    // .endDate(semester.getEndDate())
    // .current(semester.getIsCurrent())
    // .createdAt(semester.getCreatedAt())
    // .updatedAt(semester.getUpdatedAt())
    // .build();
    // }
}
