package com.javaorai.gateway.config;

import com.javaorai.common.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {

    @Bean
    public JwtTokenProvider jwtTokenProvider(
            @Value("${security.jwt.secret:javaorai-default-secret-change-me}") String secret,
            @Value("${security.jwt.expire-ms:86400000}") long expireMs) {
        return new JwtTokenProvider(secret, expireMs);
    }
}
