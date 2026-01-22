package com.tool.oauth2keycloakauthentication.repository;

import com.tool.oauth2keycloakauthentication.entity.AcademicYearEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Academic Year entity
 */
@Repository
public interface AcademicYearRepository extends JpaRepository<AcademicYearEntity, UUID> {

    /**
     * Find current academic year
     */
    @Query("SELECT a FROM AcademicYearEntity a WHERE a.isCurrent = true AND a.deletedAt IS NULL")
    Optional<AcademicYearEntity> findCurrent();

    /**
     * Find all academic years (excluding deleted)
     */
    List<AcademicYearEntity> findByDeletedAtIsNullOrderByYearDesc();

    /**
     * Find academic year by year
     */
    Optional<AcademicYearEntity> findByYearAndDeletedAtIsNull(Integer year);
}
