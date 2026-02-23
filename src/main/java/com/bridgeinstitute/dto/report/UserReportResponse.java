package com.bridgeinstitute.dto.report;

import com.bridgeinstitute.dto.certificate.CertificateResponse;
import com.bridgeinstitute.dto.enrollment.EnrollmentResponse;
import com.bridgeinstitute.dto.quiz.QuizAttemptResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserReportResponse {

    private List<EnrollmentResponse> myCourses;
    private Double overallProgress;
    private List<QuizAttemptResponse> myScores;
    private List<CertificateResponse> myCertificates;
}
