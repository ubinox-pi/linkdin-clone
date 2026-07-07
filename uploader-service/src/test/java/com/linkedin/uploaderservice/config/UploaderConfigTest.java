package com.linkedin.uploaderservice.config;

import com.cloudinary.Cloudinary;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UploaderConfigTest {

    @Test
    void cloudinaryBeanCanBeCreatedFromProperties() {
        CloudinaryProperties properties = properties();
        UploaderConfig uploaderConfig = new UploaderConfig(properties);

        Cloudinary cloudinary = uploaderConfig.cloudinary();

        assertNotNull(cloudinary);
    }

    @Test
    void cloudinaryPropertiesExposeConfiguredValues() {
        CloudinaryProperties properties = properties();

        assertEquals("demo-cloud", properties.getCloudName());
        assertEquals("demo-key", properties.getApiKey());
        assertEquals("demo-secret", properties.getApiSecret());
    }

    private static CloudinaryProperties properties() {
        CloudinaryProperties properties = new CloudinaryProperties();
        properties.setCloudName("demo-cloud");
        properties.setApiKey("demo-key");
        properties.setApiSecret("demo-secret");
        return properties;
    }
}
