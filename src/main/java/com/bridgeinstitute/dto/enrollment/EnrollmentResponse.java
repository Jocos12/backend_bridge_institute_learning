package com.bridgeinstitute.dto.enrollment;

import com.bridgeinstitute.dto.course.CourseResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnrollmentResponse {

    private Long id;
    private Long userId;
    private Long courseId;
    private CourseResponse course;
    private Boolean completed;
    private LocalDateTime completedAt;
    private Double progressPercentage;
    private LocalDateTime enrolledAt;
}
