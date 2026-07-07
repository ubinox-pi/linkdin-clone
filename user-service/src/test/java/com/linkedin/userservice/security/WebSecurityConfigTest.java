package com.linkedin.userservice.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class WebSecurityConfigTest {

    @Test
    void passwordEncoderEncodesAndMatchesPasswords() {
        WebSecurityConfig config = new WebSecurityConfig(
                mock(JwtAuthFilter.class),
                mock(HandlerExceptionResolver.class)
        );
        PasswordEncoder passwordEncoder = config.passwordEncoder();
        String encoded = passwordEncoder.encode("secret123");

        assertTrue(passwordEncoder.matches("secret123", encoded));
    }

    @Test
    void exceptionHandlersCanBeCreated() {
        WebSecurityConfig config = new WebSecurityConfig(
                mock(JwtAuthFilter.class),
                mock(HandlerExceptionResolver.class)
        );

        assertNotNull(config.accessDeniedHandler());
        assertNotNull(config.authenticationEntryPoint());
    }
}
