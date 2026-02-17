package com.javaorai.auth.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ValidateResponse {
    private boolean valid;
    private Long userId;
    private String username;
    private List<String> roles;
}
