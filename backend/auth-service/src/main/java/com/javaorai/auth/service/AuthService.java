package com.javaorai.auth.service;

import com.javaorai.auth.model.LoginRequest;
import com.javaorai.auth.model.TokenResponse;
import com.javaorai.common.security.JwtTokenProvider;
import com.javaorai.common.security.LoginUser;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final Map<String, String> encodedUsers = new ConcurrentHashMap<>();
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthService(JwtTokenProvider tokenProvider, PasswordEncoder passwordEncoder) {
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
        encodedUsers.put("admin", passwordEncoder.encode("admin123456"));
        encodedUsers.put("mobile", passwordEncoder.encode("mobile123456"));
    }

    public TokenResponse login(LoginRequest request) {
        String encoded = encodedUsers.get(request.getUsername());
        if (encoded == null || !passwordEncoder.matches(request.getPassword(), encoded)) {
            throw new IllegalArgumentException("username or password invalid");
        }
        LoginUser user = LoginUser.builder()
                .userId(Math.abs((long) request.getUsername().hashCode()))
                .username(request.getUsername())
                .roles(List.of("USER"))
                .build();
        String token = tokenProvider.createToken(user);
        return TokenResponse.builder()
                .accessToken(token)
                .refreshToken(token)
                .expiresIn(86400L)
                .build();
    }
}
