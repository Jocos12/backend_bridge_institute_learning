package com.bridgeinstitute.service;

import com.bridgeinstitute.dto.course.*;
import com.bridgeinstitute.dto.quiz.QuizSummaryResponse;
import com.bridgeinstitute.entity.Course;
import com.bridgeinstitute.entity.ContentResource;
import com.bridgeinstitute.entity.Role;
import com.bridgeinstitute.entity.Unit;
import com.bridgeinstitute.entity.User;
import com.bridgeinstitute.exception.BadRequestException;
import com.bridgeinstitute.exception.ResourceNotFoundException;
import com.bridgeinstitute.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final UnitRepository unitRepository;
    private final ContentResourceRepository contentResourceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<CourseResponse> getPublishedCourses(String keyword, String category) {
        List<Course> courses;
        if (keyword != null && !keyword.isBlank()) {
            courses = courseRepository.searchPublishedCourses(keyword.trim());
        } else if (category != null && !category.isBlank()) {
            courses = courseRepository.findByCategoryAndPublishedTrue(category);
        } else {
            courses = courseRepository.findByPublishedTrueOrderByCreatedAtDesc();
        }
        return courses.stream().map(this::toCourseResponseSummary).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id, boolean adminView) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));

        if (!adminView && !course.getPublished()) {
            throw new ResourceNotFoundException("Course", id);
        }
        return toCourseResponseFull(course);
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        User creator = getCurrentUser();
        if (creator.getRole() != Role.ADMIN && creator.getRole() != Role.INSTRUCTOR) {
            throw new BadRequestException("Unauthorized to create courses");
        }

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .category(request.getCategory() != null ? request.getCategory() : "General")
                .published(request.getPublished() != null ? request.getPublished() : false)
                .createdBy(creator)
                .build();
        course = courseRepository.save(course);
        return toCourseResponseSummary(course);
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = getCourseAndCheckPermission(id);
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        if (request.getImageUrl() != null) course.setImageUrl(request.getImageUrl());
        if (request.getCategory() != null) course.setCategory(request.getCategory());
        if (request.getPublished() != null) course.setPublished(request.getPublished());
        course = courseRepository.save(course);
        return toCourseResponseFull(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        getCourseAndCheckPermission(id);
        courseRepository.deleteById(id);
    }

    // Module operations
    @Transactional
    public ModuleResponse addModule(Long courseId, ModuleRequest request) {
        Course course = getCourseAndCheckPermission(courseId);
        com.bridgeinstitute.entity.Module module = com.bridgeinstitute.entity.Module.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .course(course)
                .build();
        module = moduleRepository.save(module);
        return toModuleResponse(module);
    }

    @Transactional
    public ModuleResponse updateModule(Long moduleId, ModuleRequest request) {
        com.bridgeinstitute.entity.Module module = getModuleAndCheckPermission(moduleId);
        module.setTitle(request.getTitle());
        module.setDescription(request.getDescription());
        if (request.getOrderIndex() != null) module.setOrderIndex(request.getOrderIndex());
        module = moduleRepository.save(module);
        return toModuleResponse(module);
    }

    @Transactional
    public void deleteModule(Long moduleId) {
        getModuleAndCheckPermission(moduleId);
        moduleRepository.deleteById(moduleId);
    }

    // Unit operations
    @Transactional
    public UnitResponse addUnit(Long moduleId, UnitRequest request) {
        com.bridgeinstitute.entity.Module module = getModuleAndCheckPermission(moduleId);
        Unit unit = Unit.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .estimatedMinutes(request.getEstimatedMinutes() != null ? request.getEstimatedMinutes() : 10)
                .module(module)
                .build();
        unit = unitRepository.save(unit);
        return toUnitResponse(unit);
    }

    @Transactional
    public UnitResponse updateUnit(Long unitId, UnitRequest request) {
        Unit unit = getUnitAndCheckPermission(unitId);
        unit.setTitle(request.getTitle());
        unit.setContent(request.getContent());
        if (request.getOrderIndex() != null) unit.setOrderIndex(request.getOrderIndex());
        if (request.getEstimatedMinutes() != null) unit.setEstimatedMinutes(request.getEstimatedMinutes());
        unit = unitRepository.save(unit);
        return toUnitResponse(unit);
    }

    @Transactional
    public void deleteUnit(Long unitId) {
        getUnitAndCheckPermission(unitId);
        unitRepository.deleteById(unitId);
    }

    // Content Resource
    @Transactional
    public ContentResourceResponse addContentResource(Long unitId, ContentResourceRequest request) {
        Unit unit = getUnitAndCheckPermission(unitId);
        ContentResource resource = ContentResource.builder()
                .title(request.getTitle())
                .type(request.getType())
                .fileUrl(request.getFileUrl())
                .orderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0)
                .unit(unit)
                .build();
        resource = contentResourceRepository.save(resource);
        return toContentResourceResponse(resource);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new BadRequestException("User not found"));
    }

    private Course getCourseAndCheckPermission(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));
        User user = getCurrentUser();
        if (user.getRole() != Role.ADMIN && (course.getCreatedBy() == null || !course.getCreatedBy().getId().equals(user.getId()))) {
            throw new BadRequestException("Unauthorized to modify this course");
        }
        return course;
    }

    private com.bridgeinstitute.entity.Module getModuleAndCheckPermission(Long moduleId) {
        com.bridgeinstitute.entity.Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));
        getCourseAndCheckPermission(module.getCourse().getId());
        return module;
    }

    private Unit getUnitAndCheckPermission(Long unitId) {
        Unit unit = unitRepository.findById(unitId)
                .orElseThrow(() -> new ResourceNotFoundException("Unit", unitId));
        getModuleAndCheckPermission(unit.getModule().getId());
        return unit;
    }

    private CourseResponse toCourseResponseSummary(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .imageUrl(course.getImageUrl())
                .category(course.getCategory())
                .published(course.getPublished())
                .createdById(course.getCreatedBy() != null ? course.getCreatedBy().getId() : null)
                .createdByName(course.getCreatedBy() != null ? course.getCreatedBy().getFirstName() + " " + course.getCreatedBy().getLastName() : null)
                .moduleCount(course.getModules() != null ? course.getModules().size() : 0)
                .enrollmentCount((int) enrollmentRepository.countByCourseId(course.getId()))
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }

    private CourseResponse toCourseResponseFull(Course course) {
        CourseResponse response = toCourseResponseSummary(course);
        if (course.getModules() != null) {
            response.setModules(course.getModules().stream()
                    .map(this::toModuleResponse)
                    .collect(Collectors.toList()));
        }
        return response;
    }

    private ModuleResponse toModuleResponse(com.bridgeinstitute.entity.Module module) {
        List<UnitResponse> units = module.getUnits() != null
                ? module.getUnits().stream().map(this::toUnitResponse).collect(Collectors.toList())
                : List.of();
        List<QuizSummaryResponse> quizzes = module.getQuizzes() != null
                ? module.getQuizzes().stream().map(q -> QuizSummaryResponse.builder()
                .id(q.getId()).title(q.getTitle()).passingScore(q.getPassingScore())
                .timeLimitMinutes(q.getTimeLimitMinutes()).isFinalExam(q.getIsFinalExam()).build()).collect(Collectors.toList())
                : List.of();
        return ModuleResponse.builder()
                .id(module.getId())
                .title(module.getTitle())
                .description(module.getDescription())
                .orderIndex(module.getOrderIndex())
                .units(units)
                .quizzes(quizzes)
                .build();
    }

    private UnitResponse toUnitResponse(Unit unit) {
        List<ContentResourceResponse> resources = unit.getContentResources() != null
                ? unit.getContentResources().stream().map(this::toContentResourceResponse).collect(Collectors.toList())
                : List.of();
        return UnitResponse.builder()
                .id(unit.getId())
                .title(unit.getTitle())
                .content(unit.getContent())
                .orderIndex(unit.getOrderIndex())
                .estimatedMinutes(unit.getEstimatedMinutes())
                .contentResources(resources)
                .build();
    }

    private ContentResourceResponse toContentResourceResponse(ContentResource r) {
        return ContentResourceResponse.builder()
                .id(r.getId())
                .title(r.getTitle())
                .type(r.getType())
                .fileUrl(r.getFileUrl())
                .orderIndex(r.getOrderIndex())
                .build();
    }
}
