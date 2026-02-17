package com.javaorai.scheduler.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TopicSelection {
    private String dimension;
    private String topicKey;
    private String topicDisplay;
    private long seed;
}
