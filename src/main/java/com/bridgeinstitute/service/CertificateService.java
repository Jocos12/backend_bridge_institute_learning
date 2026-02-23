package com.bridgeinstitute.service;

import com.bridgeinstitute.dto.certificate.CertificateResponse;
import com.bridgeinstitute.entity.*;
import com.bridgeinstitute.exception.BadRequestException;
import com.bridgeinstitute.exception.ResourceNotFoundException;
import com.bridgeinstitute.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final EmailService emailService;

    @Value("${certificate.passing-grade:70}")
    private int passingGrade;

    @Value("${app.upload.dir:${user.home}/bridge-institute-uploads}")
    private String uploadDir;

    @Transactional(readOnly = true)
    public CertificateResponse getCertificate(Long certificateId) {
        Certificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate", certificateId));
        User current = getCurrentUser();
        if (!cert.getUser().getId().equals(current.getId()) && current.getRole() != Role.ADMIN) {
            throw new BadRequestException("Unauthorized");
        }
        return toCertificateResponse(cert);
    }

    @Transactional(readOnly = true)
    public CertificateResponse getCertificateByCode(String code) {
        Certificate cert = certificateRepository.findByCertificateCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found"));
        return toCertificateResponse(cert);
    }

    @Transactional(readOnly = true)
    public List<CertificateResponse> getMyCertificates() {
        User user = getCurrentUser();
        return certificateRepository.findByUserId(user.getId()).stream()
                .map(this::toCertificateResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CertificateResponse generateCertificate(Long userId, Long courseId) {
        User current = getCurrentUser();
        if (!current.getId().equals(userId) && current.getRole() != Role.ADMIN) {
            throw new BadRequestException("Unauthorized");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Course course = null;
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new BadRequestException("User not enrolled or course not found"));
        course = enrollment.getCourse();

        if (!enrollment.getCompleted()) {
            throw new BadRequestException("Course must be completed to receive certificate");
        }

        var finalAttempt = quizAttemptRepository.findLatestFinalExamAttempt(userId, courseId);
        if (finalAttempt.isEmpty()) {
            throw new BadRequestException("No final exam attempt found");
        }
        QuizAttempt attempt = finalAttempt.get();
        if (!attempt.getPassed() || attempt.getScore() < passingGrade) {
            throw new BadRequestException("Final exam must be passed with at least " + passingGrade + "%");
        }

        if (certificateRepository.findByUserIdAndCourseId(userId, courseId).isPresent()) {
            throw new BadRequestException("Certificate already issued");
        }

        String certificateCode = "BI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String pdfPath = generatePdf(user, course, attempt.getScore(), certificateCode);

        Certificate cert = Certificate.builder()
                .certificateCode(certificateCode)
                .studentName(user.getFirstName() + " " + user.getLastName())
                .courseTitle(course.getTitle())
                .completionDate(LocalDateTime.now())
                .finalScore(attempt.getScore())
                .pdfUrl(pdfPath)
                .user(user)
                .course(course)
                .build();
        cert = certificateRepository.save(cert);

        emailService.sendCertificateNotification(user, course.getTitle(), certificateCode,
                user.getPreferredLanguage() != null ? user.getPreferredLanguage() : "en");

        return toCertificateResponse(cert);
    }

    @Transactional
    public CertificateResponse autoGenerateIfEligible(Long userId, Long courseId) {
        if (certificateRepository.findByUserIdAndCourseId(userId, courseId).isPresent()) {
            return toCertificateResponse(certificateRepository.findByUserIdAndCourseId(userId, courseId).get());
        }
        try {
            return generateCertificate(userId, courseId);
        } catch (Exception e) {
            return null;
        }
    }

    private String generatePdf(User user, Course course, double score, String code) {
        try {
            Path dir = Paths.get(uploadDir, "certificates");
            Files.createDirectories(dir);
            String filename = "cert-" + code + ".pdf";
            Path filePath = dir.resolve(filename);

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, Files.newOutputStream(filePath));
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            Paragraph institute = new Paragraph("The Bridge Institute", titleFont);
            institute.setAlignment(Element.ALIGN_CENTER);
            institute.setSpacingAfter(10);
            document.add(institute);

            Paragraph certTitle = new Paragraph("Certificate of Completion", headerFont);
            certTitle.setAlignment(Element.ALIGN_CENTER);
            certTitle.setSpacingAfter(20);
            document.add(certTitle);

            Paragraph namePara = new Paragraph("This certifies that " + user.getFirstName() + " " + user.getLastName() + " has successfully completed the course:", normalFont);
            namePara.setAlignment(Element.ALIGN_CENTER);
            namePara.setSpacingAfter(5);
            document.add(namePara);

            Paragraph coursePara = new Paragraph(course.getTitle(), headerFont);
            coursePara.setAlignment(Element.ALIGN_CENTER);
            coursePara.setSpacingAfter(5);
            document.add(coursePara);

            Paragraph scorePara = new Paragraph("Final Score: " + String.format("%.1f", score) + "%", normalFont);
            scorePara.setAlignment(Element.ALIGN_CENTER);
            scorePara.setSpacingAfter(5);
            document.add(scorePara);

            Paragraph datePara = new Paragraph("Completion Date: " + LocalDateTime.now().toLocalDate(), normalFont);
            datePara.setAlignment(Element.ALIGN_CENTER);
            datePara.setSpacingAfter(5);
            document.add(datePara);

            Paragraph codePara = new Paragraph("Certificate Code: " + code, normalFont);
            codePara.setAlignment(Element.ALIGN_CENTER);
            codePara.setSpacingAfter(30);
            document.add(codePara);

            document.close();
            return "/certificates/" + filename;
        } catch (DocumentException | IOException e) {
            throw new RuntimeException("Failed to generate certificate PDF", e);
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new BadRequestException("User not found"));
    }

    private CertificateResponse toCertificateResponse(Certificate c) {
        return CertificateResponse.builder()
                .id(c.getId())
                .certificateCode(c.getCertificateCode())
                .studentName(c.getStudentName())
                .courseTitle(c.getCourseTitle())
                .completionDate(c.getCompletionDate())
                .finalScore(c.getFinalScore())
                .pdfUrl(c.getPdfUrl())
                .issuedAt(c.getIssuedAt())
                .build();
    }
}
