package com.tool.oauth2keycloakauthentication.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tool.oauth2keycloakauthentication.entity.StudentEntity;
import com.tool.oauth2keycloakauthentication.entity.enums.Gender;
import com.tool.oauth2keycloakauthentication.entity.enums.StudentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for Student entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StudentResponse {

    private UUID id;
    private String studentCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private LocalDate dateOfBirth;
    private String email;
    private String phone;
    private Gender gender;
    private String address;
    private String photoUrl;
    private LocalDate enrollmentDate;
    private StudentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Keycloak authentication fields
    private String keycloakUserId;
    private String keycloakUsername;
    private Boolean hasLoginAccount;

    /**
     * Convert entity to response DTO
     */
    // public static StudentResponse fromEntity(StudentEntity student) {
    // return StudentResponse.builder()
    // .id(student.getId())
    // .studentCode(student.getStudentCode())
    // .firstName(student.getFirstName())
    // .lastName(student.getLastName())
    // .fullName(student.getFullName())
    // .dateOfBirth(student.getDateOfBirth())
    // .email(student.getEmail())
    // .phone(student.getPhone())
    // .gender(student.getGender())
    // .address(student.getAddress())
    // .photoUrl(student.getPhotoUrl())
    // .enrollmentDate(student.getEnrollmentDate())
    // .status(student.getStatus())
    // .createdAt(student.getCreatedAt())
    // .updatedAt(student.getUpdatedAt())
    // .build();
    // }
}
