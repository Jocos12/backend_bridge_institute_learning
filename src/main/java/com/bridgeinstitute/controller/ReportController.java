package com.bridgeinstitute.controller;

import com.bridgeinstitute.dto.common.ApiResponse;
import com.bridgeinstitute.dto.report.AdminReportResponse;
import com.bridgeinstitute.dto.report.UserReportResponse;
import com.bridgeinstitute.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<AdminReportResponse>> getAdminReport() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getAdminReport()));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserReportResponse>> getMyReport() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getUserReport()));
    }
}
