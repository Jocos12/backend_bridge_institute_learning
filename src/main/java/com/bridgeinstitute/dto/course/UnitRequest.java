package com.bridgeinstitute.dto.course;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UnitRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;

    @Size(max = 10000, message = "Content too long")
    private String content;

    private Integer orderIndex;
    private Integer estimatedMinutes;
}
