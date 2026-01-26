package com.tool.oauth2keycloakauthentication.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tool.oauth2keycloakauthentication.entity.enums.ClassStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing a Class in the system
 */
@Entity
@Table(name = "classes", indexes = {
        @Index(name = "idx_classes_code", columnList = "class_code"),
        @Index(name = "idx_classes_academic_year", columnList = "academic_year_id"),
        @Index(name = "idx_classes_semester", columnList = "semester_id"),
        @Index(name = "idx_classes_teacher", columnList = "teacher_id"),
        @Index(name = "idx_classes_active", columnList = "id", unique = false)
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ClassEntity extends BaseEntity {

    @Column(name = "class_code", unique = true, nullable = false, length = 50)
    private String classCode;

    @Column(name = "class_name", nullable = false, length = 200)
    private String className;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private TeacherEntity teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "academic_year_id", nullable = false)
    private AcademicYearEntity academicYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semester_id", nullable = false)
    private SemesterEntity semester;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "room_number", length = 50)
    private String roomNumber;

    /**
     * Schedule stored as JSONB for flexibility
     * Example format:
     * [
     * {
     * "dayOfWeek": "MONDAY",
     * "startTime": "08:00",
     * "endTime": "09:30",
     * "subject": "MATH"
     * }
     * ]
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "schedule", columnDefinition = "jsonb")
    private List<ScheduleSlot> schedule;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ClassStatus status = ClassStatus.OPEN;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // Relationships
    @OneToMany(mappedBy = "classEntity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StudentClassEntity> studentClasses;

    @OneToMany(mappedBy = "classEntity", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AssessmentEntity> assessments;

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    // Inner class for schedule structure
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ScheduleSlot {
        private String dayOfWeek; // MONDAY, TUESDAY, etc.
        private String startTime;
        private String endTime;
        private String subject;
        private String weekPattern; // ALL, ODD, EVEN, SPECIFIC
        private String effectiveFrom; // Start date
        private String effectiveTo; // End date
        private String room; // Room override
        private String note; // Additional notes
    }
}
