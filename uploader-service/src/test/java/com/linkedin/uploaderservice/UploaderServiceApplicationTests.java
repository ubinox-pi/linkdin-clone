package com.linkedin.uploaderservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UploaderServiceApplicationTests {

    @Test
    void applicationIsSpringBootApplication() {
        assertTrue(UploaderServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

}
