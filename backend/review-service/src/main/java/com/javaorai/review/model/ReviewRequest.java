package com.javaorai.review.model;

import lombok.Data;

@Data
public class ReviewRequest {
    private String title;
    private String body;
    private String topicType;
}
