package com.linkedin.postservice.config;

import feign.codec.Encoder;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppConfigTest {

    private final AppConfig appConfig = new AppConfig();

    @Test
    void modelMapperBeanCanBeCreated() {
        ModelMapper modelMapper = appConfig.modelMapper();

        assertNotNull(modelMapper);
    }

    @Test
    void feignFormEncoderBeanCanBeCreated() {
        Encoder encoder = appConfig.feignFormEncoder();

        assertNotNull(encoder);
    }
}
