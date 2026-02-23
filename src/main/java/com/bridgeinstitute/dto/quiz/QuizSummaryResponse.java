package com.bridgeinstitute.dto.quiz;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizSummaryResponse {

    private Long id;
    private String title;
    private Integer passingScore;
    private Integer timeLimitMinutes;
    private Boolean isFinalExam;
}
