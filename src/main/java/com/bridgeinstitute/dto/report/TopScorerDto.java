package com.bridgeinstitute.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopScorerDto {

    private Long userId;
    private String userName;
    private String email;
    private Long courseId;
    private String courseTitle;
    private Double score;
}
