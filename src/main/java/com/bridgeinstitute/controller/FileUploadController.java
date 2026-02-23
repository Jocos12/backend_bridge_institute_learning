package com.bridgeinstitute.controller;

import com.bridgeinstitute.dto.common.ApiResponse;
import com.bridgeinstitute.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@Slf4j
public class FileUploadController {

    @Value("${app.upload.dir:${user.home}/bridge-institute-uploads}")
    private String uploadDir;

    @PostMapping("/content")
    public ResponseEntity<ApiResponse<String>> uploadContent(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String filename = UUID.randomUUID().toString() + extension;
            Path dir = Paths.get(uploadDir, "content");
            Files.createDirectories(dir);
            Path filePath = dir.resolve(filename);
            file.transferTo(filePath.toFile());
            String url = "/uploads/content/" + filename;
            return ResponseEntity.ok(ApiResponse.success("File uploaded", url));
        } catch (IOException e) {
            log.error("Upload failed", e);
            throw new BadRequestException("Failed to upload file");
        }
    }

    @PostMapping("/course-image")
    public ResponseEntity<ApiResponse<String>> uploadCourseImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String filename = "course-" + UUID.randomUUID().toString() + extension;
            Path dir = Paths.get(uploadDir, "courses");
            Files.createDirectories(dir);
            Path filePath = dir.resolve(filename);
            file.transferTo(filePath.toFile());
            String url = "/uploads/courses/" + filename;
            return ResponseEntity.ok(ApiResponse.success("Image uploaded", url));
        } catch (IOException e) {
            log.error("Upload failed", e);
            throw new BadRequestException("Failed to upload file");
        }
    }
}
