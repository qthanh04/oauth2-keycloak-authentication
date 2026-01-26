package com.tool.oauth2keycloakauthentication.repository;

import com.tool.oauth2keycloakauthentication.entity.GradeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Grade entity
 * Critical: Uses JOIN FETCH to prevent N+1 queries when loading related
 * entities
 */
@Repository
public interface GradeRepository extends JpaRepository<GradeEntity, UUID> {

    /**
     * Prevent N+1: Find grades by student ID with all related entities
     * Fetches student, assessment, and class in a single query
     */
    @Query("SELECT g FROM GradeEntity g " +
            "JOIN FETCH g.student s " +
            "JOIN FETCH g.assessment a " +
            "JOIN FETCH a.classEntity c " +
            "WHERE s.id = :studentId AND g.deletedAt IS NULL " +
            "ORDER BY g.createdAt DESC")
    List<GradeEntity> findByStudentIdWithDetails(@Param("studentId") UUID studentId);

    /**
     * Prevent N+1: Find grades by class ID with all related entities
     */
    @Query("SELECT g FROM GradeEntity g " +
            "JOIN FETCH g.student s " +
            "JOIN FETCH g.assessment a " +
            "JOIN FETCH a.classEntity c " +
            "WHERE c.id = :classId AND g.deletedAt IS NULL " +
            "ORDER BY s.lastName, s.firstName")
    List<GradeEntity> findByClassIdWithDetails(@Param("classId") UUID classId);

    /**
     * Prevent N+1: Find grades by assessment ID with student details
     */
    @Query("SELECT g FROM GradeEntity g " +
            "JOIN FETCH g.student s " +
            "JOIN FETCH g.assessment a " +
            "JOIN FETCH a.classEntity c " +
            "WHERE a.id = :assessmentId AND g.deletedAt IS NULL " +
            "ORDER BY s.lastName, s.firstName")
    List<GradeEntity> findByAssessmentIdWithDetails(@Param("assessmentId") UUID assessmentId);

    /**
     * Find grade by student and assessment (for checking duplicates)
     */
    @Query("SELECT g FROM GradeEntity g " +
            "WHERE g.student.id = :studentId " +
            "AND g.assessment.id = :assessmentId " +
            "AND g.deletedAt IS NULL")
    GradeEntity findByStudentIdAndAssessmentId(
            @Param("studentId") UUID studentId,
            @Param("assessmentId") UUID assessmentId);

    /**
     * Check if grade exists for student and assessment
     */
    boolean existsByStudent_IdAndAssessment_IdAndDeletedAtIsNull(UUID studentId, UUID assessmentId);
}
