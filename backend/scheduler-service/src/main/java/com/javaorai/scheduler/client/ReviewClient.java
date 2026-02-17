package com.javaorai.scheduler.client;

import com.javaorai.common.api.ApiResponse;
import com.javaorai.scheduler.model.ReviewCheckRequest;
import com.javaorai.scheduler.model.ReviewCheckResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "review-service", path = "/internal/review")
public interface ReviewClient {
    @PostMapping("/check")
    ApiResponse<ReviewCheckResponse> check(@RequestBody ReviewCheckRequest request);
}
