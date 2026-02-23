package com.bridgeinstitute.dto.course;

import com.bridgeinstitute.dto.quiz.QuizSummaryResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModuleResponse {

    private Long id;
    private String title;
    private String description;
    private Integer orderIndex;
    private List<UnitResponse> units;
    private List<QuizSummaryResponse> quizzes;
}
