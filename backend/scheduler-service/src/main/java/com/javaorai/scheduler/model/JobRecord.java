package com.javaorai.scheduler.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class JobRecord {
    private String jobId;
    private String topicType;
    private String selectedDimension;
    private String selectedTopicKey;
    private String generationStatus;
    private String reviewStatus;
    private String publishStatus;
    private Integer reviewScore;
    private Integer wordCountExcludingCode;
    private Integer attemptCount;
    private Integer duplicateHitCount;
    private Long publishedContentId;
    private String finalFailureReason;
    private Integer retryCount;
    private LocalDateTime createdAt;
}
