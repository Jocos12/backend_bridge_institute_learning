package com.bridgeinstitute.dto.course;

import com.bridgeinstitute.entity.ContentResource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ContentResourceRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Type is required")
    private ContentResource.ContentType type;

    @NotBlank(message = "File URL is required")
    private String fileUrl;

    private Integer orderIndex;
}
