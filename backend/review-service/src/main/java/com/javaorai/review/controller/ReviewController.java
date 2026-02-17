package com.javaorai.review.controller;

import com.javaorai.common.api.ApiResponse;
import com.javaorai.review.model.ReviewRequest;
import com.javaorai.review.model.ReviewResponse;
import com.javaorai.review.service.ReviewService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/internal/review/check")
    public ApiResponse<ReviewResponse> check(@RequestBody ReviewRequest request) {
        return ApiResponse.ok(reviewService.review(request));
    }
}
