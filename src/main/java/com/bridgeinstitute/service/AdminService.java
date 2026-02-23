package com.bridgeinstitute.service;

import com.bridgeinstitute.dto.admin.CreateUserRequest;
import com.bridgeinstitute.dto.admin.LoginHistoryResponse;
import com.bridgeinstitute.dto.user.UserResponse;
import com.bridgeinstitute.entity.LoginHistory;
import com.bridgeinstitute.entity.Role;
import com.bridgeinstitute.entity.User;
import com.bridgeinstitute.exception.BadRequestException;
import com.bridgeinstitute.repository.LoginHistoryRepository;
import com.bridgeinstitute.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        User current = getCurrentAdmin();
        return userRepository.findAll().stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        getCurrentAdmin();
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        String tempPassword = request.getPassword();
        if (tempPassword == null || tempPassword.isBlank()) {
            tempPassword = UUID.randomUUID().toString().substring(0, 12);
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(tempPassword))
                .role(request.getRole())
                .verified(true)
                .requiresPasswordReset(true)
                .preferredLanguage("en")
                .build();
        user = userRepository.save(user);

        emailService.sendFirstTimePasswordResetEmail(user, tempPassword);

        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public List<LoginHistoryResponse> getLastLogins(int limit) {
        getCurrentAdmin();
        return loginHistoryRepository.findLastLogins(PageRequest.of(0, limit))
                .stream()
                .map(this::toLoginHistoryResponse)
                .collect(Collectors.toList());
    }

    private User getCurrentAdmin() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new BadRequestException("User not found"));
        if (user.getRole() != Role.ADMIN) {
            throw new BadRequestException("Admin access required");
        }
        return user;
    }

    private UserResponse toUserResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .email(u.getEmail())
                .role(u.getRole())
                .verified(u.getVerified())
                .preferredLanguage(u.getPreferredLanguage())
                .profileImageUrl(u.getProfileImageUrl())
                .requiresPasswordReset(u.getRequiresPasswordReset())
                .createdAt(u.getCreatedAt())
                .build();
    }

    private LoginHistoryResponse toLoginHistoryResponse(LoginHistory lh) {
        return LoginHistoryResponse.builder()
                .id(lh.getId())
                .userId(lh.getUser().getId())
                .userName(lh.getUser().getFirstName() + " " + lh.getUser().getLastName())
                .email(lh.getUser().getEmail())
                .profileImageUrl(lh.getUser().getProfileImageUrl())
                .ipAddress(lh.getIpAddress())
                .loginAt(lh.getLoginAt())
                .build();
    }
}
