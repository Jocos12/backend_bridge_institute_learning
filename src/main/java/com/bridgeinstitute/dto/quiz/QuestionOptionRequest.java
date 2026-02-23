package com.bridgeinstitute.dto.quiz;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QuestionOptionRequest {

    @NotBlank(message = "Option text is required")
    private String text;

    private Boolean isCorrect;
    private Integer orderIndex;
}
