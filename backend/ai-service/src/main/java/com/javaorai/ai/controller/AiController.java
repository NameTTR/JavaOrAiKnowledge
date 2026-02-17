package com.javaorai.ai.controller;

import com.javaorai.ai.model.GenerateRequest;
import com.javaorai.ai.model.GenerateResponse;
import com.javaorai.ai.service.QwenContentService;
import com.javaorai.common.api.ApiResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class AiController {

    private final QwenContentService qwenContentService;

    public AiController(QwenContentService qwenContentService) {
        this.qwenContentService = qwenContentService;
    }

    @PostMapping("/internal/ai/generate")
    public ApiResponse<GenerateResponse> generate(@RequestBody GenerateRequest request) {
        return ApiResponse.ok(qwenContentService.generate(request));
    }
}
