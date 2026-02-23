package com.bridgeinstitute.service;

import com.bridgeinstitute.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service for storing files on the filesystem.
 * Only metadata (paths) are stored in the database - file content stays on disk.
 */
@Service
@Slf4j
public class FileStorageService {

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".webp");

    @Value("${app.upload.dir:${user.home}/bridge-institute-uploads}")
    private String uploadBaseDir;

    @Value("${app.upload.profile.max-size:2097152}")
    private long maxProfileImageSize; // 2MB default

    /**
     * Stores a profile image on disk and returns the relative URL path.
     * Validates file type and size before saving.
     *
     * @param file     the multipart file to save
     * @param userId   user id for naming (helps with cleanup)
     * @return relative URL path e.g. /uploads/profiles/uuid.jpg
     */
    public String storeProfileImage(MultipartFile file, Long userId) {
        validateProfileImage(file);

        try {
            String extension = extractImageExtension(file.getOriginalFilename());
            String filename = "profile-" + userId + "-" + UUID.randomUUID().toString() + extension;
            Path storageDir = Paths.get(uploadBaseDir, "profiles");
            Files.createDirectories(storageDir);

            Path targetPath = storageDir.resolve(filename);
            file.transferTo(targetPath.toFile());

            return "/uploads/profiles/" + filename;
        } catch (IOException e) {
            log.error("Failed to store profile image for user {}", userId, e);
            throw new BadRequestException("Failed to save profile image");
        }
    }

    /**
     * Deletes an old profile image from disk when user uploads a new one.
     * Prevents accumulation of orphaned files.
     */
    public void deleteProfileImageIfExists(String profileImageUrl) {
        if (profileImageUrl == null || profileImageUrl.isBlank()) return;
        if (!profileImageUrl.startsWith("/uploads/profiles/")) return; // safety check

        try {
            String filename = profileImageUrl.substring(profileImageUrl.lastIndexOf("/") + 1);
            Path filePath = Paths.get(uploadBaseDir, "profiles", filename);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.debug("Deleted old profile image: {}", filename);
            }
        } catch (IOException e) {
            log.warn("Could not delete old profile image: {}", profileImageUrl, e);
        }
    }

    private void validateProfileImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("No file provided");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Invalid file type. Allowed: JPG, PNG, GIF, WEBP");
        }

        if (file.getSize() > maxProfileImageSize) {
            long maxMB = maxProfileImageSize / (1024 * 1024);
            throw new BadRequestException("File too large. Maximum size: " + maxMB + "MB");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            throw new BadRequestException("Invalid filename");
        }
        String ext = extractImageExtension(filename);
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(ext.toLowerCase())) {
            throw new BadRequestException("Invalid file extension. Allowed: .jpg, .jpeg, .png, .gif, .webp");
        }
    }

    private String extractImageExtension(String filename) {
        if (filename == null) return ".jpg";
        int dotIndex = filename.lastIndexOf(".");
        return dotIndex > 0 ? filename.substring(dotIndex) : ".jpg";
    }
}
