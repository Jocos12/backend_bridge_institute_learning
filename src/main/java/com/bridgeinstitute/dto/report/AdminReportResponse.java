package com.bridgeinstitute.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminReportResponse {

    private Long totalEnrollments;
    private Long totalCompletedCourses;
    private Long totalCertificatesIssued;
    private Map<Long, Long> enrollmentsPerCourse;
    private Map<Long, Long> completedPerCourse;
    private Map<Long, Long> certificatesPerCourse;
    private List<TopScorerDto> topScorers;
}
