package com.tool.oauth2keycloakauthentication.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tool.oauth2keycloakauthentication.entity.AcademicYearEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for Academic Year
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AcademicYearResponse {

    private UUID id;
    private Integer year;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean current;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convert entity to response DTO
     */
    // public static AcademicYearResponse fromEntity(AcademicYearEntity
    // academicYear) {
    // return AcademicYearResponse.builder()
    // .id(academicYear.getId())
    // .year(academicYear.getYear())
    // .name(academicYear.getName())
    // .startDate(academicYear.getStartDate())
    // .endDate(academicYear.getEndDate())
    // .current(academicYear.getIsCurrent())
    // .createdAt(academicYear.getCreatedAt())
    // .updatedAt(academicYear.getUpdatedAt())
    // .build();
    // }
}
