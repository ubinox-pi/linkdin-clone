package com.linkedin.connectionsservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConnectionsServiceApplicationTests {

    @Test
    void applicationIsSpringBootApplication() {
        assertTrue(ConnectionsServiceApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

}
