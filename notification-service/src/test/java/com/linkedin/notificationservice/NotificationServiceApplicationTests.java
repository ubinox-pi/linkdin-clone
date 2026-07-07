package com.linkedin.notificationservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationServiceApplicationTests {

    @Test
    void applicationIsSpringBootApplication() {
        assertTrue(NotificationServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

}
