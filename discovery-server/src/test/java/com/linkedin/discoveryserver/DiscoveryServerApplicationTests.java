package com.linkedin.discoveryserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscoveryServerApplicationTests {

    @Test
    void applicationIsSpringBootEurekaServer() {
        assertTrue(DiscoveryServerApplication.class.isAnnotationPresent(SpringBootApplication.class));
        assertTrue(DiscoveryServerApplication.class.isAnnotationPresent(EnableEurekaServer.class));
    }

}
