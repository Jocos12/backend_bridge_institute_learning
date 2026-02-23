package com.bridgeinstitute.controller;

import com.bridgeinstitute.dto.common.ApiResponse;
import com.bridgeinstitute.entity.OtpVerification;
import com.bridgeinstitute.entity.Role;
import com.bridgeinstitute.exception.BadRequestException;
import com.bridgeinstitute.repository.UserRepository;
import com.bridgeinstitute.service.EmailService;
import com.bridgeinstitute.service.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * Admin-only endpoint to test email and OTP.
 * POST /api/admin/test-email?to=your@email.com
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class TestEmailController {

    private final EmailService emailService;
    private final OtpService otpService;
    private final UserRepository userRepository;

    @PostMapping("/test-email")
    public ApiResponse<String> testEmail(@RequestParam String to) {
        ensureAdmin();
        try {
            emailService.sendEmailOrThrow(to, "Bridge Institute - Test Email",
                    "This is a test email. If you receive this, your email configuration is working.");
            return ApiResponse.success("Test email sent to " + to);
        } catch (Exception e) {
            throw new BadRequestException("Email failed: " + e.getMessage());
        }
    }

    @PostMapping("/test-otp")
    public ApiResponse<String> testOtp(@RequestParam String email) {
        ensureAdmin();
        String otp = otpService.generateAndSaveOtp(email, OtpVerification.OtpType.REGISTRATION);
        emailService.sendOtpEmail(email, otp, "en");
        return ApiResponse.success("OTP sent to " + email + " (code: " + otp + " for testing)");
    }

    private void ensureAdmin() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        userRepository.findByEmail(email)
                .filter(u -> u.getRole() == Role.ADMIN)
                .orElseThrow(() -> new BadRequestException("Admin access required"));
    }
}
