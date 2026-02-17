package com.javaorai.gateway.filter;

import com.javaorai.common.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class TokenRelayFilter implements GlobalFilter, Ordered {

    private final JwtTokenProvider tokenProvider;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (path.startsWith("/api/auth/")) {
            return chain.filter(exchange);
        }

        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            if (tokenProvider.isValid(token)) {
                var user = tokenProvider.parse(token);
                ServerWebExchange mutated = exchange.mutate()
                        .request(req -> req.headers(headers -> {
                            headers.set("X-User-Id", String.valueOf(user.getUserId()));
                            headers.set("X-User-Name", user.getUsername());
                            headers.set("X-User-Roles", String.join(",", user.getRoles()));
                        }))
                        .build();
                return chain.filter(mutated);
            }
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -20;
    }
}
