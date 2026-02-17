package com.javaorai.content.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NoveltyCheckRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String body;
    private String topicKey;
    @Min(1)
    private int windowDays = 14;
}
