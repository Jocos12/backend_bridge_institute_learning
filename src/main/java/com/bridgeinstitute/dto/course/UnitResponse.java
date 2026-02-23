package com.bridgeinstitute.dto.course;

import com.bridgeinstitute.entity.ContentResource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UnitResponse {

    private Long id;
    private String title;
    private String content;
    private Integer orderIndex;
    private Integer estimatedMinutes;
    private List<ContentResourceResponse> contentResources;
}
