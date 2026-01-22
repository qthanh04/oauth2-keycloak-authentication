package com.tool.oauth2keycloakauthentication.entity;

import com.tool.oauth2keycloakauthentication.entity.enums.AssessmentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CRITICAL ENTITY - Defines the grading structure for a class
 * This table was separated from Grades to normalize the data
 * 
 * Example: A class "MATH 101" has 3 assessments:
 * - Midterm Exam (weight: 0.3, max_score: 10.0)
 * - Final Exam (weight: 0.5, max_score: 10.0)
 * - Quiz (weight: 0.2, max_score: 10.0)
 * 
 * Benefits:
 * - Update weight once instead of N times (N = number of students)
 * - Control grade publishing per assessment
 * - Support complex grading schemes
 */
@Entity
@Table(name = "assessments", indexes = {
        @Index(name = "idx_assessments_class", columnList = "class_id"),
        @Index(name = "idx_assessments_active", columnList = "id", unique = false)
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private ClassEntity classEntity;

    @Column(name = "name", nullable = false, length = 200)
    private String name; // e.g., "Midterm Exam", "Final Exam", "Quiz 1"

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private AssessmentType type;

    /**
     * Weight of this assessment in the final grade (0.0 to 1.0)
     * Sum of all weights in a class should equal 1.0
     */
    @Column(name = "weight", nullable = false, precision = 3, scale = 2)
    private BigDecimal weight;

    /**
     * Maximum score for this assessment (e.g., 10.0, 100.0)
     */
    @Column(name = "max_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxScore;

    /**
     * Whether students can view their scores for this assessment
     */
    @Column(name = "is_published", nullable = false)
    private Boolean isPublished = false;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // Relationships
    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<GradeEntity> grades;

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
