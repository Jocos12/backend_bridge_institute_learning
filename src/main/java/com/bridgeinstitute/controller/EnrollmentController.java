package com.bridgeinstitute.controller;

import com.bridgeinstitute.dto.common.ApiResponse;
import com.bridgeinstitute.dto.enrollment.EnrollmentResponse;
import com.bridgeinstitute.dto.enrollment.ProgressResponse;
import com.bridgeinstitute.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/courses/{courseId}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Enrolled successfully", enrollmentService.enroll(courseId)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getMyEnrollments() {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getMyEnrollments()));
    }

    @GetMapping("/{enrollmentId}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> getEnrollment(@PathVariable Long enrollmentId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getEnrollment(enrollmentId)));
    }

    @PostMapping("/{enrollmentId}/progress")
    public ResponseEntity<ApiResponse<ProgressResponse>> recordProgress(
            @PathVariable Long enrollmentId,
            @RequestParam Long unitId,
            @RequestParam(required = false) Integer timeSpentSeconds) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.recordProgress(enrollmentId, unitId, timeSpentSeconds)));
    }

    @GetMapping("/{enrollmentId}/progress")
    public ResponseEntity<ApiResponse<List<ProgressResponse>>> getProgress(@PathVariable Long enrollmentId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getProgress(enrollmentId)));
    }
}
