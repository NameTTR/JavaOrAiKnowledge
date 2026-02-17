package com.javaorai.scheduler.model;

import lombok.Data;

@Data
public class NoveltyCheckRequest {
    private String title;
    private String body;
    private String topicKey;
    private int windowDays = 14;
}
