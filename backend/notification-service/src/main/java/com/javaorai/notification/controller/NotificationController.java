package com.javaorai.notification.controller;

import com.javaorai.common.api.ApiResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping
public class NotificationController {

    @PostMapping("/internal/notify/publish")
    public ApiResponse<Map<String, String>> notifyPublish(@RequestBody Map<String, String> payload) {
        return ApiResponse.ok(Map.of("status", "queued", "title", payload.getOrDefault("title", "unknown")));
    }
}
