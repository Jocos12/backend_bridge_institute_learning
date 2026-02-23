package com.bridgeinstitute.service;

import com.bridgeinstitute.dto.auth.*;
import com.bridgeinstitute.dto.user.UserResponse;
import com.bridgeinstitute.entity.Role;
import com.bridgeinstitute.entity.User;
import com.bridgeinstitute.exception.BadRequestException;
import com.bridgeinstitute.entity.LoginHistory;
import com.bridgeinstitute.repository.LoginHistoryRepository;
import com.bridgeinstitute.repository.UserRepository;
import com.bridgeinstitute.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final OtpService otpService;
    private final EmailService emailService;
    private final LoginHistoryRepository loginHistoryRepository;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.LEARNER)
                .verified(false)
                .preferredLanguage(request.getPreferredLanguage() != null ? request.getPreferredLanguage() : "en")
                .build();
        user = userRepository.save(user);

        String otp = otpService.generateAndSaveOtp(user.getEmail(), com.bridgeinstitute.entity.OtpVerification.OtpType.REGISTRATION);
        emailService.sendOtpEmail(user.getEmail(), otp, user.getPreferredLanguage());
        emailService.sendWelcomeEmail(user, user.getPreferredLanguage());

        return AuthResponse.builder()
                .requiresOtpVerification(true)
                .accessToken(null)
                .refreshToken(null)
                .expiresIn(0)
                .user(toUserResponse(user))
                .build();
    }

    @Transactional
    public AuthResponse verifyOtp(OtpVerifyRequest request) {
        boolean valid = otpService.verifyOtp(request.getEmail(), request.getOtp(), 
                com.bridgeinstitute.entity.OtpVerification.OtpType.REGISTRATION);

        if (!valid) {
            throw new BadRequestException("Invalid or expired OTP");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));
        user.setVerified(true);
        user = userRepository.save(user);

        var userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(), user.getPassword(),
                java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + user.getRole().name())));

        return buildAuthResponse(user, userDetails);
    }

    public AuthResponse login(LoginRequest request, String ipAddress, String userAgent) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (!user.getVerified()) {
            String otp = otpService.generateAndSaveOtp(user.getEmail(), 
                    com.bridgeinstitute.entity.OtpVerification.OtpType.REGISTRATION);
            emailService.sendOtpEmail(user.getEmail(), otp, user.getPreferredLanguage());
            return AuthResponse.builder()
                    .requiresOtpVerification(true)
                    .user(toUserResponse(user))
                    .build();
        }

        recordLogin(user, ipAddress, userAgent);
        return buildAuthResponse(user, (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal());
    }

    @Transactional
    public void recordLogin(User user, String ipAddress, String userAgent) {
        LoginHistory lh = LoginHistory.builder()
                .user(user)
                .ipAddress(ipAddress)
                .userAgent(userAgent != null && userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent)
                .build();
        loginHistoryRepository.save(lh);
    }

    public void requestPasswordReset(PasswordResetRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);
        if (user == null) return; // Don't reveal if email exists

        String otp = otpService.generateAndSaveOtp(request.getEmail(), 
                com.bridgeinstitute.entity.OtpVerification.OtpType.PASSWORD_RESET);
        emailService.sendPasswordResetOtp(request.getEmail(), otp, user != null ? user.getPreferredLanguage() : "en");
    }

    public void resendOtp(String email, com.bridgeinstitute.entity.OtpVerification.OtpType type) {
        User user = userRepository.findByEmail(email).orElse(null);
        String lang = user != null && user.getPreferredLanguage() != null ? user.getPreferredLanguage() : "en";
        String otp = otpService.generateAndSaveOtp(email, type);
        if (type == com.bridgeinstitute.entity.OtpVerification.OtpType.REGISTRATION) {
            emailService.sendOtpEmail(email, otp, lang);
        } else {
            emailService.sendPasswordResetOtp(email, otp, lang);
        }
    }

    @Transactional
    public void confirmPasswordReset(PasswordResetConfirmRequest request) {
        boolean valid = otpService.verifyOtp(request.getEmail(), request.getOtp(), 
                com.bridgeinstitute.entity.OtpVerification.OtpType.PASSWORD_RESET);

        if (!valid) {
            throw new BadRequestException("Invalid or expired OTP");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private AuthResponse buildAuthResponse(User user, org.springframework.security.core.userdetails.UserDetails userDetails) {
        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getJwtExpiration())
                .user(toUserResponse(user))
                .requiresOtpVerification(false)
                .build();
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .verified(user.getVerified())
                .preferredLanguage(user.getPreferredLanguage())
                .profileImageUrl(user.getProfileImageUrl())
                .requiresPasswordReset(user.getRequiresPasswordReset())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
