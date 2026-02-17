package com.javaorai.review.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReviewResponse {
    private boolean pass;
    private int reviewScore;
    private int wordCountExcludingCode;
    private int termExplainCoverage;
    private String suggestions;
}
