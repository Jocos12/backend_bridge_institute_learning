package com.bridgeinstitute.dto.quiz;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SubmitQuizRequest {

    @NotNull(message = "Answers are required")
    private List<AnswerSubmitRequest> answers;

    private Integer timeSpentSeconds;
}
