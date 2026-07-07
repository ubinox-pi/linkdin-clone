package com.linkedin.connectionsservice.auth;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestInterceptorTest {

    private final RequestInterceptor interceptor = new RequestInterceptor();

    @AfterEach
    void tearDown() {
        AuthContextHolder.clear();
    }

    @Test
    void preHandleStoresCurrentUserIdFromHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", "42");

        boolean proceed = interceptor.preHandle(request, new MockHttpServletResponse(), new Object());

        assertTrue(proceed);
        assertEquals(42L, AuthContextHolder.getCurrentUserId());
    }

    @Test
    void afterCompletionClearsCurrentUserId() throws Exception {
        AuthContextHolder.setCurrentUserId(42L);

        interceptor.afterCompletion(
                new MockHttpServletRequest(),
                new MockHttpServletResponse(),
                new Object(),
                null
        );

        assertNull(AuthContextHolder.getCurrentUserId());
    }
}
