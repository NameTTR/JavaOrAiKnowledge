package com.javaorai.content.controller;

import com.javaorai.common.api.ApiResponse;
import com.javaorai.content.domain.ContentEntity;
import com.javaorai.content.model.ContentCard;
import com.javaorai.content.model.NoveltyCheckRequest;
import com.javaorai.content.model.NoveltyCheckResponse;
import com.javaorai.content.model.PublishRequest;
import com.javaorai.content.model.SearchResponse;
import com.javaorai.content.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping("/api/content/feed")
    public ApiResponse<SearchResponse> feed(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        List<ContentCard> list = contentService.feed(page, size);
        return ApiResponse.ok(SearchResponse.builder().list(list).page(page).size(size).build());
    }

    @GetMapping("/api/content/{id}")
    public ApiResponse<ContentEntity> detail(@PathVariable Long id) {
        return ApiResponse.ok(contentService.detail(id));
    }

    @GetMapping("/api/content/search")
    public ApiResponse<SearchResponse> search(@RequestParam String q,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        List<ContentCard> list = contentService.feed(page, size).stream()
                .filter(item -> item.getTitle().contains(q) || item.getSummary().contains(q))
                .toList();
        return ApiResponse.ok(SearchResponse.builder().list(list).page(page).size(size).build());
    }

    @PostMapping("/internal/content/publish")
    public ApiResponse<ContentEntity> publish(@Valid @RequestBody PublishRequest request) {
        return ApiResponse.ok(contentService.publish(request));
    }

    @PostMapping("/internal/content/novelty/check")
    public ApiResponse<NoveltyCheckResponse> checkNovelty(@Valid @RequestBody NoveltyCheckRequest request) {
        return ApiResponse.ok(contentService.checkNovelty(request));
    }

    @GetMapping("/internal/content/recent-titles")
    public ApiResponse<List<String>> recentTitles(@RequestParam(defaultValue = "14") int windowDays,
                                                  @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(contentService.recentTitles(windowDays, size));
    }
}
