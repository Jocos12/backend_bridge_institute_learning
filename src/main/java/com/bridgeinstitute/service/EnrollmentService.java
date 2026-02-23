package com.bridgeinstitute.service;

import com.bridgeinstitute.dto.course.CourseResponse;
import com.bridgeinstitute.dto.enrollment.EnrollmentResponse;
import com.bridgeinstitute.dto.enrollment.ProgressResponse;
import com.bridgeinstitute.entity.*;
import com.bridgeinstitute.exception.BadRequestException;
import com.bridgeinstitute.exception.ResourceNotFoundException;
import com.bridgeinstitute.repository.*;
import com.bridgeinstitute.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final ProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final UnitRepository unitRepository;
    private final CourseService courseService;
    private final EmailService emailService;

    @Transactional
    public EnrollmentResponse enroll(Long courseId) {
        User user = getCurrentUser();
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));

        if (!course.getPublished()) {
            throw new BadRequestException("Course is not available for enrollment");
        }

        if (enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId)) {
            throw new BadRequestException("Already enrolled in this course");
        }

        Enrollment enrollment = Enrollment.builder()
                .user(user)
                .course(course)
                .completed(false)
                .build();
        enrollment = enrollmentRepository.save(enrollment);

        emailService.sendEnrollmentNotification(user, course.getTitle(), user.getPreferredLanguage() != null ? user.getPreferredLanguage() : "en");

        return toEnrollmentResponse(enrollment);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments() {
        User user = getCurrentUser();
        return enrollmentRepository.findByUserId(user.getId()).stream()
                .map(this::toEnrollmentResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EnrollmentResponse getEnrollment(Long enrollmentId) {
        Enrollment enrollment = getEnrollmentAndCheckUser(enrollmentId);
        return toEnrollmentResponse(enrollment);
    }

    @Transactional
    public ProgressResponse recordProgress(Long enrollmentId, Long unitId, Integer timeSpentSeconds) {
        Enrollment enrollment = getEnrollmentAndCheckUser(enrollmentId);
        Unit unit = unitRepository.findById(unitId)
                .orElseThrow(() -> new ResourceNotFoundException("Unit", unitId));

        if (!unit.getModule().getCourse().getId().equals(enrollment.getCourse().getId())) {
            throw new BadRequestException("Unit does not belong to enrolled course");
        }

        Progress progress = progressRepository.findByEnrollmentIdAndUnitId(enrollmentId, unitId)
                .orElse(Progress.builder()
                        .enrollment(enrollment)
                        .unit(unit)
                        .completed(false)
                        .timeSpentSeconds(0)
                        .build());

        progress.setCompleted(true);
        progress.setTimeSpentSeconds(progress.getTimeSpentSeconds() + (timeSpentSeconds != null ? timeSpentSeconds : 0));
        progress = progressRepository.save(progress);

        long totalUnits = enrollment.getCourse().getModules().stream()
                .mapToInt(m -> m.getUnits() != null ? m.getUnits().size() : 0)
                .sum();
        long completedUnits = progressRepository.countCompletedByEnrollmentId(enrollmentId);
        if (completedUnits >= totalUnits) {
            enrollment.setCompleted(true);
            enrollment.setCompletedAt(java.time.LocalDateTime.now());
            enrollmentRepository.save(enrollment);
        }

        return toProgressResponse(progress);
    }

    @Transactional(readOnly = true)
    public List<ProgressResponse> getProgress(Long enrollmentId) {
        Enrollment enrollment = getEnrollmentAndCheckUser(enrollmentId);
        return progressRepository.findByEnrollmentId(enrollmentId).stream()
                .map(this::toProgressResponse)
                .collect(Collectors.toList());
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new BadRequestException("User not found"));
    }

    private Enrollment getEnrollmentAndCheckUser(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));
        User user = getCurrentUser();
        if (!enrollment.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Unauthorized");
        }
        return enrollment;
    }

    private EnrollmentResponse toEnrollmentResponse(Enrollment e) {
        CourseResponse courseResp = courseService.getCourseById(e.getCourse().getId(), false);
        long totalUnits = e.getCourse().getModules().stream()
                .mapToInt(m -> m.getUnits() != null ? m.getUnits().size() : 0)
                .sum();
        long completed = progressRepository.countCompletedByEnrollmentId(e.getId());
        double progressPct = totalUnits > 0 ? (100.0 * completed / totalUnits) : 0;

        return EnrollmentResponse.builder()
                .id(e.getId())
                .userId(e.getUser().getId())
                .courseId(e.getCourse().getId())
                .course(courseResp)
                .completed(e.getCompleted())
                .completedAt(e.getCompletedAt())
                .progressPercentage(progressPct)
                .enrolledAt(e.getEnrolledAt())
                .build();
    }

    private ProgressResponse toProgressResponse(Progress p) {
        return ProgressResponse.builder()
                .id(p.getId())
                .unitId(p.getUnit().getId())
                .completed(p.getCompleted())
                .timeSpentSeconds(p.getTimeSpentSeconds())
                .startedAt(p.getStartedAt())
                .completedAt(p.getCompletedAt())
                .build();
    }
}
