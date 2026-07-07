package com.linkedin.postservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PostServiceApplicationTests {

    @Test
    void applicationIsSpringBootApplication() {
        assertTrue(PostServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

}
