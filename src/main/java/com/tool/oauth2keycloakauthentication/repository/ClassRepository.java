package com.tool.oauth2keycloakauthentication.repository;

import com.tool.oauth2keycloakauthentication.entity.ClassEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Class entity
 */
@Repository
public interface ClassRepository extends JpaRepository<ClassEntity, UUID>, JpaSpecificationExecutor<ClassEntity> {

    /**
     * Find class by class code
     */
    Optional<ClassEntity> findByClassCodeAndDeletedAtIsNull(String classCode);

    /**
     * Find all classes with pagination (excluding deleted)
     */
    Page<ClassEntity> findByDeletedAtIsNull(Pageable pageable);

    /**
     * Find classes by academic year
     */
    List<ClassEntity> findByAcademicYear_IdAndDeletedAtIsNull(UUID academicYearId);

    /**
     * Find classes by semester
     */
    List<ClassEntity> findBySemester_IdAndDeletedAtIsNull(UUID semesterId);

    /**
     * Find classes by teacher
     */
    List<ClassEntity> findByTeacher_IdAndDeletedAtIsNull(UUID teacherId);

    /**
     * Prevent N+1: Find class by ID with teacher and students
     */
    @EntityGraph(attributePaths = { "teacher", "studentClasses", "studentClasses.student" })
    @Query("SELECT c FROM ClassEntity c WHERE c.id = :id AND c.deletedAt IS NULL")
    Optional<ClassEntity> findByIdWithDetails(@Param("id") UUID id);

    /**
     * Prevent N+1: Find all classes with teacher (for listing)
     */
    @EntityGraph(attributePaths = { "teacher", "academicYear", "semester" })
    @Query("SELECT c FROM ClassEntity c WHERE c.deletedAt IS NULL")
    List<ClassEntity> findAllWithBasicDetails();

    /**
     * Check if class code exists
     */
    boolean existsByClassCodeAndDeletedAtIsNull(String classCode);
}
