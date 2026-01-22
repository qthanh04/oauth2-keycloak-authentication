package com.tool.oauth2keycloakauthentication.repository;

import com.tool.oauth2keycloakauthentication.entity.SemesterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Semester entity
 */
@Repository
public interface SemesterRepository extends JpaRepository<SemesterEntity, UUID>, JpaSpecificationExecutor<SemesterEntity> {

    /**
     * Find current semester
     */
    @Query("SELECT s FROM SemesterEntity s WHERE s.isCurrent = true AND s.deletedAt IS NULL")
    Optional<SemesterEntity> findCurrent();

    /**
     * Find semesters by academic year
     */
    @Query("SELECT s FROM SemesterEntity s " +
            "WHERE s.academicYear.id = :academicYearId " +
            "AND s.deletedAt IS NULL " +
            "ORDER BY s.semesterNumber ASC")
    List<SemesterEntity> findByAcademicYearId(@Param("academicYearId") UUID academicYearId);

    /**
     * Find all semesters (excluding deleted)
     */
    List<SemesterEntity> findByDeletedAtIsNullOrderByCreatedAtDesc();
}
