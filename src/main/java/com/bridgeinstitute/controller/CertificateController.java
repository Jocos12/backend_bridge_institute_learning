package com.bridgeinstitute.controller;

import com.bridgeinstitute.dto.certificate.CertificateResponse;
import com.bridgeinstitute.dto.common.ApiResponse;
import com.bridgeinstitute.service.CertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getMyCertificates() {
        return ResponseEntity.ok(ApiResponse.success(certificateService.getMyCertificates()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CertificateResponse>> getCertificate(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(certificateService.getCertificate(id)));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<CertificateResponse>> getCertificateByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success(certificateService.getCertificateByCode(code)));
    }

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<CertificateResponse>> generateCertificate(
            @RequestParam Long userId,
            @RequestParam Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Certificate generated", certificateService.generateCertificate(userId, courseId)));
    }
}
