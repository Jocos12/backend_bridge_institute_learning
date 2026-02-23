package com.bridgeinstitute.dto.quiz;

import com.bridgeinstitute.entity.Question;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class QuestionRequest {

    @NotBlank(message = "Question text is required")
    private String text;

    @NotNull(message = "Question type is required")
    private Question.QuestionType type;

    private Integer orderIndex;
    private Double points;
    private String correctAnswer;
    private List<QuestionOptionRequest> options;
}
