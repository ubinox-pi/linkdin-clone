package com.linkedin.apigateway.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JWTServiceTest {

    private static final String SECRET = "aq2s3wde45rfgt6uj89ik0olAQ@3sw4ed%FR6gt7hy8";
    private static final String OTHER_SECRET = "another-secret-key-with-at-least-32-chars";

    private JWTService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JWTService();
        ReflectionTestUtils.setField(jwtService, "jwtSecretKey", SECRET);
    }

    @Test
    void extractsUserIdFromSignedToken() {
        String token = Jwts.builder()
                .subject("42")
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();

        assertEquals(42L, jwtService.getUserIdFromToken(token));
    }

    @Test
    void rejectsTokenSignedWithDifferentSecret() {
        String token = Jwts.builder()
                .subject("42")
                .signWith(Keys.hmacShaKeyFor(OTHER_SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();

        assertThrows(JwtException.class, () -> jwtService.getUserIdFromToken(token));
    }
}
