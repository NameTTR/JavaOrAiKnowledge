package com.javaorai.content.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PublishRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String summary;
    @NotBlank
    private String body;
    private String tags;
    @NotBlank
    private String topicDimension;
    @NotBlank
    private String topicKey;
    @Min(0)
    private Integer reviewScore;
}
