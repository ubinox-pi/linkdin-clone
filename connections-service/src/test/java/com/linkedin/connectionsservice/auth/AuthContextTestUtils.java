package com.linkedin.connectionsservice.auth;

public final class AuthContextTestUtils {

    private AuthContextTestUtils() {
    }

    public static void setCurrentUserId(Long userId) {
        AuthContextHolder.setCurrentUserId(userId);
    }

    public static void clear() {
        AuthContextHolder.clear();
    }
}
