package com.bridgeinstitute.dto.quiz;

import com.bridgeinstitute.entity.Question;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionResponse {

    private Long id;
    private String text;
    private Question.QuestionType type;
    private Integer orderIndex;
    private Double points;
    private List<QuestionOptionResponse> options;
}
