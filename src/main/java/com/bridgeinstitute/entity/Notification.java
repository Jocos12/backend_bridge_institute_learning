package com.bridgeinstitute.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", indexes = {@Index(columnList = "user_id"), @Index(columnList = "sent")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(nullable = false)
    @Builder.Default
    private Boolean sent = false;

    private LocalDateTime sentAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum NotificationType {
        WELCOME,
        ENROLLMENT_CONFIRMATION,
        MODULE_COMPLETED,
        QUIZ_RESULT,
        CERTIFICATE_ISSUED,
        PASSWORD_RESET,
        OTP_VERIFICATION,
        COURSE_REMINDER
    }
}
