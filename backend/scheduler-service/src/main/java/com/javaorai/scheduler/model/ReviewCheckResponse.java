package com.javaorai.scheduler.model;

import lombok.Data;

@Data
public class ReviewCheckResponse {
    private boolean pass;
    private int reviewScore;
    private int wordCountExcludingCode;
    private int termExplainCoverage;
    private String suggestions;
}
