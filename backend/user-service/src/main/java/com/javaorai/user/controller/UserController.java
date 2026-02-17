package com.javaorai.user.controller;

import com.javaorai.common.api.ApiResponse;
import com.javaorai.user.model.UserProfile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class UserController {

    @GetMapping("/api/user/me")
    public ApiResponse<UserProfile> me(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                                       @RequestHeader(value = "X-User-Name", required = false) String username) {
        Long finalUserId = userId == null ? 1L : userId;
        String finalUsername = username == null ? "mobile" : username;
        return ApiResponse.ok(UserProfile.builder()
                .userId(finalUserId)
                .username(finalUsername)
                .nickname("JavaOrAI-" + finalUsername)
                .preferredTopics("javaweb,ai,architecture")
                .build());
    }

    @GetMapping("/internal/users/{id}")
    public ApiResponse<UserProfile> byId(@PathVariable("id") Long id) {
        return ApiResponse.ok(UserProfile.builder()
                .userId(id)
                .username("user" + id)
                .nickname("User-" + id)
                .preferredTopics("javaweb,ai")
                .build());
    }
}
