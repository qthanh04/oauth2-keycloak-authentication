package com.tool.oauth2keycloakauthentication.entity;

import com.tool.oauth2keycloakauthentication.entity.enums.Gender;
import com.tool.oauth2keycloakauthentication.entity.enums.StudentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing a Student in the system
 */
@Entity
@Table(name = "students", indexes = {
        @Index(name = "idx_students_code", columnList = "student_code"),
        @Index(name = "idx_students_email", columnList = "email"),
        @Index(name = "idx_students_keycloak_user_id", columnList = "keycloak_user_id"),
        @Index(name = "idx_students_active", columnList = "id", unique = false)
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class StudentEntity extends BaseEntity {

    /**
     * Keycloak User ID - links to authentication system
     * Nullable: not all students need authentication access
     */
    @Column(name = "user_id", length = 255, nullable = true)
    private String userId;

    /**
     * Keycloak User ID for student login
     * Links this student record to a Keycloak user in the student-management realm
     */
    @Column(name = "keycloak_user_id", unique = true, length = 255)
    private String keycloakUserId;

    /**
     * Keycloak username (usually lowercase student code)
     */
    @Column(name = "keycloak_username", length = 100)
    private String keycloakUsername;

    /**
     * Indicates whether this student has a login account in Keycloak
     */
    @Column(name = "has_login_account", nullable = false)
    private Boolean hasLoginAccount = false;

    @Column(name = "student_code", unique = true, nullable = false, length = 50)
    private String studentCode;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "email", unique = true, nullable = false, length = 255)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    private Gender gender;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StudentStatus status = StudentStatus.ACTIVE;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // Relationships
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StudentClassEntity> studentClasses;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GradeEntity> grades;

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    /**
     * Get full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
