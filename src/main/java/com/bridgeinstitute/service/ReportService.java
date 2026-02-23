package com.bridgeinstitute.service;

import com.bridgeinstitute.dto.report.*;
import com.bridgeinstitute.entity.Role;
import com.bridgeinstitute.entity.User;
import com.bridgeinstitute.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final EnrollmentRepository enrollmentRepository;
    private final CertificateRepository certificateRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final UserRepository userRepository;
    private final EnrollmentService enrollmentService;
    private final CertificateService certificateService;

    @Transactional(readOnly = true)
    public AdminReportResponse getAdminReport() {
        User current = getCurrentUser();
        if (current.getRole() != Role.ADMIN) {
            throw new com.bridgeinstitute.exception.BadRequestException("Admin access required");
        }

        long totalEnrollments = enrollmentRepository.count();
        long totalCompleted = enrollmentRepository.findAll().stream()
                .filter(e -> e.getCompleted()).count();
        long totalCertificates = certificateRepository.count();

        Map<Long, Long> enrollmentsPerCourse = new HashMap<>();
        Map<Long, Long> completedPerCourse = new HashMap<>();
        Map<Long, Long> certificatesPerCourse = new HashMap<>();

        enrollmentRepository.findAll().forEach(e -> {
            Long cid = e.getCourse().getId();
            enrollmentsPerCourse.merge(cid, 1L, Long::sum);
            if (e.getCompleted()) completedPerCourse.merge(cid, 1L, Long::sum);
        });
        certificateRepository.findAll().forEach(c -> {
            Long cid = c.getCourse().getId();
            certificatesPerCourse.merge(cid, 1L, Long::sum);
        });

        List<TopScorerDto> topScorers = quizAttemptRepository.findAll().stream()
                .filter(a -> a.getQuiz().getIsFinalExam() && a.getPassed())
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .limit(10)
                .map(a -> TopScorerDto.builder()
                        .userId(a.getUser().getId())
                        .userName(a.getUser().getFirstName() + " " + a.getUser().getLastName())
                        .email(a.getUser().getEmail())
                        .courseId(a.getQuiz().getCourse().getId())
                        .courseTitle(a.getQuiz().getCourse().getTitle())
                        .score(a.getScore())
                        .build())
                .collect(Collectors.toList());

        return AdminReportResponse.builder()
                .totalEnrollments(totalEnrollments)
                .totalCompletedCourses(totalCompleted)
                .totalCertificatesIssued(totalCertificates)
                .enrollmentsPerCourse(enrollmentsPerCourse)
                .completedPerCourse(completedPerCourse)
                .certificatesPerCourse(certificatesPerCourse)
                .topScorers(topScorers)
                .build();
    }

    @Transactional(readOnly = true)
    public UserReportResponse getUserReport() {
        User user = getCurrentUser();
        var enrollments = enrollmentService.getMyEnrollments();
        var certificates = certificateService.getMyCertificates();
        var scores = quizAttemptRepository.findByUserId(user.getId()).stream()
                .map(a -> com.bridgeinstitute.dto.quiz.QuizAttemptResponse.builder()
                        .id(a.getId())
                        .quizId(a.getQuiz().getId())
                        .quizTitle(a.getQuiz().getTitle())
                        .score(a.getScore())
                        .passed(a.getPassed())
                        .timeSpentSeconds(a.getTimeSpentSeconds())
                        .submittedAt(a.getSubmittedAt())
                        .build())
                .collect(Collectors.toList());

        double overallProgress = enrollments.isEmpty() ? 0 :
                enrollments.stream().mapToDouble(e -> e.getProgressPercentage() != null ? e.getProgressPercentage() : 0).average().orElse(0);

        return UserReportResponse.builder()
                .myCourses(enrollments)
                .overallProgress(overallProgress)
                .myScores(scores)
                .myCertificates(certificates)
                .build();
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new com.bridgeinstitute.exception.BadRequestException("User not found"));
    }
}
