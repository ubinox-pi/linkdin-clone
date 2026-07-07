package com.linkedin.userservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceApplicationTests {

    @Test
    void applicationIsSpringBootApplication() {
        assertTrue(UserServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

}
