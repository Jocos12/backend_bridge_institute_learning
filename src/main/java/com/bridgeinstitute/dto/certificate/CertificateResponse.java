package com.bridgeinstitute.dto.certificate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateResponse {

    private Long id;
    private String certificateCode;
    private String studentName;
    private String courseTitle;
    private LocalDateTime completionDate;
    private Double finalScore;
    private String pdfUrl;
    private LocalDateTime issuedAt;
}
