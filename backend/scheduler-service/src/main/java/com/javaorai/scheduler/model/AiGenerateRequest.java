package com.javaorai.scheduler.model;

import lombok.Data;

import java.util.List;

@Data
public class AiGenerateRequest {
    private String topicType;
    private String dimension;
    private String topicKey;
    private String topicDisplay;
    private List<String> excludeTitles;
    private Long seed;
    private String language = "zh-CN";
    private int minChars = 10000;
    private boolean autoPublish = true;
}
