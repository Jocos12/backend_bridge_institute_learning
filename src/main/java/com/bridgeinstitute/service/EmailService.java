package com.bridgeinstitute.service;

import com.bridgeinstitute.entity.Notification;
import com.bridgeinstitute.entity.User;
import com.bridgeinstitute.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final NotificationRepository notificationRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Async
    public void sendWelcomeEmail(User user, String language) {
        boolean isFrench = "fr".equalsIgnoreCase(language);
        String subject = isFrench ? "Bienvenue au Bridge Institute / Welcome to Bridge Institute" : "Welcome to Bridge Institute";
        String body = isFrench ? getWelcomeBodyFrench(user) : getWelcomeBodyEnglish(user);

        sendAndStore(user, subject, body, Notification.NotificationType.WELCOME);
    }

    private String getWelcomeBodyEnglish(User user) {
        return String.format("""
                Dear %s %s,

                Welcome to The Bridge Institute Online Learning Platform!

                Your account has been successfully created. You can now:
                - Browse our courses
                - Enroll in training programs
                - Complete modules and take quizzes
                - Earn certificates upon completion

                Login at: %s

                Best regards,
                The Bridge Institute Team
                """, user.getFirstName(), user.getLastName(), frontendUrl);
    }

    private String getWelcomeBodyFrench(User user) {
        return String.format("""
                Cher/Chere %s %s,

                Bienvenue sur la plateforme d'apprentissage en ligne de The Bridge Institute!

                Votre compte a été créé avec succès. Vous pouvez maintenant:
                - Parcourir nos cours
                - Vous inscrire aux programmes de formation
                - Compléter les modules et passer les quiz
                - Obtenir des certificats à la fin

                Connectez-vous sur: %s

                Cordialement,
                L'équipe de The Bridge Institute
                """, user.getFirstName(), user.getLastName(), frontendUrl);
    }

    @Async
    public void sendFirstTimePasswordResetEmail(User user, String tempPassword) {
        String subject = "The Bridge Institute - Set Your Password";
        String body = String.format("""
                Dear %s %s,

                Your account has been created by an administrator at The Bridge Institute.

                For security, please reset your password on your first login.

                Login at: %s
                Use this temporary password: %s

                You will be prompted to set a new password after logging in.

                Best regards,
                The Bridge Institute Team
                """, user.getFirstName(), user.getLastName(), frontendUrl, tempPassword);
        sendAndStore(user, subject, body, Notification.NotificationType.PASSWORD_RESET);
    }

    @Async
    public void sendOtpEmail(String email, String otp, String language) {
        boolean isFrench = "fr".equalsIgnoreCase(language);
        String subject = isFrench ? "Votre code de vérification OTP" : "Your OTP Verification Code";
        String body = isFrench
                ? String.format("Votre code OTP est: %s. Valide pendant 10 minutes.", otp)
                : String.format("Your OTP code is: %s. Valid for 10 minutes.", otp);

        sendSimpleEmail(email, subject, body);
    }

    @Async
    public void sendPasswordResetOtp(String email, String otp, String language) {
        boolean isFrench = "fr".equalsIgnoreCase(language);
        String subject = isFrench ? "Réinitialisation de mot de passe" : "Password Reset";
        String body = isFrench
                ? String.format("Votre code pour réinitialiser le mot de passe: %s. Valide 10 minutes.", otp)
                : String.format("Your password reset code: %s. Valid for 10 minutes.", otp);

        sendSimpleEmail(email, subject, body);
    }

    @Async
    public void sendEnrollmentNotification(User user, String courseTitle, String language) {
        boolean isFrench = "fr".equalsIgnoreCase(language);
        String subject = isFrench ? "Inscription confirmée - " + courseTitle : "Enrollment Confirmed - " + courseTitle;
        String body = isFrench
                ? String.format("Bonjour %s, vous êtes inscrit au cours: %s", user.getFirstName(), courseTitle)
                : String.format("Hello %s, you are enrolled in: %s", user.getFirstName(), courseTitle);

        sendAndStore(user, subject, body, Notification.NotificationType.ENROLLMENT_CONFIRMATION);
    }

    @Async
    public void sendCertificateNotification(User user, String courseTitle, String certificateCode, String language) {
        boolean isFrench = "fr".equalsIgnoreCase(language);
        String subject = isFrench ? "Certificat délivré - " + courseTitle : "Certificate Issued - " + courseTitle;
        String body = isFrench
                ? String.format("Félicitations %s! Votre certificat (%s) pour %s est prêt.", user.getFirstName(), certificateCode, courseTitle)
                : String.format("Congratulations %s! Your certificate (%s) for %s is ready.", user.getFirstName(), certificateCode, courseTitle);

        sendAndStore(user, subject, body, Notification.NotificationType.CERTIFICATE_ISSUED);
    }

    @Async
    public void sendQuizResultNotification(User user, String quizTitle, double score, boolean passed, String language) {
        boolean isFrench = "fr".equalsIgnoreCase(language);
        String subject = isFrench ? "Résultat du quiz - " + quizTitle : "Quiz Result - " + quizTitle;
        String result = passed ? (isFrench ? "Réussi" : "Passed") : (isFrench ? "Échoué" : "Failed");
        String body = String.format(isFrench ? "Score: %.1f%% - %s" : "Score: %.1f%% - %s", score, result);

        sendAndStore(user, subject, body, Notification.NotificationType.QUIZ_RESULT);
    }

    public void sendSimpleEmail(String to, String subject, String body) {
        try {
            doSend(to, subject, body);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}", to, e);
        }
    }

    /** Sends email and throws on failure - use for testing. */
    public void sendEmailOrThrow(String to, String subject, String body) {
        doSend(to, subject, body);
    }

    private void doSend(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail != null ? fromEmail : "noreply@bridgeinstitute.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    private void sendAndStore(User user, String subject, String body, Notification.NotificationType type) {
        Notification notification = Notification.builder()
                .user(user)
                .subject(subject)
                .body(body)
                .type(type)
                .build();
        notificationRepository.save(notification);

        try {
            doSend(user.getEmail(), subject, body);
            notification.setSent(true);
            notification.setSentAt(java.time.LocalDateTime.now());
            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Failed to send notification to {}", user.getEmail(), e);
        }
    }
}
