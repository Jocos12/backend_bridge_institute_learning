package com.bridgeinstitute.dto.course;

import com.bridgeinstitute.entity.ContentResource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentResourceResponse {

    private Long id;
    private String title;
    private ContentResource.ContentType type;
    private String fileUrl;
    private Integer orderIndex;
}
