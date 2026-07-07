package com.linkedin.apigateway.filter;

import com.linkedin.apigateway.security.JWTService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationGatewayFilterFactoryTest {

    @Mock
    private JWTService jwtService;

    private AuthenticationGatewayFilterFactory filterFactory;

    @BeforeEach
    void setUp() {
        filterFactory = new AuthenticationGatewayFilterFactory(jwtService);
    }

    @Test
    void rejectsRequestWithoutAuthorizationHeader() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/posts/core").build());
        GatewayFilter filter = filterFactory.apply(new AuthenticationGatewayFilterFactory.Config());

        StepVerifier.create(filter.filter(exchange, chainExchange -> Mono.empty()))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verifyNoInteractions(jwtService);
    }

    @Test
    void rejectsRequestWhenAuthorizationHeaderIsNotBearer() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/posts/core")
                        .header("Authorization", "Basic abc")
                        .build());
        GatewayFilter filter = filterFactory.apply(new AuthenticationGatewayFilterFactory.Config());

        StepVerifier.create(filter.filter(exchange, chainExchange -> Mono.empty()))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verifyNoInteractions(jwtService);
    }

    @Test
    void forwardsRequestWithUserIdHeaderWhenTokenIsValid() {
        when(jwtService.getUserIdFromToken("valid-token")).thenReturn(99L);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/posts/core")
                        .header("Authorization", "Bearer valid-token")
                        .build());
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();
        GatewayFilter filter = filterFactory.apply(new AuthenticationGatewayFilterFactory.Config());

        StepVerifier.create(filter.filter(exchange, chainExchange -> {
                    forwardedExchange.set(chainExchange);
                    return Mono.empty();
                }))
                .verifyComplete();

        assertNull(exchange.getResponse().getStatusCode());
        assertEquals("99", forwardedExchange.get().getRequest().getHeaders().getFirst("X-User-Id"));
    }

    @Test
    void rejectsRequestWhenTokenCannotBeParsed() {
        when(jwtService.getUserIdFromToken("bad-token")).thenThrow(new RuntimeException("invalid"));
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/v1/posts/core")
                        .header("Authorization", "Bearer bad-token")
                        .build());
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();
        GatewayFilter filter = filterFactory.apply(new AuthenticationGatewayFilterFactory.Config());

        StepVerifier.create(filter.filter(exchange, chainExchange -> {
                    forwardedExchange.set(chainExchange);
                    return Mono.empty();
                }))
                .verifyComplete();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        assertNull(forwardedExchange.get());
    }
}
