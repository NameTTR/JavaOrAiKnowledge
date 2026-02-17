package com.javaorai.auth.controller;

import com.javaorai.auth.model.LoginRequest;
import com.javaorai.auth.model.TokenResponse;
import com.javaorai.auth.model.ValidateResponse;
import com.javaorai.auth.service.AuthService;
import com.javaorai.common.api.ApiResponse;
import com.javaorai.common.security.JwtTokenProvider;
import com.javaorai.common.security.LoginUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider tokenProvider;

    public AuthController(AuthService authService, JwtTokenProvider tokenProvider) {
        this.authService = authService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/api/auth/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/api/auth/refresh")
    public ApiResponse<TokenResponse> refresh(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        String token = auth.replace("Bearer ", "");
        LoginUser user = tokenProvider.parse(token);
        TokenResponse response = TokenResponse.builder()
                .accessToken(tokenProvider.createToken(user))
                .refreshToken(token)
                .expiresIn(86400L)
                .build();
        return ApiResponse.ok(response);
    }

    @GetMapping("/internal/auth/validate")
    public ApiResponse<ValidateResponse> validate(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        String token = auth.replace("Bearer ", "");
        if (!tokenProvider.isValid(token)) {
            return ApiResponse.ok(ValidateResponse.builder().valid(false).build());
        }
        LoginUser user = tokenProvider.parse(token);
        return ApiResponse.ok(ValidateResponse.builder()
                .valid(true)
                .userId(user.getUserId())
                .username(user.getUsername())
                .roles(user.getRoles())
                .build());
    }
}
