package com.tool.oauth2keycloakauthentication.dto.request;

import com.tool.oauth2keycloakauthentication.entity.enums.Gender;
import com.tool.oauth2keycloakauthentication.entity.enums.StudentStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for creating a new student
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateStudentRequest {

    @NotBlank(message = "Student code is required")
    @Size(max = 50, message = "Student code must not exceed 50 characters")
    @Pattern(regexp = "^SV\\d{4,}$", message = "Student code must start with 'SV' followed by at least 4 digits")
    private String studentCode;

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Pattern(regexp = "^(\\+84|0)[0-9]{9,10}$", message = "Phone number must be a valid Vietnamese phone number")
    private String phone;

    private Gender gender;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;

    private String photoUrl;

    private LocalDate enrollmentDate;

    private StudentStatus status;

    // Flag to indicate whether to create a Keycloak login account for this student
    private Boolean createLoginAccount = true; // Default to true
}
