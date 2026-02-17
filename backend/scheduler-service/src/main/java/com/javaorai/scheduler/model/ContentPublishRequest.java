package com.javaorai.scheduler.model;

import lombok.Data;

@Data
public class ContentPublishRequest {
    private String title;
    private String summary;
    private String body;
    private String tags;
    private String topicDimension;
    private String topicKey;
    private Integer reviewScore;
}
