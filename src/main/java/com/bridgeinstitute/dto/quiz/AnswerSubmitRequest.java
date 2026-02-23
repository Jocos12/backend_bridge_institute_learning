package com.bridgeinstitute.dto.quiz;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AnswerSubmitRequest {

    @NotNull(message = "Question ID is required")
    private Long questionId;

    private Long selectedOptionId;
    private String textAnswer;
}
