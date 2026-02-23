package com.bridgeinstitute.dto.quiz;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizAttemptResponse {

    private Long id;
    private Long quizId;
    private String quizTitle;
    private Double score;
    private Boolean passed;
    private Integer timeSpentSeconds;
    private List<AnswerResponse> answers;
    private LocalDateTime submittedAt;
}
