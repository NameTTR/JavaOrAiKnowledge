package com.javaorai.ai.model;

import lombok.Data;

import java.util.List;

@Data
public class GenerateRequest {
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
