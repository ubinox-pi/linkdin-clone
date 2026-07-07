package com.linkedin.connectionsservice.auth;

import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FeignClientInterceptorTest {

    private final FeignClientInterceptor interceptor = new FeignClientInterceptor();

    @AfterEach
    void tearDown() {
        AuthContextHolder.clear();
    }

    @Test
    void addsUserIdHeaderWhenAuthContextExists() {
        AuthContextHolder.setCurrentUserId(42L);
        RequestTemplate template = new RequestTemplate();

        interceptor.apply(template);

        Collection<String> values = template.headers().get("X-User-Id");
        assertEquals(1, values.size());
        assertEquals("42", values.iterator().next());
    }

    @Test
    void leavesTemplateUnchangedWhenAuthContextIsEmpty() {
        RequestTemplate template = new RequestTemplate();

        interceptor.apply(template);

        assertFalse(template.headers().containsKey("X-User-Id"));
    }
}
