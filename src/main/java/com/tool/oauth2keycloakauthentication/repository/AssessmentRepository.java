package com.tool.oauth2keycloakauthentication.repository;

import com.tool.oauth2keycloakauthentication.entity.AssessmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Assessment entity
 */
@Repository
public interface AssessmentRepository extends JpaRepository<AssessmentEntity, UUID> {

    /**
     * Find assessments by class ID
     */
    @Query("SELECT a FROM AssessmentEntity a " +
            "WHERE a.classEntity.id = :classId AND a.deletedAt IS NULL " +
            "ORDER BY a.createdAt ASC")
    List<AssessmentEntity> findByClassId(@Param("classId") UUID classId);

    /**
     * Find published assessments by class ID
     */
    @Query("SELECT a FROM AssessmentEntity a " +
            "WHERE a.classEntity.id = :classId " +
            "AND a.isPublished = true " +
            "AND a.deletedAt IS NULL " +
            "ORDER BY a.createdAt ASC")
    List<AssessmentEntity> findPublishedByClassId(@Param("classId") UUID classId);
}
