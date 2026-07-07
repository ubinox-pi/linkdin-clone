package com.linkedin.userservice.security;

import com.linkedin.userservice.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JWTServiceTest {

    private static final String SECRET = "aq2s3wde45rfgt6uj89ik0olAQ@3sw4ed%FR6gt7hy8";

    private JWTService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JWTService();
        ReflectionTestUtils.setField(jwtService, "jwtSecretKey", SECRET);
    }

    @Test
    void generatedTokenCanBeParsedBackToUserId() {
        User user = User.builder()
                .id(42L)
                .email("ashish@example.com")
                .password("encoded")
                .build();

        String token = jwtService.generateAccessToken(user);

        assertEquals(42L, jwtService.getUserIdFromToken(token));
    }

    @Test
    void generatedTokenContainsEmailRolesAndExpiry() {
        User user = User.builder()
                .id(42L)
                .email("ashish@example.com")
                .password("encoded")
                .build();

        String token = jwtService.generateAccessToken(user);
        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals("42", claims.getSubject());
        assertEquals("ashish@example.com", claims.get("email"));
        assertEquals("[ROLE_USER]", claims.get("roles"));
        assertTrue(claims.getExpiration().after(new Date()));
    }
}
