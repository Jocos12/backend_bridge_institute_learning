package com.bridgeinstitute.dto.enrollment;

import com.bridgeinstitute.dto.course.UnitResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressResponse {

    private Long id;
    private Long unitId;
    private UnitResponse unit;
    private Boolean completed;
    private Integer timeSpentSeconds;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
