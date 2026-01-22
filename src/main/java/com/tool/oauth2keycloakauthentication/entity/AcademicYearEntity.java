package com.tool.oauth2keycloakauthentication.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing an Academic Year in the system
 * Example: "Academic Year 2024-2025" (Sept 2024 - June 2025)
 */
@Entity
@Table(name = "academic_years")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AcademicYearEntity extends BaseEntity {

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /**
     * Only one academic year can be current at a time
     * Enforced by partial unique index: idx_only_one_current_year
     */
    @Column(name = "is_current", nullable = false)
    private Boolean isCurrent = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt; // Soft delete

    // Relationships
    @OneToMany(mappedBy = "academicYear", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SemesterEntity> semesters;

    @OneToMany(mappedBy = "academicYear", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ClassEntity> classes;

    /**
     * Soft delete method
     */
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    /**
     * Check if the record is deleted
     */
    public boolean isDeleted() {
        return deletedAt != null;
    }
}
