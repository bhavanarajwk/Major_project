package com.webknot.webtrak.allocationservice.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtProperties jwtProperties;

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public JwtClaims parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            @SuppressWarnings("unchecked")
            var rolesList = (List<String>) claims.get("roles", List.class);
            Set<String> roles = rolesList != null ? new java.util.HashSet<>(rolesList) : Set.of();
            return JwtClaims.builder()
                    .userId(claims.getSubject())
                    .email(claims.get("email", String.class))
                    .roles(roles)
                    .build();
        } catch (JwtException e) {
            return null;
        }
    }

    @lombok.Getter
    @lombok.Builder
    public static class JwtClaims {
        private final String userId;
        private final String email;
        private final Set<String> roles;
    }
}
