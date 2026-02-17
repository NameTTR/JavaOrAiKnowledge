package com.javaorai.ai.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GenerateResponse {
    private String title;
    private String summary;
    private String body;
    private String modelName;
    private Integer wordCountExcludingCode;
}
