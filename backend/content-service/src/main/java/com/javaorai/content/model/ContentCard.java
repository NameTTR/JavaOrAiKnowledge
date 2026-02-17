package com.javaorai.content.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ContentCard {
    private Long id;
    private String title;
    private String summary;
    private String tags;
    private Integer reviewScore;
}
