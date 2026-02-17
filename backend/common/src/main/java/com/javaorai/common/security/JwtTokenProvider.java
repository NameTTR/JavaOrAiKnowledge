package com.javaorai.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

public class JwtTokenProvider {
    private final SecretKey secretKey;
    private final long accessExpireMs;

    public JwtTokenProvider(String secret, long accessExpireMs) {
        byte[] decoded;
        try {
            decoded = Decoders.BASE64.decode(secret);
        } catch (Exception e) {
            decoded = secret.getBytes(StandardCharsets.UTF_8);
        }
        this.secretKey = Keys.hmacShaKeyFor(pad(decoded));
        this.accessExpireMs = accessExpireMs;
    }

    private byte[] pad(byte[] source) {
        if (source.length >= 32) {
            return source;
        }
        byte[] padded = new byte[32];
        System.arraycopy(source, 0, padded, 0, source.length);
        for (int i = source.length; i < 32; i++) {
            padded[i] = 'x';
        }
        return padded;
    }

    public String createToken(LoginUser user) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + accessExpireMs);
        return Jwts.builder()
                .setSubject(String.valueOf(user.getUserId()))
                .claim("username", user.getUsername())
                .claim("roles", user.getRoles())
                .setIssuedAt(now)
                .setExpiration(expire)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public LoginUser parse(String token) {
        Claims claims = Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token).getBody();
        Object roles = claims.get("roles");
        @SuppressWarnings("unchecked")
        List<String> roleList = roles instanceof List<?> list ? list.stream().map(String::valueOf).toList() : List.of();
        return LoginUser.builder()
                .userId(Long.parseLong(claims.getSubject()))
                .username(String.valueOf(claims.get("username")))
                .roles(roleList)
                .build();
    }

    public boolean isValid(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(secretKey).build().parseClaimsJws(token);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
