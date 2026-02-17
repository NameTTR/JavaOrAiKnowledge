package com.javaorai.scheduler.model;

import lombok.Data;

@Data
public class ReviewCheckRequest {
    private String title;
    private String body;
    private String topicType;
}
