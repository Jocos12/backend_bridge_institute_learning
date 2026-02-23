package com.bridgeinstitute.dto.quiz;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class QuizRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;

    @Size(max = 1000)
    private String description;

    private Integer passingScore;
    private Integer timeLimitMinutes;
    private Boolean isFinalExam;
    private List<QuestionRequest> questions;
}
