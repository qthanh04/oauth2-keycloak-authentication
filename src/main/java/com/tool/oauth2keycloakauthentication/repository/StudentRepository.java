package com.tool.oauth2keycloakauthentication.repository;

import com.tool.oauth2keycloakauthentication.entity.StudentEntity;
import com.tool.oauth2keycloakauthentication.entity.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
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
 * Repository for Student entity
 * Uses JpaSpecificationExecutor for dynamic filtering
 */
@Repository
public interface StudentRepository extends JpaRepository<StudentEntity, UUID>, JpaSpecificationExecutor<StudentEntity> {

    /**
     * Find student by student code
     */
    Optional<StudentEntity> findByStudentCodeAndDeletedAtIsNull(String studentCode);

    /**
     * Find student by email
     */
    Optional<StudentEntity> findByEmailAndDeletedAtIsNull(String email);

    /**
     * Find student by Keycloak User ID
     */
    Optional<StudentEntity> findByKeycloakUserIdAndDeletedAtIsNull(String keycloakUserId);

    /**
     * Find all students with pagination (excluding deleted)
     */
    Page<StudentEntity> findByDeletedAtIsNull(Pageable pageable);

    /**
     * Find students by status
     */
    Page<StudentEntity> findByStatusAndDeletedAtIsNull(StudentStatus status, Pageable pageable);

    /**
     * Prevent N+1: Find all students with their classes using EntityGraph
     * This will fetch studentClasses and related classEntity in a single query
     */
    @EntityGraph(attributePaths = { "studentClasses", "studentClasses.classEntity" })
    @Query("SELECT s FROM StudentEntity s WHERE s.deletedAt IS NULL")
    List<StudentEntity> findAllWithClasses();

    /**
     * Prevent N+1: Find student by ID with classes
     */
    @EntityGraph(attributePaths = { "studentClasses", "studentClasses.classEntity" })
    @Query("SELECT s FROM StudentEntity s WHERE s.id = :id AND s.deletedAt IS NULL")
    Optional<StudentEntity> findByIdWithClasses(@Param("id") UUID id);

    /**
     * Count students by status
     */
    long countByStatusAndDeletedAtIsNull(StudentStatus status);

    /**
     * Check if student code exists
     */
    boolean existsByStudentCodeAndDeletedAtIsNull(String studentCode);

    /**
     * Check if email exists
     */
    boolean existsByEmailAndDeletedAtIsNull(String email);
}
