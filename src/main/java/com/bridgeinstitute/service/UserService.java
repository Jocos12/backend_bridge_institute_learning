package com.bridgeinstitute.service;

import com.bridgeinstitute.dto.user.UserResponse;
import com.bridgeinstitute.dto.user.UserUpdateRequest;
import com.bridgeinstitute.entity.User;
import com.bridgeinstitute.exception.BadRequestException;
import com.bridgeinstitute.exception.ResourceNotFoundException;
import com.bridgeinstitute.repository.UserRepository;
import com.bridgeinstitute.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        User user = getCurrentUser();
        return toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User current = getCurrentUser();
        if (!current.getId().equals(id) && current.getRole() != com.bridgeinstitute.entity.Role.ADMIN) {
            throw new BadRequestException("Unauthorized");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return toUserResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(UserUpdateRequest request) {
        User user = getCurrentUser();
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPreferredLanguage() != null) user.setPreferredLanguage(request.getPreferredLanguage());
        user = userRepository.save(user);
        return toUserResponse(user);
    }

    @Transactional
    public UserResponse updateProfilePhoto(MultipartFile file) {
        User user = getCurrentUser();
        String oldProfileUrl = user.getProfileImageUrl();

        String newProfileUrl = fileStorageService.storeProfileImage(file, user.getId());
        user.setProfileImageUrl(newProfileUrl);
        user = userRepository.save(user);

        fileStorageService.deleteProfileImageIfExists(oldProfileUrl);

        return toUserResponse(user);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email).orElseThrow(() -> new BadRequestException("User not found"));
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
                .createdAt(user.getCreatedAt())
                .build();
    }
}
