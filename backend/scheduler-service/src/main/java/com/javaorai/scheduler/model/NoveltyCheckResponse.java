package com.javaorai.scheduler.model;

import lombok.Data;

@Data
public class NoveltyCheckResponse {
    private boolean duplicate;
    private String reason;
    private Long matchedArticleId;
    private Integer simhashDistance;
}
