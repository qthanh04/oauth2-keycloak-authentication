package com.tool.oauth2keycloakauthentication.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tool.oauth2keycloakauthentication.entity.TeacherEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for Teacher entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TeacherResponse {

    private UUID id;
    private String teacherCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private String photoUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Convert entity to response DTO
     */
    // public static TeacherResponse fromEntity(TeacherEntity teacher) {
    // return TeacherResponse.builder()
    // .id(teacher.getId())
    // .teacherCode(teacher.getTeacherCode())
    // .firstName(teacher.getFirstName())
    // .lastName(teacher.getLastName())
    // .fullName(teacher.getFullName())
    // .email(teacher.getEmail())
    // .phone(teacher.getPhone())
    // .department(teacher.getDepartment())
    // .photoUrl(teacher.getPhotoUrl())
    // .createdAt(teacher.getCreatedAt())
    // .updatedAt(teacher.getUpdatedAt())
    // .build();
    // }
}
