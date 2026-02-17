package com.javaorai.scheduler.model;

import lombok.Data;

@Data
public class AiGenerateResponse {
    private String title;
    private String summary;
    private String body;
    private String modelName;
    private Integer wordCountExcludingCode;
}
