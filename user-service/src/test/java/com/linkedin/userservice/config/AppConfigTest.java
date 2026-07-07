package com.linkedin.userservice.config;

import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppConfigTest {

    @Test
    void modelMapperBeanCanBeCreated() {
        ModelMapper modelMapper = new AppConfig().modelMapper();

        assertNotNull(modelMapper);
    }
}
