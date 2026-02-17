package com.javaorai.content.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NoveltyCheckResponse {
    private boolean duplicate;
    private String reason;
    private Long matchedArticleId;
    private Integer simhashDistance;
}
