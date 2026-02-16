package com.example.product_service.security;

import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private static final String SECRET_STRING = "my-super-secret-key-for-jwt-authentication-2026";

    private final SecretKey SECRET = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    public Long extractUserId(String token) {
        return Long.valueOf(
                Jwts.parser().verifyWith(SECRET).build()
                        .parseSignedClaims(token)
                        .getPayload()
                        .get("id").toString());
    }

    public String extractUsername(String token) {
        return Jwts.parser().verifyWith(SECRET).build()
                .parseSignedClaims(token)
                .getPayload()
                .get("username", String.class);
    }

    public String extractRole(String token) {
        return Jwts.parser().verifyWith(SECRET).build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }
}
