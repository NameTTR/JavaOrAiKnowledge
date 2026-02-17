package com.javaorai.scheduler.client;

import com.javaorai.common.api.ApiResponse;
import com.javaorai.scheduler.model.ContentPublishResponse;
import com.javaorai.scheduler.model.ContentPublishRequest;
import com.javaorai.scheduler.model.NoveltyCheckRequest;
import com.javaorai.scheduler.model.NoveltyCheckResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "content-service", path = "/internal/content")
public interface ContentClient {
    @PostMapping("/publish")
    ApiResponse<ContentPublishResponse> publish(@RequestBody ContentPublishRequest request);

    @PostMapping("/novelty/check")
    ApiResponse<NoveltyCheckResponse> checkNovelty(@RequestBody NoveltyCheckRequest request);

    @GetMapping("/recent-titles")
    ApiResponse<List<String>> recentTitles(@RequestParam("windowDays") int windowDays,
                                           @RequestParam("size") int size);
}
