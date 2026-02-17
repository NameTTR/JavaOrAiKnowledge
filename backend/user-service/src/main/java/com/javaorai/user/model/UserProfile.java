package com.javaorai.user.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfile {
    private Long userId;
    private String username;
    private String nickname;
    private String preferredTopics;
}
