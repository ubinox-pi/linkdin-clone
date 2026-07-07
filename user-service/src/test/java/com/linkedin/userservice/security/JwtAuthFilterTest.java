package com.linkedin.userservice.security;

import com.linkedin.userservice.entity.User;
import com.linkedin.userservice.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class JwtAuthFilterTest {

    private JWTService jwtService;
    private UserRepository userRepository;
    private HandlerExceptionResolver handlerExceptionResolver;
    private JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    void setUp() {
        jwtService = mock(JWTService.class);
        userRepository = mock(UserRepository.class);
        handlerExceptionResolver = mock(HandlerExceptionResolver.class);
        jwtAuthFilter = new JwtAuthFilter(jwtService, userRepository);
        jwtAuthFilter.setHandlerExceptionResolver(handlerExceptionResolver);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void continuesWithoutAuthenticationWhenBearerTokenIsMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        jwtAuthFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, userRepository, handlerExceptionResolver);
    }

    @Test
    void authenticatesRequestWhenBearerTokenIsValid() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);
        User user = User.builder()
                .id(42L)
                .email("ashish@example.com")
                .password("encoded")
                .build();
        when(jwtService.getUserIdFromToken("valid-token")).thenReturn(42L);
        when(userRepository.findById(42L)).thenReturn(Optional.of(user));

        jwtAuthFilter.doFilter(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertSame(user, authentication.getPrincipal());
        assertEquals(user.getAuthorities(), authentication.getAuthorities());
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(handlerExceptionResolver);
    }

    @Test
    void delegatesJwtExceptionsToHandlerExceptionResolver() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer bad-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);
        JwtException jwtException = new JwtException("bad token");
        when(jwtService.getUserIdFromToken("bad-token")).thenThrow(jwtException);

        jwtAuthFilter.doFilter(request, response, filterChain);

        verify(handlerExceptionResolver).resolveException(request, response, null, jwtException);
        verify(filterChain, never()).doFilter(request, response);
    }
}
