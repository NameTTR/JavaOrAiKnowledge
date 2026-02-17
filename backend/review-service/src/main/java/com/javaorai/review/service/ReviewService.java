package com.javaorai.review.service;

import com.javaorai.common.text.TextInspector;
import com.javaorai.review.model.ReviewRequest;
import com.javaorai.review.model.ReviewResponse;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    private static final String[] MUST_TERMS = new String[]{
            "微服务", "网关", "负载均衡", "熔断", "限流", "分布式事务", "索引", "可观测性", "容器", "安全"
    };

    public ReviewResponse review(ReviewRequest request) {
        int charCount = TextInspector.countNonCodeChars(request.getBody());
        int coverage = TextInspector.countKeywordCoverage(request.getBody(), MUST_TERMS);

        int score = 0;
        score += charCount >= 10000 ? 50 : Math.min(50, charCount / 200);
        score += coverage >= 80 ? 35 : Math.min(35, coverage / 3);
        score += request.getBody() != null && request.getBody().contains("真实业务") ? 15 : 0;

        boolean pass = score >= 80;
        String suggestion = pass
                ? "通过：结构和字数达到自动发布阈值。"
                : "未通过：请补齐术语解释，并确保正文(不含代码)达到 10000 字以上。";

        return ReviewResponse.builder()
                .pass(pass)
                .reviewScore(score)
                .wordCountExcludingCode(charCount)
                .termExplainCoverage(coverage)
                .suggestions(suggestion)
                .build();
    }
}
