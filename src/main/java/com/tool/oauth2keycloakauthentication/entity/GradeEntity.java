package com.tool.oauth2keycloakauthentication.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity representing individual student grades
 * Linked to Assessment (structure) and Student (who received the grade)
 * 
 * Example:
 * - Student A, Midterm Math 101: score = 8.5
 * - Student A, Final Math 101: score = 9.0
 * 
 * Final grade calculation:
 * GPA = (8.5 * 0.3 + 9.0 * 0.5 + ...) / 10
 */
@Entity
@Table(name = "grades", indexes = {
        @Index(name = "idx_grades_assessment", columnList = "assessment_id"),
        @Index(name = "idx_grades_student", columnList = "student_id"),
        @Index(name = "idx_grades_student_assessment", columnList = "student_id, assessment_id")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class GradeEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private AssessmentEntity assessment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentEntity student;

    /**
     * Actual score received by the student
     */
    @Column(name = "score", nullable = false, precision = 5, scale = 2)
    private BigDecimal score;

    /**
     * Teacher's comments/notes on this grade
     */
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        if (gradedAt == null) {
            gradedAt = LocalDateTime.now();
        }
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    /**
     * Calculate normalized score (0-10 scale)
     * normalized = (score / max_score) * 10
     */
    public BigDecimal getNormalizedScore() {
        if (assessment != null && assessment.getMaxScore() != null) {
            return score.divide(assessment.getMaxScore(), 2, BigDecimal.ROUND_HALF_UP)
                    .multiply(BigDecimal.TEN);
        }
        return score;
    }

    /**
     * Calculate weighted score for GPA calculation
     * weighted = (score / max_score) * weight * 10
     */
    public BigDecimal getWeightedScore() {
        if (assessment != null && assessment.getMaxScore() != null && assessment.getWeight() != null) {
            return score.divide(assessment.getMaxScore(), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(assessment.getWeight())
                    .multiply(BigDecimal.TEN);
        }
        return BigDecimal.ZERO;
    }
}
