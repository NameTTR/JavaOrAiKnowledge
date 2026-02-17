package com.javaorai.scheduler.client;

import com.javaorai.common.api.ApiResponse;
import com.javaorai.scheduler.model.AiGenerateRequest;
import com.javaorai.scheduler.model.AiGenerateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ai-service", path = "/internal/ai")
public interface AiClient {
    @PostMapping("/generate")
    ApiResponse<AiGenerateResponse> generate(@RequestBody AiGenerateRequest request);
}
