package com.tool.oauth2keycloakauthentication.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tool.oauth2keycloakauthentication.entity.ClassEntity;
import com.tool.oauth2keycloakauthentication.entity.enums.ClassStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Response DTO for Class entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClassResponse {

    private UUID id;
    private String classCode;
    private String className;
    private TeacherInfo teacher;
    private AcademicYearInfo academicYear;
    private SemesterInfo semester;
    private Integer capacity;
    private Integer enrolledCount;
    private String roomNumber;
    private List<ScheduleSlotDto> schedule;
    private ClassStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TeacherInfo {
        private UUID id;
        private String name;
        private String email;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AcademicYearInfo {
        private UUID id;
        private Integer year;
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SemesterInfo {
        private UUID id;
        private Integer semesterNumber;
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ScheduleSlotDto {
        private String dayOfWeek;
        private String startTime;
        private String endTime;
        private String subject;
    }

    /**
     * Convert entity to response DTO
     */
    public static ClassResponse fromEntity(ClassEntity classEntity) {
        return ClassResponse.builder()
                .id(classEntity.getId())
                .classCode(classEntity.getClassCode())
                .className(classEntity.getClassName())
                .teacher(TeacherInfo.builder()
                        .id(classEntity.getTeacher().getId())
                        .name(classEntity.getTeacher().getFullName())
                        .email(classEntity.getTeacher().getEmail())
                        .build())
                .academicYear(AcademicYearInfo.builder()
                        .id(classEntity.getAcademicYear().getId())
                        .year(classEntity.getAcademicYear().getYear())
                        .name(classEntity.getAcademicYear().getName())
                        .build())
                .semester(SemesterInfo.builder()
                        .id(classEntity.getSemester().getId())
                        .semesterNumber(classEntity.getSemester().getSemesterNumber())
                        .name(classEntity.getSemester().getName())
                        .build())
                .capacity(classEntity.getCapacity())
                .enrolledCount(classEntity.getStudentClasses() != null ?
                        (int) classEntity.getStudentClasses().stream()
                                .filter(sc -> sc.getDeletedAt() == null)
                                .count() : 0)
                .roomNumber(classEntity.getRoomNumber())
                .schedule(classEntity.getSchedule() != null ?
                        classEntity.getSchedule().stream()
                                .map(slot -> ScheduleSlotDto.builder()
                                        .dayOfWeek(slot.getDayOfWeek())
                                        .startTime(slot.getStartTime())
                                        .endTime(slot.getEndTime())
                                        .subject(slot.getSubject())
                                        .build())
                                .collect(Collectors.toList()) : null)
                .status(classEntity.getStatus())
                .createdAt(classEntity.getCreatedAt())
                .updatedAt(classEntity.getUpdatedAt())
                .build();
    }
}
