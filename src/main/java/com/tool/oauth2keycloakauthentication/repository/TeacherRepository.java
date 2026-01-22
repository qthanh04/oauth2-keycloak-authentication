package com.tool.oauth2keycloakauthentication.repository;

import com.tool.oauth2keycloakauthentication.entity.TeacherEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Teacher entity
 */
@Repository
public interface TeacherRepository extends JpaRepository<TeacherEntity, UUID>, JpaSpecificationExecutor<TeacherEntity> {

    /**
     * Find teacher by teacher code
     */
    Optional<TeacherEntity> findByTeacherCodeAndDeletedAtIsNull(String teacherCode);

    /**
     * Find teacher by email
     */
    Optional<TeacherEntity> findByEmailAndDeletedAtIsNull(String email);

    /**
     * Find teachers by department
     */
    List<TeacherEntity> findByDepartmentAndDeletedAtIsNull(String department);

    /**
     * Find all teachers with pagination (excluding deleted)
     */
    Page<TeacherEntity> findByDeletedAtIsNull(Pageable pageable);

    /**
     * Check if teacher code exists
     */
    boolean existsByTeacherCodeAndDeletedAtIsNull(String teacherCode);

    /**
     * Check if email exists
     */
    boolean existsByEmailAndDeletedAtIsNull(String email);
}
