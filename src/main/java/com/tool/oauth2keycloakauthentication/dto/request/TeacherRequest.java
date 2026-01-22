package com.tool.oauth2keycloakauthentication.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for Teacher creation/update
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherRequest {

    @NotBlank(message = "Teacher code is required")
    @Size(max = 50, message = "Teacher code must not exceed 50 characters")
    private String teacherCode;

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Phone number must be valid")
    private String phoneNumber;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    @Past(message = "Hire date must be in the past")
    private LocalDate hireDate;
}
