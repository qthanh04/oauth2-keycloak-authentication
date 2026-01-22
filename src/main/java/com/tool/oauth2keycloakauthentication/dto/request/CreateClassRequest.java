package com.tool.oauth2keycloakauthentication.dto.request;

import com.tool.oauth2keycloakauthentication.entity.enums.ClassStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Request DTO for creating a new class
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateClassRequest {

    @NotBlank(message = "Class code is required")
    @Size(max = 50, message = "Class code must not exceed 50 characters")
    private String classCode;

    @NotBlank(message = "Class name is required")
    @Size(max = 200, message = "Class name must not exceed 200 characters")
    private String className;

    @NotNull(message = "Teacher ID is required")
    private UUID teacherId;

    @NotNull(message = "Academic year ID is required")
    private UUID academicYearId;

    @NotNull(message = "Semester ID is required")
    private UUID semesterId;

    @Positive(message = "Capacity must be positive")
    private Integer capacity;

    @Size(max = 50, message = "Room number must not exceed 50 characters")
    private String roomNumber;

    private List<ScheduleSlotDto> schedule;

    private ClassStatus status;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ScheduleSlotDto {
        @NotBlank(message = "Day of week is required")
        private String dayOfWeek; // MONDAY, TUESDAY, etc.

        @NotBlank(message = "Start time is required")
        private String startTime;

        @NotBlank(message = "End time is required")
        private String endTime;

        private String subject;
    }
}
