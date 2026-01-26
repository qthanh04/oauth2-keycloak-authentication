package com.tool.oauth2keycloakauthentication.service.impl;

import com.tool.oauth2keycloakauthentication.dto.request.BulkEnrollRequest;
import com.tool.oauth2keycloakauthentication.dto.request.CreateClassRequest;
import com.tool.oauth2keycloakauthentication.dto.response.BulkOperationResponse;
import com.tool.oauth2keycloakauthentication.dto.response.ClassResponse;
import com.tool.oauth2keycloakauthentication.dto.response.StudentResponse;
import com.tool.oauth2keycloakauthentication.entity.AcademicYearEntity;
import com.tool.oauth2keycloakauthentication.entity.ClassEntity;
import com.tool.oauth2keycloakauthentication.entity.SemesterEntity;
import com.tool.oauth2keycloakauthentication.entity.StudentClassEntity;
import com.tool.oauth2keycloakauthentication.entity.StudentEntity;
import com.tool.oauth2keycloakauthentication.entity.TeacherEntity;
import com.tool.oauth2keycloakauthentication.exception.DuplicateResourceException;
import com.tool.oauth2keycloakauthentication.exception.ResourceNotFoundException;
import com.tool.oauth2keycloakauthentication.exception.ValidationException;
import com.tool.oauth2keycloakauthentication.repository.AcademicYearRepository;
import com.tool.oauth2keycloakauthentication.repository.ClassRepository;
import com.tool.oauth2keycloakauthentication.repository.SemesterRepository;
import com.tool.oauth2keycloakauthentication.repository.StudentRepository;
import com.tool.oauth2keycloakauthentication.repository.TeacherRepository;
import com.tool.oauth2keycloakauthentication.service.IClassService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Class service implementation with enrollment management
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClassServiceImpl implements IClassService {

        private final ClassRepository classRepository;
        private final TeacherRepository teacherRepository;
        private final StudentRepository studentRepository;
        private final AcademicYearRepository academicYearRepository;
        private final SemesterRepository semesterRepository;
        private final ModelMapper modelMapper;

        @Override
        @Transactional
        public ClassResponse create(CreateClassRequest request) {
                log.info("[ClassServiceImpl.create] Creating class: {}", request.getClassCode());

                // Check duplicate class code
                if (classRepository.existsByClassCodeAndDeletedAtIsNull(request.getClassCode())) {
                        log.error("[ClassServiceImpl.create] Duplicate class code: {}", request.getClassCode());
                        throw new DuplicateResourceException("Class", "classCode", request.getClassCode());
                }

                // Validate teacher exists
                TeacherEntity teacher = teacherRepository.findById(request.getTeacherId())
                                .orElseThrow(() -> new ResourceNotFoundException("Teacher", "id",
                                                request.getTeacherId()));

                // Validate academic year exists
                AcademicYearEntity academicYear = academicYearRepository.findById(request.getAcademicYearId())
                                .orElseThrow(() -> new ResourceNotFoundException("AcademicYear", "id",
                                                request.getAcademicYearId()));

                // Validate semester exists
                SemesterEntity semester = semesterRepository.findById(request.getSemesterId())
                                .orElseThrow(() -> new ResourceNotFoundException("Semester", "id",
                                                request.getSemesterId()));

                ClassEntity entity = modelMapper.map(request, ClassEntity.class);
                entity.setTeacher(teacher);
                entity.setAcademicYear(academicYear);
                entity.setSemester(semester);

                ClassEntity saved = classRepository.save(entity);
                log.info("[ClassServiceImpl.create] Class created successfully with ID: {}", saved.getId());

                return modelMapper.map(saved, ClassResponse.class);
        }

        @Override
        @Transactional
        public ClassResponse update(UUID id, CreateClassRequest request) {
                log.info("[ClassServiceImpl.update] Updating class ID: {}", id);

                ClassEntity existing = classRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", id));

                // Check duplicate class code if changed
                if (request.getClassCode() != null && !request.getClassCode().equals(existing.getClassCode())) {
                        if (classRepository.existsByClassCodeAndDeletedAtIsNull(request.getClassCode())) {
                                throw new DuplicateResourceException("Class", "classCode", request.getClassCode());
                        }
                        existing.setClassCode(request.getClassCode());
                }

                if (request.getClassName() != null)
                        existing.setClassName(request.getClassName());
                if (request.getCapacity() != null)
                        existing.setCapacity(request.getCapacity());
                if (request.getRoomNumber() != null)
                        existing.setRoomNumber(request.getRoomNumber());

                if (request.getSchedule() != null) {
                        // Convert DTO schedule to entity schedule
                        List<ClassEntity.ScheduleSlot> slots = request.getSchedule().stream()
                                        .map(dto -> ClassEntity.ScheduleSlot.builder()
                                                        .dayOfWeek(dto.getDayOfWeek())
                                                        .startTime(dto.getStartTime())
                                                        .endTime(dto.getEndTime())
                                                        .subject(dto.getSubject())
                                                        .build())
                                        .toList();
                        existing.setSchedule(slots);
                }

                if (request.getTeacherId() != null) {
                        TeacherEntity teacher = teacherRepository.findById(request.getTeacherId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Teacher", "id",
                                                        request.getTeacherId()));
                        existing.setTeacher(teacher);
                }

                ClassEntity updated = classRepository.save(existing);
                log.info("[ClassServiceImpl.update] Class updated successfully: {}", id);

                return modelMapper.map(updated, ClassResponse.class);
        }

        @Override
        @Transactional
        public void delete(UUID id) {
                log.info("[ClassServiceImpl.delete] Deleting class ID: {}", id);

                ClassEntity classEntity = classRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", id));

                classEntity.softDelete();
                classRepository.save(classEntity);

                log.info("[ClassServiceImpl.delete] Class deleted: {}", id);
        }

        @Override
        @Transactional(readOnly = true)
        public ClassResponse findById(UUID id) {
                log.info("[ClassServiceImpl.findById] Finding class: {}", id);

                // Use EntityGraph query to prevent N+1
                ClassEntity classEntity = classRepository.findByIdWithDetails(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", id));

                if (classEntity.isDeleted()) {
                        throw new ResourceNotFoundException("Class", "id", id);
                }

                return modelMapper.map(classEntity, ClassResponse.class);
        }

        @Override
        @Transactional(readOnly = true)
        public Page<ClassResponse> findAll(UUID academicYearId, UUID semesterId, Pageable pageable) {
                log.info("[ClassServiceImpl.findAll] Finding classes - academicYear: {}, semester: {}",
                                academicYearId, semesterId);

                Page<ClassEntity> page;

                if (academicYearId != null && semesterId != null) {
                        // Filter by both
                        page = classRepository.findAll(
                                        (root, query, cb) -> cb.and(
                                                        cb.equal(root.get("academicYear").get("id"), academicYearId),
                                                        cb.equal(root.get("semester").get("id"), semesterId),
                                                        cb.isNull(root.get("deletedAt"))),
                                        pageable);
                } else if (academicYearId != null) {
                        page = classRepository.findAll(
                                        (root, query, cb) -> cb.and(
                                                        cb.equal(root.get("academicYear").get("id"), academicYearId),
                                                        cb.isNull(root.get("deletedAt"))),
                                        pageable);
                } else if (semesterId != null) {
                        page = classRepository.findAll(
                                        (root, query, cb) -> cb.and(
                                                        cb.equal(root.get("semester").get("id"), semesterId),
                                                        cb.isNull(root.get("deletedAt"))),
                                        pageable);
                } else {
                        page = classRepository.findByDeletedAtIsNull(pageable);
                }

                log.info("[ClassServiceImpl.findAll] Found {} classes", page.getTotalElements());

                return page.map(entity -> modelMapper.map(entity, ClassResponse.class));
        }

        @Override
        @Transactional(readOnly = true)
        public List<StudentResponse> getStudentsInClass(UUID classId) {
                log.info("[ClassServiceImpl.getStudentsInClass] Getting students for class: {}", classId);

                // Use EntityGraph to prevent N+1
                ClassEntity classEntity = classRepository.findByIdWithDetails(classId)
                                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", classId));

                List<StudentResponse> students = classEntity.getStudentClasses().stream()
                                .filter(sc -> sc.getStudent().getDeletedAt() == null && sc.getDeletedAt() == null)
                                .map(sc -> {
                                        StudentResponse response = modelMapper.map(sc.getStudent(),
                                                        StudentResponse.class);
                                        response.setFullName(sc.getStudent().getFullName());
                                        return response;
                                })
                                .toList();

                log.info("[ClassServiceImpl.getStudentsInClass] Found {} students", students.size());

                return students;
        }

        @Override
        @Transactional
        public BulkOperationResponse bulkEnroll(UUID classId, BulkEnrollRequest request) {
                log.info("[ClassServiceImpl.bulkEnroll] Enrolling {} students in class: {}",
                                request.getStudentIds().size(), classId);

                ClassEntity classEntity = classRepository.findById(classId)
                                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", classId));

                List<BulkOperationResponse.BulkError> errors = new ArrayList<>();
                int successCount = 0;
                int failureCount = 0;

                for (UUID studentId : request.getStudentIds()) {
                        try {
                                // Calculate current enrollment dynamically
                                long currentEnrollment = classEntity.getStudentClasses().stream()
                                                .filter(sc -> sc.getDeletedAt() == null)
                                                .count();

                                // Check capacity
                                if (classEntity.getCapacity() != null
                                                && currentEnrollment >= classEntity.getCapacity()) {
                                        errors.add(BulkOperationResponse.BulkError.builder()
                                                        .identifier(studentId.toString())
                                                        .reason("Class is at full capacity")
                                                        .build());
                                        failureCount++;
                                        continue;
                                }

                                StudentEntity student = studentRepository.findById(studentId)
                                                .orElseThrow(() -> new ResourceNotFoundException("Student", "id",
                                                                studentId));

                                // Check if already enrolled
                                boolean alreadyEnrolled = classEntity.getStudentClasses().stream()
                                                .anyMatch(sc -> sc.getStudent().getId().equals(studentId)
                                                                && sc.getDeletedAt() == null);

                                if (alreadyEnrolled) {
                                        errors.add(BulkOperationResponse.BulkError.builder()
                                                        .identifier(student.getStudentCode())
                                                        .reason("Already enrolled")
                                                        .build());
                                        failureCount++;
                                        continue;
                                }

                                StudentClassEntity enrollment = new StudentClassEntity();
                                enrollment.setStudent(student);
                                enrollment.setClassEntity(classEntity);

                                classEntity.getStudentClasses().add(enrollment);
                                successCount++;

                        } catch (Exception e) {
                                log.error("[ClassServiceImpl.bulkEnroll] Error enrolling student: {}", studentId, e);
                                errors.add(BulkOperationResponse.BulkError.builder()
                                                .identifier(studentId.toString())
                                                .reason(e.getMessage())
                                                .build());
                                failureCount++;
                        }
                }

                classRepository.save(classEntity);

                log.info("[ClassServiceImpl.bulkEnroll] Bulk enroll completed - success: {}, failed: {}",
                                successCount, failureCount);

                return BulkOperationResponse.builder()
                                .totalRows(request.getStudentIds().size())
                                .successCount(successCount)
                                .failureCount(failureCount)
                                .errors(errors)
                                .build();
        }

        @Override
        @Transactional
        public void removeStudent(UUID classId, UUID studentId) {
                log.info("[ClassServiceImpl.removeStudent] Removing student: {} from class: {}",
                                studentId, classId);

                ClassEntity classEntity = classRepository.findByIdWithDetails(classId)
                                .orElseThrow(() -> new ResourceNotFoundException("Class", "id", classId));

                StudentClassEntity enrollment = classEntity.getStudentClasses().stream()
                                .filter(sc -> sc.getStudent().getId().equals(studentId) && sc.getDeletedAt() == null)
                                .findFirst()
                                .orElseThrow(() -> new ValidationException("Student is not enrolled in this class"));

                enrollment.softDelete();

                classRepository.save(classEntity);

                log.info("[ClassServiceImpl.removeStudent] Student removed successfully");
        }

        @Override
        @Transactional(readOnly = true)
        public List<ClassResponse> findByStudentId(UUID studentId) {
                log.info("[ClassServiceImpl.findByStudentId] Finding classes for student: {}", studentId);

                List<ClassEntity> classes = classRepository.findByStudentIdWithDetails(studentId);

                log.info("[ClassServiceImpl.findByStudentId] Found {} classes", classes.size());

                return classes.stream()
                                .map(ClassResponse::fromEntity)
                                .toList();
        }
}
