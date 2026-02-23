package com.bridgeinstitute.dto.course;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourseRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;

    @Size(max = 2000)
    private String description;

    @Size(max = 500)
    private String imageUrl;

    @Size(max = 100)
    private String category;

    private Boolean published;
}
